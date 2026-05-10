package com.angelbroking.service;

import com.angelbroking.dto.LiveTradingPriceDTO;
import com.angelbroking.entity.WatchSymbol;
import com.angelbroking.repository.WatchSymbolRepository;
import com.angelbroking.smartapi.http.exceptions.SmartAPIException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class WatchSymbolService {

    DecimalFormat df2 = new DecimalFormat("#.##");

    @Autowired
    InvestmentService investmentService;

    @Autowired
    WatchSymbolRepository watchSymbolRepository;

    @Autowired
    LTPComponent ltpComponent;


    public String addToWatchList(String symbolName, String token) throws SmartAPIException, IOException, ParseException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        WatchSymbol watchSymbol = new WatchSymbol();
        watchSymbol.setSymbolName(symbolName);
        watchSymbol.setToken(token);
        Optional<Double> ltpByToken = ltpComponent.getLTPByToken(token);
        ltpByToken.ifPresent(watchSymbol::setPriceAtCreationDate);
        watchSymbol.setCreationDate(new SimpleDateFormat("dd-MMM-yyyy").format(new Date()));
        watchSymbol.setAppUserName(auth.getName());
        watchSymbolRepository.save(watchSymbol);
        return "SUCCESS";
    }

    public List<WatchSymbol> getWatchList(String username) throws SmartAPIException, IOException, ParseException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        List<WatchSymbol> watchSymbolList = watchSymbolRepository.findByAppUserName(auth.getName());
        for (WatchSymbol symbol : watchSymbolList) {
            Optional<LiveTradingPriceDTO> ltpBySymbolOrToken = ltpComponent.getLTPBySymbolOrToken(symbol.getToken());
            if(ltpBySymbolOrToken.isPresent()){
                LiveTradingPriceDTO liveTradingPriceDTO = ltpBySymbolOrToken.get();
                symbol.setCurrentPrice(liveTradingPriceDTO.getLtp());
                symbol.setOverallChangePercentage(calculatePercentage(liveTradingPriceDTO.getLtp(), symbol.getPriceAtCreationDate()));
                symbol.setOverallProfitLoss(df2.parse(df2.format(liveTradingPriceDTO.getLtp()-symbol.getPriceAtCreationDate())).doubleValue());

            }

        }

        return watchSymbolList;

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


}
