package com.angelbroking.service;

import com.angelbroking.dto.LiveTradingPriceDTO;
import com.angelbroking.smartapi.http.exceptions.SmartAPIException;
import com.angelbroking.smartapi.models.*;
import com.angelbroking.smartapi.ticker.SmartStreamListener;
import com.angelbroking.smartapi.ticker.SmartStreamTicker;
import com.neovisionaries.ws.client.WebSocketException;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.text.ParseException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class TickerService {

    private ConcurrentHashMap<String, Map<String, Object>> liveMarketData;

    @Autowired
    AngelBrokingService angelBrokingService;

    User user;

    @Value("${app.smartapi.username}")
    private String username;

    @Autowired
    LTPComponent ltpService;

    @Autowired
    InstrumentService instrumentService;

    private Map<String, String> tokenMap = new HashMap<>();

//    @PostConstruct
//    public void init() throws WebSocketException {
//        this.user = angelBrokingService.getUser();
//        this.liveMarketData = new ConcurrentHashMap<>();
//        List<Investment> activeInvestments = investmentService.getInvestments();
//        for (Investment investment : activeInvestments) {
//            tokenMap.put(investment.getToken() + "", investment.getName());
//            List<Investment> investments = investmentMap.get(investment.getToken() + "");
//            if (investments == null) {
//                investments = new ArrayList<>();
//            }
//            investments.add(investment);
//            investmentMap.put(investment.getToken() + "", investments);
//        }
//        process();
//    }

    @PostConstruct
    public void process() throws WebSocketException, IOException, SmartAPIException {
        this.user = angelBrokingService.getUser();
        log.info("User : {} ", user);
        SmartStreamTicker smartStreamTicker = getSmartStreamTicker();
        Set<TokenID> tokenSet = new HashSet<>();

        tokenSet.add(new TokenID(ExchangeType.NSE_CM, "7412"));
        tokenSet.add(new TokenID(ExchangeType.NSE_CM, "522"));
        tokenSet.add(new TokenID(ExchangeType.NSE_CM, "3499"));


        tokenSet.add(new TokenID(ExchangeType.NSE_CM, "383"));
        tokenSet.add(new TokenID(ExchangeType.NSE_CM, "10794"));
        tokenSet.add(new TokenID(ExchangeType.NSE_CM, "676"));
        tokenSet.add(new TokenID(ExchangeType.NSE_CM, "5097"));


        smartStreamTicker.subscribe(SmartStreamSubsMode.LTP, tokenSet);
        log.info("connected : {}", smartStreamTicker.isConnectionOpen());
    }

    @NotNull
    private SmartStreamTicker getSmartStreamTicker() throws WebSocketException {
        SmartStreamListener smartStreamListener = new SmartStreamListener() {
            @Override
            public void onLTPArrival(LTP ltp) throws ParseException {
                String token = ltp.getToken().getToken().replace("\u0000", "");
                String symbolName = instrumentService.getSymbolByToken(token);
                double newLtp = (double) ltp.getLastTradedPrice() / 100;
                ltpService.putLTP(token, symbolName, newLtp);
//                log.info("onLTPArrival : {}", symbolName);
            }

            @Override
            public void onQuoteArrival(Quote quote) throws ParseException {
                String token = quote.getToken().getToken().replace("\u0000", "");
                String symbolName = instrumentService.getSymbolByToken(token);
                double newLtp = (double) quote.getLastTradedPrice() / 100;
                double preClose = (double) quote.getClosePrice() / 100;
                LiveTradingPriceDTO liveTradingPriceDTO = new LiveTradingPriceDTO();
                liveTradingPriceDTO.setLtp(newLtp);
                liveTradingPriceDTO.setClosePrice(preClose);
                liveTradingPriceDTO.setToken(token);
                liveTradingPriceDTO.setSymbolName(symbolName.replace("-EQ", ""));
                ltpService.putLTP(liveTradingPriceDTO);
//                log.info("onQuoteArrival : {}", symbolName);
            }

            @Override
            public void onSnapQuoteArrival(SnapQuote snapQuote) {
                log.info("onSnapQuoteArrival :{}", snapQuote);
            }

            @Override
            public void onDepthArrival(Depth depth) {
                log.info("onDepthArrival :{}", depth);
            }

            @Override
            public void onConnected() {
                log.info("connected successfully");
            }

            @Override
            public void onDisconnected() {

            }

            @Override
            public void onError(SmartStreamError smartStreamError) {
                log.info("SmartStreamError : {}", smartStreamError);
            }

            @Override
            public void onPong() {

            }

        };

        SmartStreamTicker smartStreamTicker = new SmartStreamTicker(this.user.getUserId(), this.user.getFeedToken(), smartStreamListener);
        smartStreamTicker.connect();

        return smartStreamTicker;
    }

}
