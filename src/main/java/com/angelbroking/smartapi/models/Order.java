package com.angelbroking.smartapi.models;

import com.google.gson.annotations.SerializedName;

/**
 * A wrapper for order.
 */
public class Order {

	@SerializedName("disclosedquantity")
	public String disclosedQuantity;

	@SerializedName("duration")
	public String duration;

	@SerializedName("tradingsymbol")
	public String tradingSymbol;

	@SerializedName("variety")
	public String variety;

	@SerializedName("ordertype")
	public String orderType;

	@SerializedName("triggerprice")
	public String triggerPrice;

	@SerializedName("text")
	public String text;

	@SerializedName("price")
	public String price;

	@SerializedName("status")
	public String status;

	@SerializedName("producttype")
	public String productType;

	@SerializedName("exchange")
	public String exchange;

	@SerializedName("orderid")
	public String orderId;

	@SerializedName("symbol")
	public String symbol;

	@SerializedName("updatetime")
	public String updateTime;

	@SerializedName("exchtime")
	public String exchangeTimestamp;

	@SerializedName("exchorderupdatetime")
	public String exchangeUpdateTimestamp;

	@SerializedName("averageprice")
	public String averagePrice;

	@SerializedName("transactiontype")
	public String transactionType;

	@SerializedName("quantity")
	public String quantity;

	@SerializedName("squareoff")
	public String squareOff;

	@SerializedName("stoploss")
	public String stopLoss;

	@SerializedName("trailingstoploss")
	public String trailingStopLoss;

	@SerializedName("symboltoken")
	public String symbolToken;

	@SerializedName("instrumenttype")
	public String instrumentType;

	@SerializedName("strikeprice")
	public String strikePrice;

	@SerializedName("optiontype")
	public String optionType;

	@SerializedName("expirydate")
	public String expiryDate;

	@SerializedName("lotsize")
	public String lotSize;

	@SerializedName("cancelsize")
	public String cancelSize;

	@SerializedName("filledshares")
	public String filledShares;

	@SerializedName("orderstatus")
	public String orderStatus;

	@SerializedName("unfilledshares")
	public String unfilledShares;

	@SerializedName("fillid")
	public String fillId;

	@SerializedName("filltime")
	public String fillTime;

	public String getDisclosedQuantity() {
		return disclosedQuantity;
	}

	public void setDisclosedQuantity(String disclosedQuantity) {
		this.disclosedQuantity = disclosedQuantity;
	}

	public String getDuration() {
		return duration;
	}

	public void setDuration(String duration) {
		this.duration = duration;
	}

	public String getTradingSymbol() {
		return tradingSymbol;
	}

	public void setTradingSymbol(String tradingSymbol) {
		this.tradingSymbol = tradingSymbol;
	}

	public String getVariety() {
		return variety;
	}

	public void setVariety(String variety) {
		this.variety = variety;
	}

	public String getOrderType() {
		return orderType;
	}

	public void setOrderType(String orderType) {
		this.orderType = orderType;
	}

	public String getTriggerPrice() {
		return triggerPrice;
	}

	public void setTriggerPrice(String triggerPrice) {
		this.triggerPrice = triggerPrice;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public String getPrice() {
		return price;
	}

	public void setPrice(String price) {
		this.price = price;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getProductType() {
		return productType;
	}

	public void setProductType(String productType) {
		this.productType = productType;
	}

	public String getExchange() {
		return exchange;
	}

	public void setExchange(String exchange) {
		this.exchange = exchange;
	}

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public String getSymbol() {
		return symbol;
	}

	public void setSymbol(String symbol) {
		this.symbol = symbol;
	}

	public String getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(String updateTime) {
		this.updateTime = updateTime;
	}

	public String getExchangeTimestamp() {
		return exchangeTimestamp;
	}

	public void setExchangeTimestamp(String exchangeTimestamp) {
		this.exchangeTimestamp = exchangeTimestamp;
	}

	public String getExchangeUpdateTimestamp() {
		return exchangeUpdateTimestamp;
	}

	public void setExchangeUpdateTimestamp(String exchangeUpdateTimestamp) {
		this.exchangeUpdateTimestamp = exchangeUpdateTimestamp;
	}

	public String getAveragePrice() {
		return averagePrice;
	}

	public void setAveragePrice(String averagePrice) {
		this.averagePrice = averagePrice;
	}

	public String getTransactionType() {
		return transactionType;
	}

	public void setTransactionType(String transactionType) {
		this.transactionType = transactionType;
	}

	public String getQuantity() {
		return quantity;
	}

	public void setQuantity(String quantity) {
		this.quantity = quantity;
	}

	public String getSquareOff() {
		return squareOff;
	}

	public void setSquareOff(String squareOff) {
		this.squareOff = squareOff;
	}

	public String getStopLoss() {
		return stopLoss;
	}

	public void setStopLoss(String stopLoss) {
		this.stopLoss = stopLoss;
	}

	public String getTrailingStopLoss() {
		return trailingStopLoss;
	}

	public void setTrailingStopLoss(String trailingStopLoss) {
		this.trailingStopLoss = trailingStopLoss;
	}

	public String getSymbolToken() {
		return symbolToken;
	}

	public void setSymbolToken(String symbolToken) {
		this.symbolToken = symbolToken;
	}

	public String getInstrumentType() {
		return instrumentType;
	}

	public void setInstrumentType(String instrumentType) {
		this.instrumentType = instrumentType;
	}

	public String getStrikePrice() {
		return strikePrice;
	}

	public void setStrikePrice(String strikePrice) {
		this.strikePrice = strikePrice;
	}

	public String getOptionType() {
		return optionType;
	}

	public void setOptionType(String optionType) {
		this.optionType = optionType;
	}

	public String getExpiryDate() {
		return expiryDate;
	}

	public void setExpiryDate(String expiryDate) {
		this.expiryDate = expiryDate;
	}

	public String getLotSize() {
		return lotSize;
	}

	public void setLotSize(String lotSize) {
		this.lotSize = lotSize;
	}

	public String getCancelSize() {
		return cancelSize;
	}

	public void setCancelSize(String cancelSize) {
		this.cancelSize = cancelSize;
	}

	public String getFilledShares() {
		return filledShares;
	}

	public void setFilledShares(String filledShares) {
		this.filledShares = filledShares;
	}

	public String getOrderStatus() {
		return orderStatus;
	}

	public void setOrderStatus(String orderStatus) {
		this.orderStatus = orderStatus;
	}

	public String getUnfilledShares() {
		return unfilledShares;
	}

	public void setUnfilledShares(String unfilledShares) {
		this.unfilledShares = unfilledShares;
	}

	public String getFillId() {
		return fillId;
	}

	public void setFillId(String fillId) {
		this.fillId = fillId;
	}

	public String getFillTime() {
		return fillTime;
	}

	public void setFillTime(String fillTime) {
		this.fillTime = fillTime;
	}

	@Override
	public String toString() {
		return "Order [disclosedQuantity=" + disclosedQuantity + ", duration=" + duration + ", tradingSymbol="
				+ tradingSymbol + ", variety=" + variety + ", orderType=" + orderType + ", triggerPrice=" + triggerPrice
				+ ", text=" + text + ", price=" + price + ", status=" + status + ", productType=" + productType
				+ ", exchange=" + exchange + ", orderId=" + orderId + ", symbol=" + symbol + ", updateTime="
				+ updateTime + ", exchangeTimestamp=" + exchangeTimestamp + ", exchangeUpdateTimestamp="
				+ exchangeUpdateTimestamp + ", averagePrice=" + averagePrice + ", transactionType=" + transactionType
				+ ", quantity=" + quantity + ", squareOff=" + squareOff + ", stopLoss=" + stopLoss
				+ ", trailingStopLoss=" + trailingStopLoss + ", symbolToken=" + symbolToken + ", instrumentType="
				+ instrumentType + ", strikePrice=" + strikePrice + ", optionType=" + optionType + ", expiryDate="
				+ expiryDate + ", lotSize=" + lotSize + ", cancelSize=" + cancelSize + ", filledShares=" + filledShares
				+ ", orderStatus=" + orderStatus + ", unfilledShares=" + unfilledShares + ", fillId=" + fillId
				+ ", fillTime=" + fillTime + "]";
	}

}
