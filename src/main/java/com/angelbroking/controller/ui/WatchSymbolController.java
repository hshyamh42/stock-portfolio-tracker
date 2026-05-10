package com.angelbroking.controller.ui;

import com.angelbroking.entity.Investment;
import com.angelbroking.service.AngelBrokingService;
import com.angelbroking.service.InvestmentService;
import com.angelbroking.service.WatchSymbolService;
import com.angelbroking.smartapi.http.exceptions.SmartAPIException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.text.ParseException;
import java.util.HashMap;
import java.util.Map;

import static org.apache.commons.lang3.StringUtils.trimToNull;

@RestController
@Slf4j
public class WatchSymbolController {

    @Autowired
    WatchSymbolService watchSymbolService;

    @Autowired
    AngelBrokingService angelBrokingService;

    @Autowired
    InvestmentService investmentService;


    @PostMapping("/watchlist")
    public String refreshToken1(@RequestParam("watchSymbol") String watchSymbol, @RequestParam("watchToken") String token) throws SmartAPIException, IOException, ParseException {
        log.info("watch symbol:{}, token:{}", watchSymbol, token);
        watchSymbolService.addToWatchList(watchSymbol, token);
        return "redirect:/dashboard";
    }


    @PostMapping("/addInvestment")
    @ResponseBody
    public String refreshToken(@RequestBody Map<String, String> formData) throws SmartAPIException, IOException, ParseException {
        if (trimToNull(formData.get("investedQty")) == null) {
            return refreshToken1(formData.get("watchSymbol"), formData.get("watchToken"));
        }
        Investment investment = new Investment();
        investment.setSymbol(formData.get("watchSymbol"));
        investment.setQuantity(Long.valueOf(formData.get("investedQty")));
        investment.setToken(Long.valueOf(formData.get("watchToken")));
        investment.setAvgPrice(Double.valueOf(formData.get("investedAvg")));
        Investment investment1 = investmentService.createInvestment(investment);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Form submitted successfully! Name: " + investment1.getId());

        return "redirect:/dashboard";
    }

}
