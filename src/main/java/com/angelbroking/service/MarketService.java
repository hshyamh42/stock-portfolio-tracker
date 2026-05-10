package com.angelbroking.service;

import com.angelbroking.dto.LastTradedPriceDTO;
import com.angelbroking.dto.LastTradedPriceDTO.Data;
import com.angelbroking.entity.HistoricalData;
import com.angelbroking.entity.Instrument;
import com.angelbroking.entity.LastTradedPrice;
import com.angelbroking.repository.HistoricalDataRepository;
import com.angelbroking.repository.LastTradedPriceRepository;
import com.angelbroking.smartapi.SmartConnect;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.DependsOn;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.util.*;

@Service
@DependsOn("instrumentService")
public class MarketService {

    @Autowired
    AngelBrokingService angelBrokingService;

    @Autowired
    InstrumentService instrumentService;

    DecimalFormat df2 = new DecimalFormat("#.##");

    @Autowired
    LastTradedPriceRepository lastTradedPriceRepository;

    @Autowired
    HistoricalDataRepository historicalDataRepository;

    @Value("${app.market.init.data.loading}")
    private Boolean isDataLoadingEnabled;

    @Scheduled(cron = "0 0 12 ? * MON-FRI")
//	@PostConstruct
    public void init() {
        if (!isDataLoadingEnabled) {
            return;
        }
//        loadLastTradedData();
    }

//    public String loadLastTradedData() throws IOException {
//        System.out.println("Loading last traded price information...");
//        SmartConnect smartConnect = angelBrokingService.getSmartConnect();
//        Iterable<Instrument> allRecords = instrumentService.findAll();
//
//        List<LastTradedPrice> listOfLastTradedPrice = new ArrayList<>();
//
//        for (Instrument instrument : allRecords) {
////			smartConnect.getLTP(instrument.getSeg(), instrument.getSymbol(),
////					instrument.getToken());
//            LastTradedPriceDTO ltpJsonPojo = new LastTradedPriceDTO();
//            LastTradedPrice lastTradedPrice = new LastTradedPrice();
//
//            Data data = ltpJsonPojo.getData();
//            if (data == null) {
//                continue;
//            }
//            lastTradedPrice.setClose(data.getClose());
//            lastTradedPrice.setHigh(data.getHigh());
//            lastTradedPrice.setLow(data.getLow());
//            lastTradedPrice.setLtp(data.getLtp());
//            lastTradedPrice.setOpen(data.getOpen());
//            lastTradedPrice.setSymbol(data.getTradingsymbol());
//            lastTradedPrice.setToken(data.getSymboltoken());
//            lastTradedPrice.setName(instrument.getName());
//            lastTradedPrice.setSeg(data.getExchange());
//            Double calculatePercentage = calculatePercentage(data.getLtp(), data.getClose());
//            lastTradedPrice.setChangePercentage(calculatePercentage);
//            lastTradedPrice.setCreatedDate(new Date());
//            listOfLastTradedPrice.add(lastTradedPrice);
//
//        }
//        if (!listOfLastTradedPrice.isEmpty()) {
//            lastTradedPriceRepository.deleteAll();
//            lastTradedPriceRepository.saveAll(listOfLastTradedPrice);
//            System.out.println("Loading last traded price information...Done");
//        }
//
//        return "SUCCESS";
//    }

    @Scheduled(cron = "0 30 18 ? * MON-FRI")
    public String feedHistoricalData() {
        System.out.println("Historical data feeding...");
        long start = System.currentTimeMillis();
        SmartConnect smartConnect = angelBrokingService.getSmartConnect();
        Iterable<Instrument> allRecords = instrumentService.findAll();

        List<HistoricalData> listOfLastTradedPrice = new ArrayList<>();

        for (Instrument instrument : allRecords) {
//			LastTradedPriceDTO ltpJsonPojo = smartConnect.getLTPJsonPojo(instrument.getSeg(), instrument.getSymbol(),
//					instrument.getToken());
            LastTradedPriceDTO ltpJsonPojo = new LastTradedPriceDTO();
            HistoricalData lastTradedPrice = new HistoricalData();

            Data data = ltpJsonPojo.getData();
            if (data == null) {
                continue;
            }
            lastTradedPrice.setClose(data.getClose());
            lastTradedPrice.setHigh(data.getHigh());
            lastTradedPrice.setLow(data.getLow());
            lastTradedPrice.setLtp(data.getLtp());
            lastTradedPrice.setOpen(data.getOpen());
            lastTradedPrice.setSymbol(data.getTradingsymbol());
            lastTradedPrice.setToken(data.getSymboltoken());
            lastTradedPrice.setName(instrument.getName());
            lastTradedPrice.setSeg(data.getExchange());
            Double calculatePercentage = calculatePercentage(data.getLtp(), data.getClose());
            lastTradedPrice.setChangePercentage(calculatePercentage);
            lastTradedPrice.setCreatedDate(new Date());
            listOfLastTradedPrice.add(lastTradedPrice);

        }
        historicalDataRepository.saveAll(listOfLastTradedPrice);
        long end = System.currentTimeMillis();

        System.out.println((end - start) + " millies");

        return "SUCCESS";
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

    public Double calculateProfitLoss(Double newVal, Double oldVal, Long quantity) throws ParseException {
        return df2.parse(df2.format((newVal - oldVal) * quantity)).doubleValue();

    }

    public List<LastTradedPrice> findTodayTopGainers() {
        return lastTradedPriceRepository.findTop6ByOrderByChangePercentageDesc();
    }

    public List<LastTradedPrice> findTodayTopLosers() {
        return lastTradedPriceRepository.findTop3ByOrderByChangePercentage();
    }

    public List<LastTradedPrice> findTodayTopGainerLosers() {
        List<LastTradedPrice> shareMarketResults = new ArrayList<>(6);
        shareMarketResults.addAll(findTodayTopGainers());
        shareMarketResults.addAll(findTodayTopLosers());
        return shareMarketResults;
    }

    public Optional<LastTradedPriceDTO> findLastTradedPrice(String symbol) {
        Optional<Instrument> findInstrumentBySymbol = instrumentService.findInstrumentBySymbol(symbol);

        if (findInstrumentBySymbol.isPresent()) {
            Instrument instrument = findInstrumentBySymbol.get();
            SmartConnect smartConnect = angelBrokingService.getSmartConnect();
            JSONObject ltpJsonPojo = smartConnect.getLTP(instrument.getSeg(), instrument.getSymbol(),
                    instrument.getToken());

            JSONObject dataFromLTP = new JSONObject(ltpJsonPojo.toMap());

            LastTradedPriceDTO ltpJsonPojo1 = new LastTradedPriceDTO();

//            ltpJsonPojo1.setStatus(dataFromLTP.getBoolean("status"));
//            ltpJsonPojo1.setMessage(dataFromLTP.getString("message"));

            Data data = new Data();
            data.setExchange(dataFromLTP.getString("exchange"));
            data.setTradingsymbol(dataFromLTP.getString("tradingsymbol"));
            data.setSymboltoken(dataFromLTP.getString("symboltoken"));
            data.setOpen(dataFromLTP.getDouble("open"));
            data.setHigh(dataFromLTP.getDouble("high"));
            data.setLow(dataFromLTP.getDouble("low"));
            data.setClose(dataFromLTP.getDouble("close"));
            data.setLtp(dataFromLTP.getDouble("ltp"));
            ltpJsonPojo1.setData(data);
            return Optional.of(ltpJsonPojo1);
        }

        return Optional.empty();

    }

    public List<LastTradedPrice> findTodayTopGainersWeekly() {
        return lastTradedPriceRepository.findTop6ByOrderByChangePercentageDesc();
    }

    public List<Object[]> findTopGainerLastweek() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        int i = calendar.get(Calendar.DAY_OF_WEEK) - calendar.getFirstDayOfWeek();
        calendar.add(Calendar.DATE, -i - 6);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);

        Date start = calendar.getTime();
        calendar.add(Calendar.DATE, 4);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        Date end = calendar.getTime();

        return historicalDataRepository.findTopGainers(start, end);
    }

    public List<Object[]> findTopGainerSoFar() {
        return historicalDataRepository.findTopGainersSoFar();
    }

}
