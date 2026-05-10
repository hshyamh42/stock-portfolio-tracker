package com.angelbroking.dto;

public class Order {

	private String symbol;
	private Long quantity;
	private Double price;
	private String transactionType;
	private String orderType;
	private String productType;
	private String complexitytType;

	public Double getPrice() {
		return price;
	}

	public void setPrice(Double price) {
		this.price = price;
	}

	public String getTransactionType() {
		return transactionType;
	}

	public void setTransactionType(String transactionType) {
		this.transactionType = transactionType;
	}

	public String getOrderType() {
		return orderType;
	}

	public void setOrderType(String orderType) {
		this.orderType = orderType;
	}

	public String getProductType() {
		return productType;
	}

	public void setProductType(String productType) {
		this.productType = productType;
	}

	public String getSymbol() {
		return symbol;
	}

	public void setSymbol(String symbol) {
		this.symbol = symbol;
	}

	public Long getQuantity() {
		return quantity;
	}

	public void setQuantity(Long quantity) {
		this.quantity = quantity;
	}

	public String getComplexitytType() {
		return complexitytType;
	}

	public void setComplexitytType(String complexitytType) {
		this.complexitytType = complexitytType;
	}

}
