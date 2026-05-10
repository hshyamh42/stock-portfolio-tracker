package com.angelbroking.service;

import com.angelbroking.dto.LiveTradingPriceDTO;
import com.angelbroking.entity.Investment;
import com.angelbroking.smartapi.SmartConnect;
import com.angelbroking.smartapi.http.exceptions.SmartAPIException;
import com.angelbroking.smartapi.models.User;
import com.neovisionaries.ws.client.WebSocketException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class LTPComponent {

    private ConcurrentHashMap<String, Map<String, Object>> liveMarketData;

    @Autowired
    AngelBrokingService angelBrokingService;

    @Autowired
    InvestmentService investmentService;

    @Autowired
    SimpMessagingTemplate template;

    @Autowired
    TickerService tickerService;

    DecimalFormat df2 = new DecimalFormat("#.##");

    User user;

    private final Map<String, LiveTradingPriceDTO> ltpData = new ConcurrentHashMap<>();
    private final Map<String, String> tokenSymbolNamePair = new ConcurrentHashMap<>();

    private Map<String, String> tokenMap = new HashMap<>();
    private Map<String, List<Investment>> investmentMap = new HashMap<>();

    @PostConstruct
    public void init() throws WebSocketException, IOException {
//        tickerService.process();
        this.user = angelBrokingService.getUser();
        this.liveMarketData = new ConcurrentHashMap<>();
        List<Investment> activeInvestments = investmentService.getInvestments();
        for (Investment investment : activeInvestments) {
            tokenMap.put(investment.getToken() + "", investment.getSymbol());
            List<Investment> investments = investmentMap.get(investment.getToken() + "");
            if (investments == null) {
                investments = new ArrayList<>();
            }
            investments.add(investment);
            investmentMap.put(investment.getToken() + "", investments);
        }

    }

    public void putLTP(String token, String symbolName, Double ltp) throws ParseException {
        log.info("Symbol Name:{}, LTP :{}, Token : {}", symbolName, ltp, token);
        if (StringUtils.isNotEmpty(token)) {
            tokenSymbolNamePair.put(token, symbolName);
            tokenSymbolNamePair.put(symbolName, token);
            tokenSymbolNamePair.put(symbolName.replace("-EQ", ""), token);
            LiveTradingPriceDTO liveTradingPriceDTO = ltpData.get(token);
            if (liveTradingPriceDTO != null) {
                liveTradingPriceDTO.setLtp(ltp);
//                updateUI(liveTradingPriceDTO);
            }
        }
    }

    public void putLTP(LiveTradingPriceDTO ltpDto) throws ParseException {
        log.info("LiveTradingPriceDTO[{}]", ltpDto);
        if (StringUtils.isNotEmpty(ltpDto.getToken())) {
            ltpData.put(ltpDto.getToken(), ltpDto);
            ltpData.put(ltpDto.getSymbolName(), ltpDto);
            ltpData.put(ltpDto.getSymbolName().replace("-EQ", ""), ltpDto);
//            updateUI(ltpData.get(ltpDto.getToken()));
        }
    }

    public Optional<Double> getLTPByToken(String token) throws SmartAPIException, IOException, ParseException {
        String symbolName = tokenSymbolNamePair.get(token);
        log.info("Fetching LTP for Symbol Name:{}[Token:{}]", token, symbolName);
        if (StringUtils.isNotEmpty(token) && ltpData.containsKey(token)) {
            return Optional.ofNullable(ltpData.get(token).getLtp());
        } else {
            loadMarketData(token);
        }
        return getLTPByToken(token);
    }

    public void loadTokenLTPData(List<Long> tokens) throws SmartAPIException, IOException {

        JSONArray nseTokens = new JSONArray();
        for (Long token : tokens) {
            nseTokens.put(token + "");
        }

        JSONObject payload = new JSONObject();
        payload.put("mode", "OHLC"); // You can change the mode as needed
        JSONObject exchangeTokens = new JSONObject();
        exchangeTokens.put("NSE", nseTokens);
        payload.put("exchangeTokens", exchangeTokens);
        JSONObject response = angelBrokingService.getSmartConnect().marketData(payload);
        Map<String, Object> map = response.toMap();
        Object fetched = map.get("fetched");
        JSONArray jsonArray = new JSONArray(fetched);
        System.out.println(jsonArray);

    }

    public Optional<LiveTradingPriceDTO> getLTPBySymbol(String symbolName) throws SmartAPIException, IOException {
        return Optional.ofNullable(ltpData.get(symbolName));
    }

    public void loadMarketData(String token) throws SmartAPIException, IOException, ParseException {
        JSONObject payload = new JSONObject();
        payload.put("mode", "OHLC"); // You can change the mode as needed
        JSONObject exchangeTokens = new JSONObject();
        JSONArray nseTokens = new JSONArray();
        nseTokens.put(token);
        exchangeTokens.put("NSE", nseTokens);
        payload.put("exchangeTokens", exchangeTokens);
        JSONObject response = angelBrokingService.getSmartConnect().marketData(payload);
        List<Map<String, Object>> marketData = (List<Map<String, Object>>) response.toMap().get("fetched");
        for (Map<String, Object> map1 : marketData) {
            putLTP(getLiveTradingPriceDTO(map1));
        }
    }

    public Optional<LiveTradingPriceDTO> getLTPBySymbolOrToken(String symbolOrToken) throws SmartAPIException, IOException, ParseException {
        if (ltpData.containsKey(symbolOrToken)) {
            return Optional.ofNullable(ltpData.get(symbolOrToken));
        } else {
            loadMarketData(symbolOrToken);
        }
        return getLTPBySymbolOrToken(symbolOrToken);
    }


    public Double calculatePercentage(Double ltp, Double preClose) {
        try {
            double percentage = (ltp - preClose) / preClose;
            return df2.parse(df2.format(percentage * 100)).doubleValue();
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return 0D;
    }

    public void loadBulk(List<String> tokens) throws SmartAPIException, IOException, ParseException {
        JSONObject payload = new JSONObject();
        payload.put("mode", "OHLC"); // You can change the mode as needed
        JSONObject exchangeTokens = new JSONObject();
        exchangeTokens.put("NSE", new JSONArray(tokens));
        payload.put("exchangeTokens", exchangeTokens);
        JSONObject response = angelBrokingService.getSmartConnect().marketData(payload);
        List<Map<String, Object>> marketData = (List<Map<String, Object>>) response.toMap().get("fetched");
        List<LiveTradingPriceDTO> ltps = new ArrayList<>();
        for (Map<String, Object> map1 : marketData) {
            putLTP(getLiveTradingPriceDTO(map1));
        }

    }

    public Double calculateProfitLoss(Double newVal, Double oldVal, Long quantity) throws ParseException {
        return df2.parse(df2.format((newVal - oldVal) * quantity)).doubleValue();

    }

    public static void main(String[] args) throws SmartAPIException, IOException {

        SmartConnect smartConnect = new SmartConnect();
        smartConnect.setApiKey("gsc8hr0K");
        User user = smartConnect.generateSession("S59446309", "2062", "154022");
        System.out.println("Refreshed.");
        smartConnect.setAccessToken(user.getAccessToken());
        smartConnect.setUserId(user.getUserId());

        JSONObject payload = new JSONObject();
        payload.put("mode", "OHLC"); // You can change the mode as needed
        JSONObject exchangeTokens = new JSONObject();
        JSONArray nseTokens = new JSONArray();
        nseTokens.put("383");
        nseTokens.put("10794");
        nseTokens.put("676");
        nseTokens.put("5097");
        exchangeTokens.put("NSE", nseTokens);
        payload.put("exchangeTokens", exchangeTokens);
        JSONObject response = smartConnect.marketData(payload);
        List<Map<String, Object>> marketData = (List<Map<String, Object>>) response.toMap().get("fetched");
        List<LiveTradingPriceDTO> ltps = new ArrayList<>();
        for (Map<String, Object> map1 : marketData) {
            ltps.add(getLiveTradingPriceDTO(map1));
        }
        System.out.println(ltps);

    }

    @NotNull
    private static LiveTradingPriceDTO getLiveTradingPriceDTO(Map<String, Object> map1) {
        JSONObject ltpData = new JSONObject(map1);
        LiveTradingPriceDTO ltp = new LiveTradingPriceDTO();
        ltp.setLtp(ltpData.getDouble("ltp"));
        ltp.setClosePrice(ltpData.getDouble("close"));
        ltp.setSymbolName(ltpData.getString("tradingSymbol").replace("-EQ", ""));
        ltp.setToken(ltpData.getString("symbolToken"));
        ltp.setLow(ltpData.getDouble("low"));
        ltp.setHigh(ltpData.getDouble("high"));
        ltp.setOpen(ltpData.getDouble("open"));
        ltp.setExchange(ltpData.getString("exchange"));
        return ltp;
    }


}
