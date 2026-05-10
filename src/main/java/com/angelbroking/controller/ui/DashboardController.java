package com.angelbroking.controller.ui;

import com.angelbroking.config.UserStorage;
import com.angelbroking.dto.LiveTradingPriceDTO;
import com.angelbroking.entity.Investment;
import com.angelbroking.service.*;
import com.angelbroking.smartapi.http.exceptions.SmartAPIException;
import com.angelbroking.smartapi.models.ExchangeType;
import com.angelbroking.smartapi.models.TokenID;
import com.angelbroking.smartapi.models.User;
import com.neovisionaries.ws.client.WebSocketException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.context.annotation.SessionScope;

import java.io.IOException;
import java.net.URISyntaxException;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Controller
@Slf4j
@SessionScope
public class DashboardController {

    @Autowired
    private UserStorage userStorage;

    DecimalFormat formatter = new DecimalFormat("#,##,##,###.00");

    @Autowired
    InvestmentService investmentService;

    @Autowired
    SimpMessagingTemplate template;

    @Autowired
    AngelBrokingService angelBrokingService;

    @Value("${app.smartapi.username}")
    private String username;


    @Autowired
    LTPComponent ltpComponent;

    @Autowired
    WatchSymbolService watchSymbolService;

    @Autowired
    HistoryService historyService;

    @Autowired
    CalculationService calculationService;

    Map<String, List<Investment>> investmentsByUsername = new ConcurrentHashMap<>();

    private String loggedInUsername;

    @GetMapping("/dashboard")
    public String dashboard(Model model) throws ParseException, SmartAPIException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String appLoggedInUsername = auth.getName();
        this.loggedInUsername = appLoggedInUsername;
        User user = angelBrokingService.getUser();
        model.addAttribute("investments", investmentService.getActiveInvestments(auth.getName()));
        model.addAttribute("totalInvestment", investmentService.getTotalInvestment(appLoggedInUsername));
        model.addAttribute("currentValue", investmentService.getCurrentValue(appLoggedInUsername));

        model.addAttribute("totalInvestmentAsString", "₹" + formatter.format(investmentService.getTotalInvestment(appLoggedInUsername)));
        model.addAttribute("currentValueAsString", "₹" + formatter.format(investmentService.getCurrentValue(appLoggedInUsername)));
        model.addAttribute("profitOrLoss", investmentService.getCurrentValue(appLoggedInUsername) - investmentService.getTotalInvestment(appLoggedInUsername));
        model.addAttribute("profitOrLossAsString", "₹" + formatter.format(investmentService.getCurrentValue(appLoggedInUsername) - investmentService.getTotalInvestment(appLoggedInUsername)));
        model.addAttribute("watchList", watchSymbolService.getWatchList(auth.getName()));
        model.addAttribute("topGainers", historyService.getTopGainers(100));

//		model.addAttribute("lastWeekGainers", marketService.findTopGainerLastweek());
//		model.addAttribute("topGainersSoFar", marketService.findTopGainerSoFar());
//		tickerUsage(username, user.getFeedToken(), investmentService.getActiveInvestments(username));
//		liveUpdate();
        return "main"; // view
    }

    @PostMapping("/refreshToken")
    public String refreshToken(@RequestParam("totp") String totp) {
        if (StringUtils.isNoneEmpty(totp) && StringUtils.isNumeric(totp)) {
            angelBrokingService.refreshSmartConnect(totp);
        }
        return "redirect:/dashboard";
    }


    //	@Scheduled(fixedDelay = 10000L)
    @SendTo("/topic/greetings")
    public void sendPong() throws IOException, URISyntaxException, MessagingException, ParseException, SmartAPIException {
//		investmentService.recalculate();
        template.convertAndSend("/topic/greetings", investmentService.getActiveInvestments(username));

    }

    @SendTo("/topic/greetings")
    @Scheduled(fixedDelay = 500L)
    public void liveUpdate() throws ParseException, SmartAPIException, IOException {
        String appLoggedInUsername = loggedInUsername;
        List<Investment> investments = investmentsByUsername.get(appLoggedInUsername);
//        List<Investment> investments =investmentService.getActiveInvestments(loggedInUsername);
        if (investments == null) {
            investments = investmentService.getActiveInvestments(appLoggedInUsername);
            investmentsByUsername.put(appLoggedInUsername, investments);
        }
        for (Investment investment : investments) {
            Optional<LiveTradingPriceDTO> ltpByToken = ltpComponent.getLTPBySymbolOrToken(investment.getToken() + "");
            if (!ltpByToken.isPresent()) {
                return;
            }
            LiveTradingPriceDTO liveTradingPriceDTO = ltpByToken.get();
            Double newLtp = liveTradingPriceDTO.getLtp();
            Double preClose = liveTradingPriceDTO.getClosePrice();

            investment.setLtp(newLtp);
            investment.setDayProfitLossPercentage(calculationService.calculatePercentage(newLtp, preClose));
            investment.setDayProfitLoss(calculationService.calculateProfitLoss(newLtp, preClose, investment.getQuantity()));

            investment.setCumulativeProfitOrLossPercentage(calculationService.calculatePercentage(newLtp, investment.getAvgPrice()));
            investment.setCumulativeProfitOrLoss(calculationService.calculateProfitLoss(newLtp, investment.getAvgPrice(), investment.getQuantity()));
        }
//        investments.sort(Comparator.comparing(Investment::getOverallProfitLoss).reversed());
//        template.convertAndSend("/topic/greetings", investments);
    }

    @SendTo("/topic/greetings")
    public void tickerUsage(String clientId, String feedToken, List<Investment> investments) throws SmartAPIException, WebSocketException {
        Map<String, List<Investment>> investmentsMap = new HashMap<>();
        Set<TokenID> tokenSet = new HashSet<>();
        for (Investment investment : investments) {
            tokenSet.add(new TokenID(ExchangeType.NSE_CM, investment.getToken() + ""));
            investmentsMap.compute(String.valueOf(investment.getToken()), (k, v) -> {
                List<Investment> list = investmentsMap.get(k);
                if (list == null) {
                    list = new ArrayList<>();
                }
                list.add(investment);

                return list;
            });

        }

//		SmartAPITicker tickerProvider = new SmartAPITicker(clientId, feedToken, strWatchListScript,"mw" );
//		tickerProvider.setOnTickerArrivalListener(new OnTicks() {
//			@Override
//			public void onTicks(JSONArray ticks) {
//				try {
//					@SuppressWarnings("unchecked")
//					List<Map<String, Object>> asList = Arrays.asList(new ObjectMapper().readValue(ticks.toString(), Map[].class));
//					for (Map<String, Object> map2 : asList) {
//						if (map2.containsKey("tk")) {
//							List<Investment> list = investmentsMap.get(String.valueOf(map2.get("tk")));
//							for (Investment investment : list) {
//								if (!(map2.containsKey("ltp") && map2.containsKey("c"))) {
//									continue;
//								}
//
//								Double oldLtp = investment.getLtp();
//								Double newLtp = Double.valueOf(map2.get("ltp").toString());
//								Double preClose = Double.valueOf(map2.get("c").toString());
//								investment.setLtp(newLtp);
//								if (newLtp < oldLtp) {
//									investment.setColor("Red");
//								}
//								investment.setDayChangePercentage(marketService.calculatePercentage(newLtp, preClose));
//								investment.setDayProfitLoss(marketService.calculateProfitLoss(newLtp, preClose, investment.getQuantity()));
//
//								investment.setOverallChangePercentage(marketService.calculatePercentage(newLtp, investment.getAvgPrice()));
//								investment.setOverallProfitLoss(
//										marketService.calculateProfitLoss(newLtp, investment.getAvgPrice(), investment.getQuantity()));
//							}
//						}
//
//					}
//					template.convertAndSend("/topic/greetings", investments);
//				} catch (Exception e) {
//					e.printStackTrace();
//
//				}
//
//			}
//		});
//
//		/**
//		 * connects to Smart API ticker server for getting live quotes
//		 */
//		tickerProvider.connect();
//
//		/**
//		 * You can check, if websocket connection is open or not using the following
//		 * method.
//		 */
//		boolean isConnected = tickerProvider.isConnectionOpen();
//		System.out.println(isConnected);

        // After using SmartAPI ticker, close websocket connection.
        // tickerProvider.disconnect();

    }


}
