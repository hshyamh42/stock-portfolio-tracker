package com.angelbroking.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.angelbroking.entity.Instrument;
import com.angelbroking.entity.Investment;
import com.angelbroking.smartapi.models.Order;
import com.angelbroking.smartapi.models.OrderParams;
import com.angelbroking.smartapi.utils.Constants;

@Service
public class OrderService {


//	@Autowired
	FundService fundService;

	@Autowired
	InstrumentService instrumentService;

	MarketService marketService;

	@Autowired
	AngelBrokingService angelBrokingService;

	@Autowired
	InvestmentService investmentService;

	@Value("${app.smartapi.username}")
	private String username;

	public void placeAutomaticOrders() {
		List<Object[]> findTopGainerLastweek = marketService.findTopGainerLastweek();
		for (Object[] objects : findTopGainerLastweek) {
			placeOrder(objects[0].toString(), Constants.PRODUCT_INTRADAY, 1);
		}

	}

	private void placeOrder(String symbol, String productType, Integer quantity) {
		Optional<Instrument> findInstrumentBySymbol = instrumentService.findInstrumentBySymbol(symbol);
		if (findInstrumentBySymbol.isPresent()) {
			Instrument instrument = findInstrumentBySymbol.get();
			OrderParams orderParams = new OrderParams();
			orderParams.exchange = Constants.EXCHANGE_NSE;
			orderParams.tradingsymbol = symbol;
			orderParams.quantity = quantity;
			orderParams.transactiontype = Constants.TRANSACTION_TYPE_BUY;
			orderParams.ordertype = Constants.ORDER_TYPE_MARKET;
			orderParams.variety = "NORMAL";
			orderParams.symboltoken = instrument.getToken();
			orderParams.producttype = productType;
//			orderParams.duration = Constants.VALIDITY_DAY;
//			Order order = angelBrokingService.getSmartConnect().placeOrder(orderParams, Constants.VARIETY_REGULAR);
			Order order = new Order();
			Investment investment = new Investment();
//			investment.setToken(order.getSymbolToken());
			investment.setSymbol(order.getSymbol());
			investment.setQuantity(Long.valueOf(order.getQuantity()));
			investment.setAvgPrice(Double.valueOf(order.getAveragePrice()));
//			investment.setLtp(marketService.findLastTradedPrice(order.getSymbol()).get().getData().getLtp());
//			investment.setChangePercentage(marketService.calculatePercentage(investment.getLtp(), investment.getAvgPrice()));
			investment.setCreatedDate(new Date());
//			investment.setSeg(order.getExchange());
			investment.setUsername(username);
//			investment.setOrderId(order.getOrderId());
//			investment.setProductType(orderParams.ordertype);
//			investment.setStatus(Boolean.TRUE);
			investmentService.save(investment);
		}
	}

	public void placeOrder(String symbol, Integer quantity) {
		placeOrder(symbol, Constants.PRODUCT_DELIVERY, quantity);
	}

}
