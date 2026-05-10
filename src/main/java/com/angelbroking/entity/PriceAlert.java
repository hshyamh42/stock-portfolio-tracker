package com.angelbroking.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "PRICE_ALERT")
public class PriceAlert {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(name = "ID")
	private Long id;

	@Column(name = "TOKEN")
	private Long token;

	@Column(name = "SYMBOL")
	private String symbol;

	@Column(name = "name")
	private String name;

	@Column(name = "EXCH_SEG")
	private String seg;

	@Column(name = "LTP")
	private Double ltp;

	@Column(name = "TRIGGER_PRICE")
	private Double triggerPrice;

	@Column(name = "TRIGGER_PERCENTAGE")
	private Double triggerPercentage;

	@Column(name = "CREATED_DATE")
	private Date createdDate;
	
	@Column(name = "TRIGGER_CONDITION")
	private String triggerCondition;
	
	@Column(name = "username")
	private String username;

	@Column(name = "SENT_NOTIFICATION")
	private String sentNotification;
	
	@Column(name = "email")
	private String email;
	

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getToken() {
		return token;
	}

	public void setToken(Long token) {
		this.token = token;
	}

	public String getSymbol() {
		return symbol;
	}

	public void setSymbol(String symbol) {
		this.symbol = symbol;
	}

	public String getSeg() {
		return seg;
	}

	public void setSeg(String seg) {
		this.seg = seg;
	}

	public Double getLtp() {
		return ltp;
	}

	public void setLtp(Double ltp) {
		this.ltp = ltp;
	}

	public Date getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(Date createdDate) {
		this.createdDate = createdDate;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Double getTriggerPrice() {
		return triggerPrice;
	}

	public void setTriggerPrice(Double triggerPrice) {
		this.triggerPrice = triggerPrice;
	}

	public Double getTriggerPercentage() {
		return triggerPercentage;
	}

	public void setTriggerPercentage(Double triggerPercentage) {
		this.triggerPercentage = triggerPercentage;
	}

	public String getTriggerCondition() {
		return triggerCondition;
	}

	public void setTriggerCondition(String triggerCondition) {
		this.triggerCondition = triggerCondition;
	}

	public String hasNotified() {
		return sentNotification;
	}

	public void setSentNotification(String sentNotification) {
		this.sentNotification = sentNotification;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

}
