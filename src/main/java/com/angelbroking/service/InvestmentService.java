package com.angelbroking.service;

import com.angelbroking.dto.LiveTradingPriceDTO;
import com.angelbroking.entity.Investment;
import com.angelbroking.repository.InvestmentRepository;
import com.angelbroking.smartapi.http.exceptions.SmartAPIException;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;


@Slf4j
@Service
@DependsOn("instrumentService")
public class InvestmentService {

    @Autowired
    CalculationService calculationService;

    @Autowired
    InvestmentRepository investmentRepository;

    @Autowired
    LTPComponent ltpComponent;

    DecimalFormat df2 = new DecimalFormat("#.##");

    @Value("${app.smartapi.username}")
    private String username;

    @Autowired
    AngelBrokingService angelBrokingService;

//    @Autowired
//    EmailNotificationService emailNotificationService;

    @Autowired
    InstrumentService instrumentService;

    @PostConstruct
    public void init() throws Exception, SmartAPIException {
        investmentRepository.deleteAll();
        List<Investment> investments = new ArrayList<>();

//        ltpComponent.loadTokenLTPData(investments.stream().map(Investment::getToken).collect(Collectors.toList()));

        if (!investments.isEmpty()) {
            investmentRepository.deleteAll();
            for (Investment investment : investments) {
                if (investment != null) {
                    DecimalFormat formatter = new DecimalFormat("#,##,##,###.00");
//                    investment.setDayProfitLossAsString("₹" + formatter.format(investment.getDayProfitLoss()));
//                    investment.setOverallProfitLossAsString("₹" + formatter.format(investment.getOverallProfitLoss()));
                    investment.setUsername("hshyamh4");
                    investmentRepository.save(investment);
                }
            }
        }

    }

    public static void main(String[] args) throws IOException {
        Resource resource = new ClassPathResource("data/investments.csv");
        List<String> otherInvestments = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream()))) {
            String line;
            log.info("Loading investments.csv file...");
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        }
    }

    public List<Investment> getOthersPortfolio() throws Exception {
        Resource resource = new ClassPathResource("data/investments.csv");
        List<Investment> investments = new ArrayList<>(/*readAllLines.size()*/);
        // Read the CSV file

        List<String> otherInvestments = new ArrayList<>();
        List<String> listOfTokens = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream()))) {
            String line;
            log.info("Loading investments.csv file...");
            while ((line = reader.readLine()) != null) {
                otherInvestments.add(line);
                String[] investmentData = line.split(",");
                String tokenBySymbol = instrumentService.getTokenBySymbol(investmentData[0]);
                log.info("{}:{} loaded", investmentData[0], tokenBySymbol);
                listOfTokens.add(tokenBySymbol);
            }

            ltpComponent.loadBulk(listOfTokens);

            for (String commaSeparatedLine : otherInvestments) {
                String[] investmentData = commaSeparatedLine.split(",");
                Double avgPrice = Double.valueOf(investmentData[2]);
                Long quantity = Long.valueOf(investmentData[1]);
                Integer status = Integer.valueOf(investmentData[3]);
                investments.add(recalculate(investmentData[0], avgPrice, quantity, status));
            }

        } catch (SmartAPIException e) {
            throw new RuntimeException(e);
        }

        return investments;

    }

    public List<Investment> getAngelBrokingPortfolio() throws ParseException, SmartAPIException, IOException {
        JSONObject holdings = angelBrokingService.getSmartConnect().getHolding();
        List<Investment> investments = new ArrayList<>();

        if (!(holdings.getBoolean("status") && "SUCCESS".equals(holdings.getString("message")))) {
//            emailNotificationService.send("Angle Broking portfolio service is not working", holdings.toString());
            return investments;
        }

        JSONArray jsonArray = holdings.getJSONArray("data");

        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            long quantity = jsonObject.getLong("quantity");
            Double avgPrice = df2.parse(df2.format(jsonObject.getDouble("averageprice"))).doubleValue();
            String symbol = jsonObject.getString("tradingsymbol");
            String token = jsonObject.getString("symboltoken");
            String exchange = jsonObject.getString("exchange");
            Double ltp = jsonObject.getDouble("ltp");
            Double close = jsonObject.getDouble("close");
            String product = jsonObject.getString("product");
            ltpComponent.loadMarketData(token);

            Optional<LiveTradingPriceDTO> ltpBySymbolOrToken = ltpComponent.getLTPBySymbolOrToken(symbol.replace("-EQ", ""));

            if (ltpBySymbolOrToken.isPresent()) {
                ltp = ltpBySymbolOrToken.get().getLtp();
                close = ltpBySymbolOrToken.get().getClosePrice();
            }

//            LiveTradingPriceDTO ltpDto = new LiveTradingPriceDTO();
//            ltpDto.setSymbolName(symbol);
//            ltpDto.setToken(token);
//            ltpDto.setClosePrice(close);
//            ltpDto.setLtp(ltp);
//            ltpComponent.putLTP(ltpDto);

            Investment investment = new Investment();
            investment.setSymbol(symbol);
            investment.setQuantity(quantity);
            investment.setAvgPrice(avgPrice);
//            investment.setSeg(exchange);
            investment.setToken(Long.valueOf(token));
//            investment.setLtp(ltp);

//            investment.setDayProfitLoss(df2.parse(df2.format((ltp - close) * quantity)).doubleValue());
//            investment.setDayChangePercentage(calculatePercentage(ltp, close));

//            investment.setOverallProfitLoss(df2.parse(df2.format((ltp - avgPrice) * quantity)).doubleValue());
//            investment.setOverallChangePercentage(calculatePercentage(ltp, avgPrice));

            investment.setCreatedDate(new Date());
//            investment.setStatus(Boolean.TRUE);
            investment.setUsername(username);
//            investment.setName(symbol.replace("-EQ", ""));
//            investment.setProductType(product);
            investments.add(investment);
        }

        return investments;

    }

    public Investment recalculate(String name, Double avgPrice, Long quantity, Integer status) throws Exception, SmartAPIException {

//        Optional<LastTradedPriceDTO> findLastTradedPriceDTOIfAny = marketService
//                .findLastTradedPrice(name.contains("-EQ") ? name : name + "-EQ");

        Optional<LiveTradingPriceDTO> ltpBySymbol = ltpComponent.getLTPBySymbol(name);
        Double newLtp = 0.0d;
        Double closePrice = 0.0d;
        String exchange = null;
        String token = "";
        if (ltpBySymbol.isPresent()) {
            LiveTradingPriceDTO data = ltpBySymbol.get();
            newLtp = data.getLtp();
            closePrice = data.getClosePrice();
            exchange = data.getExchange();
            token = data.getToken();
        }

        Investment investment = new Investment();
        investment.setSymbol(name);
        investment.setQuantity(quantity);
        investment.setAvgPrice(avgPrice);
//        investment.setSeg(exchange);
        investment.setToken(Long.valueOf(token));
//        investment.setLtp(newLtp);
//        investment.setDayProfitLoss(df2.parse(df2.format((newLtp - closePrice) * quantity)).doubleValue());
//        investment.setDayChangePercentage(calculatePercentage(newLtp, closePrice));
//        investment.setOverallProfitLoss(df2.parse(df2.format((newLtp - avgPrice) * quantity)).doubleValue());
//        investment.setOverallChangePercentage(calculatePercentage(newLtp, avgPrice));

        investment.setCreatedDate(new Date());
//        investment.setStatus(Boolean.TRUE);
        investment.setUsername(username);
//        investment.setName(name);
//        investment.setProductType(Constants.PRODUCT_DELIVERY);
//        investment.setStatus(status == 1);

        return investment;

    }

    public List<Investment> getActiveInvestments(String username) throws SmartAPIException, IOException, ParseException {
        return getInvestments(investmentRepository.findByUsernameAndStatus(username));
    }

    private List<Investment> getInvestments(List<Investment> investments) throws SmartAPIException, IOException, ParseException {
        for (Investment investment : investments) {
            Optional<LiveTradingPriceDTO> ltpByToken = ltpComponent.getLTPBySymbolOrToken(investment.getToken() + "");
            LiveTradingPriceDTO liveTradingPriceDTO = ltpByToken.get();
            Double newLtp = liveTradingPriceDTO.getLtp();
            Double preClose = liveTradingPriceDTO.getClosePrice();

            investment.setLtp(newLtp);
            investment.setDayProfitLossPercentage(calculationService.calculatePercentage(newLtp, preClose));
            investment.setDayProfitLoss(calculationService.calculateProfitLoss(newLtp, preClose, investment.getQuantity()));

            investment.setCumulativeProfitOrLossPercentage(calculationService.calculatePercentage(newLtp, investment.getAvgPrice()));
            investment.setCumulativeProfitOrLoss(calculationService.calculateProfitLoss(newLtp, investment.getAvgPrice(), investment.getQuantity()));
        }

        return investments;
    }

    public List<Investment> getInvestments() {
        return investmentRepository.findInvestments();
    }

    public Double getTotalInvestment(String username) throws ParseException {
        return df2.parse(df2.format(investmentRepository.getTotalInvestment(username))).doubleValue();
    }

    public Double getCurrentValue(String username) throws ParseException {
        return 0.0d;
    }

    private Double calculatePercentage(Double newValue, Double oldValue) {
        try {
            double percentage = (newValue - oldValue) / oldValue;
            return df2.parse(df2.format(percentage * 100)).doubleValue();
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return 0D;
    }

    public void save(Investment investment) {
        investmentRepository.save(investment);
    }

    public List<Long> getAllInvestmentTokens() {
        return investmentRepository.findAllTokens();
    }


    public Investment createInvestment(Investment newInvestment) {
        newInvestment.setCreatedDate(new Date());
        newInvestment.setUsername(SecurityContextHolder.getContext().getAuthentication().getName());
        return investmentRepository.save(newInvestment);
    }

}
