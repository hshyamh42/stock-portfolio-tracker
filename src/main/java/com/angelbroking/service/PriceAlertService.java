package com.angelbroking.service;

import com.angelbroking.dto.LastTradedPriceDTO;
import com.angelbroking.dto.LastTradedPriceDTO.Data;
import com.angelbroking.entity.PriceAlert;
import com.angelbroking.repository.PriceAlertRepository;
import com.angelbroking.smartapi.http.exceptions.SmartAPIException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.util.Date;
import java.util.List;
import java.util.Optional;

//@Service
public class PriceAlertService {

    @Autowired
    PriceAlertRepository priceNotificationRepository;

    @Autowired
    MarketService marketService;


    //    @Autowired
    LTPComponent ltpComponent;

    //    @Autowired
    EmailNotificationService emailNotificationService;

    DecimalFormat df2 = new DecimalFormat("#.##");

    @Value("${app.smartapi.username}")
    private String username;

    @PostConstruct
    public void init() throws Exception {
        URL resource = getClass().getClassLoader().getResource("data/price_notification.csv");
        if (resource == null) {
            return;
        }
        List<String> readAllLines = Files.readAllLines(Paths.get(resource.toURI()));
        for (String line : readAllLines) {
            String[] splittedData = line.split(",");
            if (splittedData.length != 6) {
                continue;
            }
            String name = splittedData[0];
            Double triggerPrice = Double.valueOf(splittedData[1]);
            Double triggerPercentage = Double.valueOf(splittedData[2]);
            String triggerCondition = splittedData[3];
            String username = splittedData[4];
            String email = splittedData[5];

            List<PriceAlert> existingAlerts = priceNotificationRepository.findBy(name, triggerPrice, triggerPercentage, triggerCondition,
                    username);
            if (!existingAlerts.isEmpty()) {
                for (PriceAlert alert : existingAlerts) {
                    alert.setEmail(email);
                }
                priceNotificationRepository.saveAll(existingAlerts);
                continue;
            }

            Optional<LastTradedPriceDTO> lastTradedPriceDTOIfAny = marketService
                    .findLastTradedPrice(name.contains("-EQ") ? name : name + "-EQ");

            if (lastTradedPriceDTOIfAny.isPresent()) {
                LastTradedPriceDTO lastTradedPriceDTO = lastTradedPriceDTOIfAny.get();

                PriceAlert alert = new PriceAlert();
                Data data = lastTradedPriceDTO.getData();
                alert.setName(name);
                alert.setLtp(data.getLtp());
                alert.setSeg(data.getExchange());
                alert.setSymbol(data.getTradingsymbol());
                alert.setToken(Long.valueOf(data.getSymboltoken()));
                alert.setTriggerPrice(triggerPrice);
                alert.setCreatedDate(new Date());
                alert.setTriggerPercentage(triggerPercentage);
                alert.setTriggerCondition(triggerCondition);
                alert.setSentNotification("N");
                alert.setUsername(username);
                alert.setEmail(email);
                priceNotificationRepository.save(alert);
            }
        }
    }

    public List<Long> getAllNotifyTokens() {
        return priceNotificationRepository.findAllTokens();
    }

    @Scheduled(fixedDelay = 10000)
    public void process() throws SmartAPIException, IOException, ParseException {
        for (PriceAlert priceAlert : priceNotificationRepository.findAll()) {
            if ("Y".equals(priceAlert.hasNotified())) {
                continue;
            }

//			Map<String, Object> liveData = tickerService.get(priceAlert.getToken()+"");
//			if (liveData == null) {
//				return;
//			}
//			Double newLtp = Double.valueOf(liveData.get("ltp").toString());
            Optional<Double> ltpByToken = ltpComponent.getLTPByToken(priceAlert.getToken() + "");
            if (!ltpByToken.isPresent()) {
                return;
            }
            Double newLtp = ltpByToken.get();
            if (priceAlert.getTriggerPrice() != 0) {
                if ("LE".equals(priceAlert.getTriggerCondition()) && Double.compare(newLtp, priceAlert.getTriggerPrice()) <= 0) {
                    emailNotificationService.sendHtml("Price Alert",
                            getHtmlBodyForPriceChange(priceAlert.getName(), priceAlert.getTriggerPrice(), newLtp), priceAlert.getEmail());
                }

                if ("GE".equals(priceAlert.getTriggerCondition()) && Double.compare(newLtp, priceAlert.getTriggerPrice()) >= 0) {
                    emailNotificationService.sendHtml("Price Alert",
                            getHtmlBodyForPriceChange(priceAlert.getName(), priceAlert.getTriggerPrice(), newLtp), priceAlert.getEmail());
                }
            }

            if (priceAlert.getTriggerPercentage() != 0) {

                Double calculatePercentage = calculatePercentage(newLtp, priceAlert.getLtp());

                if ("LE".equals(priceAlert.getTriggerCondition())
                        && Double.compare(priceAlert.getTriggerPercentage(), calculatePercentage) <= 0) {
                    emailNotificationService.sendHtml("Price Alert", getHtmlBodyForPercentageChange(priceAlert.getName(),
                                    priceAlert.getTriggerPercentage(), newLtp, priceAlert.getLtp(), calculatePercentage, "LE"),
                            priceAlert.getEmail());
                }

                if ("GE".equals(priceAlert.getTriggerCondition())
                        && Double.compare(priceAlert.getTriggerPercentage(), calculatePercentage) >= 0) {
                    emailNotificationService.sendHtml("Price Alert", getHtmlBodyForPercentageChange(priceAlert.getName(),
                                    priceAlert.getTriggerPercentage(), newLtp, priceAlert.getLtp(), calculatePercentage, "GE"),
                            priceAlert.getEmail());
                }
            }

            priceAlert.setSentNotification("Y");
            priceNotificationRepository.save(priceAlert);

        }
    }

    private String getHtmlBodyForPriceChange(String symbol, Double alertPrice, Double ltp) {
        String emailBody = "<html><style>table {font-family: arial, sans-serif;border-collapse: collapse;width: 100%;}td, th {border: 1px solid #dddddd;text-align: left; padding: 5px;}tr:nth-child(odd) {background-color: #dddddd;}</style><body><table><tr><th>Symbol</th><th>Alert Price</th><th>LTP</th></tr>";
        emailBody += String.format("<tr><td>%s</td><td>%s</td><td>%s</td></tr></table></body></html>", symbol, alertPrice, ltp);
        return emailBody;
    }

    private String getHtmlBodyForPercentageChange(String symbol, Double alertPricePercentage, Double newLtp, Double oldLtp,
                                                  Double latestPercentage, String condition) {
        String emailBody = "<html><head><style>table {font-family: arial, sans-serif;border-collapse: collapse;width: 100%;} td, th {border: 1px solid #dddddd;text-align: left;padding: 8px;} tr:nth-child(odd) {background-color: #dddddd;}</style></head><body>";
        emailBody += "<table><tr><th>Symbol</th><th>Old LTP</th><th>New LTP</th><th>Latest Change %</th><th>Trigger Change %</th></tr>";
        if ("LE".equals(condition)) {
            emailBody = emailBody + String.format(
                    "<tr><td>%s</td><td>%s</td><td>%s</td><td><span style='color: red'>%s</span></td><td>%s</td></tr></table></body></html>",
                    symbol, oldLtp, newLtp, latestPercentage, alertPricePercentage);
        } else {
            emailBody = emailBody + String.format(
                    "<tr><td>%s</td><td>%s</td><td>%s</td><td><span style='color: green'>%s</span></td><td>%s</td></tr></table></body></html>",
                    symbol, oldLtp, newLtp, "+" + latestPercentage, alertPricePercentage);
        }
        return emailBody;
    }

    public Double calculatePercentage(Double latest, Double old) {
        try {
            double percentage = (latest - old) / old;
            return df2.parse(df2.format(percentage * 100)).doubleValue();
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return 0D;
    }

}
