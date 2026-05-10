package com.angelbroking.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FundDTO {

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

		public Double utilisedexposure;
		public Double availableintradaypayin;
		public Double utiliseddebits;
		public Double utilisedholdingsales;
		public Double utilisedturnover;
		public Double utilisedpayout;
		public Double m2munrealized;
		public Double m2mrealized;
		public Double availablecash;
		public Double availablelimitmargin;
		public Double utilisedoptionpremium;
		public Double net;
		public Double collateral;
		public Double utilisedspan;

		public Double getUtilisedexposure() {
			return utilisedexposure;
		}

		public void setUtilisedexposure(Double utilisedexposure) {
			this.utilisedexposure = utilisedexposure;
		}

		public Double getAvailableintradaypayin() {
			return availableintradaypayin;
		}

		public void setAvailableintradaypayin(Double availableintradaypayin) {
			this.availableintradaypayin = availableintradaypayin;
		}

		public Double getUtiliseddebits() {
			return utiliseddebits;
		}

		public void setUtiliseddebits(Double utiliseddebits) {
			this.utiliseddebits = utiliseddebits;
		}

		public Double getUtilisedholdingsales() {
			return utilisedholdingsales;
		}

		public void setUtilisedholdingsales(Double utilisedholdingsales) {
			this.utilisedholdingsales = utilisedholdingsales;
		}

		public Double getUtilisedturnover() {
			return utilisedturnover;
		}

		public void setUtilisedturnover(Double utilisedturnover) {
			this.utilisedturnover = utilisedturnover;
		}

		public Double getUtilisedpayout() {
			return utilisedpayout;
		}

		public void setUtilisedpayout(Double utilisedpayout) {
			this.utilisedpayout = utilisedpayout;
		}

		public Double getM2munrealized() {
			return m2munrealized;
		}

		public void setM2munrealized(Double m2munrealized) {
			this.m2munrealized = m2munrealized;
		}

		public Double getM2mrealized() {
			return m2mrealized;
		}

		public void setM2mrealized(Double m2mrealized) {
			this.m2mrealized = m2mrealized;
		}

		public Double getAvailablecash() {
			return availablecash;
		}

		public void setAvailablecash(Double availablecash) {
			this.availablecash = availablecash;
		}

		public Double getAvailablelimitmargin() {
			return availablelimitmargin;
		}

		public void setAvailablelimitmargin(Double availablelimitmargin) {
			this.availablelimitmargin = availablelimitmargin;
		}

		public Double getUtilisedoptionpremium() {
			return utilisedoptionpremium;
		}

		public void setUtilisedoptionpremium(Double utilisedoptionpremium) {
			this.utilisedoptionpremium = utilisedoptionpremium;
		}

		public Double getNet() {
			return net;
		}

		public void setNet(Double net) {
			this.net = net;
		}

		public Double getCollateral() {
			return collateral;
		}

		public void setCollateral(Double collateral) {
			this.collateral = collateral;
		}

		public Double getUtilisedspan() {
			return utilisedspan;
		}

		public void setUtilisedspan(Double utilisedspan) {
			this.utilisedspan = utilisedspan;
		}
	}
}
