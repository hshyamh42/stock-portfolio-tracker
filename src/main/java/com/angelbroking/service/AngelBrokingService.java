package com.angelbroking.service;

import com.angelbroking.smartapi.SmartConnect;
import com.angelbroking.smartapi.models.User;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.warrenstrange.googleauth.GoogleAuthenticator;
import javax.annotation.PostConstruct;

@Service
@Slf4j
public class AngelBrokingService {

    @Value("${app.smartapi.apikey}")
    private String apiKey;

    @Value("${app.smartapi.username}")
    private String username;

    @Value("${app.smartapi.password}")
    private String password;

    @Value("${app.smartapi.clientId}")
    private String clientId;

    @Value("${app.smartapi.clientId.pin}")
    private String pin;

    @Getter
    private SmartConnect smartConnect;

    @Value("${app.angel.broking.connect}")
    private Boolean isEnabledToConnect;

    @Value("${app.smartapi.clientId.totp}")
    private String totp;

    @Value("${app.smartapi.clientId.totp.secret}")
    private String totpSecret;


    @Getter
    private User user;

    @PostConstruct
    public void init() {
        if (!isEnabledToConnect) {
            return;
        }
        if (smartConnect == null) {
            GoogleAuthenticator gAuth = new GoogleAuthenticator();
//            String secret = "YJN4HJFZHHCP5MQSK3C4HKCAZY"; // Base32 encoded secret S59446309 Angle One

            String totp = gAuth.getTotpPassword(totpSecret)+"";

            // Generate the current TOTP code
            log.info("Connecting to AngelOne");
            smartConnect = new SmartConnect();
            smartConnect.setApiKey(apiKey);
            log.info("TOTP : {} ", totp);
            this.user = smartConnect.generateSession(clientId, pin, totp);

            smartConnect.setAccessToken(user.getAccessToken());
            smartConnect.setUserId(user.getUserId());
        }

    }

    public void refreshSmartConnect(String totp) {
        if (!isEnabledToConnect) {
            return;
        }
        smartConnect = new SmartConnect();
        smartConnect.setApiKey(apiKey);
        log.info("TOTP : {} ", totp);
        this.user = smartConnect.generateSession(clientId, pin, totp);
        System.out.println("Refreshed.");
        smartConnect.setAccessToken(user.getAccessToken());
        smartConnect.setUserId(user.getUserId());

    }



}
