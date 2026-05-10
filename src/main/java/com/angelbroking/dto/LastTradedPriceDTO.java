package com.angelbroking.dto;

public class LastTradedPriceDTO {

	public boolean status;
	public String message;
	public String errorcode;
	public Data data;

	public boolean isStatus() {
		return status;
	}

	public void setStatus(boolean status) {
		this.status = status;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public String getErrorcode() {
		return errorcode;
	}

	public void setErrorcode(String errorcode) {
		this.errorcode = errorcode;
	}

	public Data getData() {
		return data;
	}

	public void setData(Data data) {
		this.data = data;
	}

	public static class Data {
		public String exchange;
		public String tradingsymbol;
		public String symboltoken;
		public Double open;
		public Double high;
		public Double low;
		public Double close;
		public Double ltp;

		public String getExchange() {
			return exchange;
		}

		public void setExchange(String exchange) {
			this.exchange = exchange;
		}

		public String getTradingsymbol() {
			return tradingsymbol;
		}

		public void setTradingsymbol(String tradingsymbol) {
			this.tradingsymbol = tradingsymbol;
		}

		public String getSymboltoken() {
			return symboltoken;
		}

		public void setSymboltoken(String symboltoken) {
			this.symboltoken = symboltoken;
		}

		public Double getOpen() {
			return open;
		}

		public void setOpen(Double open) {
			this.open = open;
		}

		public Double getHigh() {
			return high;
		}

		public void setHigh(Double high) {
			this.high = high;
		}

		public Double getLow() {
			return low;
		}

		public void setLow(Double low) {
			this.low = low;
		}

		public Double getClose() {
			return close;
		}

		public void setClose(Double close) {
			this.close = close;
		}

		public Double getLtp() {
			return ltp;
		}

		public void setLtp(Double ltp) {
			this.ltp = ltp;
		}

	}

}
