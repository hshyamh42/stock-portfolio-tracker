package com.angelbroking.service;

import com.angelbroking.dto.InstrumentDTO;
import com.angelbroking.dto.TopGainerDTO;
import com.angelbroking.smartapi.SmartConnect;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.text.DecimalFormat;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
@DependsOn("instrumentService")
public class HistoryService {

    @Autowired
    AngelBrokingService angelBrokingService;

    @Autowired
    InstrumentService instrumentService;

    List<TopGainerDTO> topRecords = null;

    @Value("${history.last.week.compare.symbols.limit}")
    private int limitToCompare;

    @Value("${history.last.week.top.gainer.symbols.limit:100}")
    private int limitToDisplay;

    @PostConstruct
    public void init() throws IOException {
        topRecords = getTopGainers(100);
    }

    public List<TopGainerDTO> getTopGainers(int limit) throws IOException {
        if (topRecords != null) {
            return topRecords;
        }
        DecimalFormat df = new DecimalFormat("#.00");
        SmartConnect smartConnect = angelBrokingService.getSmartConnect();
        InstrumentDTO[] instrumentDTOS = instrumentService.findAllInstruments();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime lastMonday = now.with(DayOfWeek.MONDAY).minusWeeks(1)
                .with(LocalTime.MIN);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        String lastMondayTimeAsString = lastMonday.format(formatter);
        LocalDateTime lastFriday = now.with(DayOfWeek.FRIDAY).minusWeeks(1)
                .with(LocalTime.MAX);
        String lastFridayTimeAsString = lastFriday.format(formatter);

        Map<String, Double> weeklyChange = new HashMap<>();
        for (int index = 0; index < limitToCompare; index++) {
            InstrumentDTO instrumentDTO = instrumentDTOS[index];
            if (!(instrumentDTO.getSymbol().endsWith("-EQ") && "NSE".equalsIgnoreCase(instrumentDTO.getSeg()))) {
                continue;
            }

            log.info("instrumentDTO: {}, Token : {} ", instrumentDTO.getSymbol(), instrumentDTO.getToken());

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("exchange", "NSE");
            jsonObject.put("symboltoken", instrumentDTO.getToken());
            jsonObject.put("interval", "ONE_DAY");
            jsonObject.put("fromdate", lastMondayTimeAsString);
            jsonObject.put("todate", lastFridayTimeAsString);

            ArrayList<?> objects = smartConnect.candleData(jsonObject);
            if (objects == null || objects.isEmpty()) {
                continue;
            }
            ArrayList<?> monday = (ArrayList<?>) objects.get(0);
            Double openingPriceOnMonday = (Double) monday.get(1);
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
//            Double high = (Double) monday.get(2);
//            Double low = (Double) monday.get(3);
//            Double close = (Double) monday.get(4);

            ArrayList<?> friday = (ArrayList<?>) objects.get(objects.size() - 1);
            Double closingPriceOnFriday = (Double) friday.get(4);

            Double diff = (closingPriceOnFriday - openingPriceOnMonday);
            double diff1 = diff / openingPriceOnMonday;
            Double percentageOfChange = diff1 * 100;

            String percentageOfChangeAsString = df.format(percentageOfChange);

            log.info("Symbol : {} open: {} close:{}, change: {}", instrumentDTO.getSymbol(), openingPriceOnMonday, closingPriceOnFriday, percentageOfChangeAsString);
            weeklyChange.put(instrumentDTO.getSymbol().replace("-EQ", ""), Double.valueOf(percentageOfChangeAsString));


        }

        Set<Map.Entry<String, Double>> entries = sortByValue(weeklyChange, limitToDisplay).entrySet();
        List<TopGainerDTO> topRecords = new ArrayList<>(limitToDisplay);
        for (Map.Entry<String, Double> entry : entries) {
            TopGainerDTO top = new TopGainerDTO();
            top.setSymbol(entry.getKey());
            top.setChange(entry.getValue());
            topRecords.add(top);
        }

        return topRecords;
    }

    public static <K, V extends Comparable<? super V>> Map<K, V> sortByValue(Map<K, V> map, int limit) {
        List<Map.Entry<K, V>> list = new ArrayList<>(map.entrySet());
        list.sort(Map.Entry.comparingByValue(Comparator.reverseOrder())); // Sort in descending order

        Map<K, V> result = new LinkedHashMap<>();
        int count = 0;
        for (Map.Entry<K, V> entry : list) {
            if (count >= limit) break;
            result.put(entry.getKey(), entry.getValue());
            count++;
        }

        return result;
    }


}
