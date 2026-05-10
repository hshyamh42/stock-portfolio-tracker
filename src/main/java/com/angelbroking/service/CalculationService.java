package com.angelbroking.service;

import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.text.ParseException;

@Service
public class CalculationService {

    DecimalFormat df2 = new DecimalFormat("#.##");

    public Double calculatePercentage(Double newValue, Double oldValue) {
        try {
            double percentage = (newValue - oldValue) / oldValue;
            return df2.parse(df2.format(percentage * 100)).doubleValue();
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return 0D;
    }

    public Double calculateProfitLoss(Double newVal, Double oldVal, Long quantity) throws ParseException {
        return df2.parse(df2.format((newVal - oldVal) * quantity)).doubleValue();

    }
}
