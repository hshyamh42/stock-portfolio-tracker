package com.angelbroking.entity;

import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "WATCH_SYMBOL")
@Data
public class WatchSymbol {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(name = "ID")
	private Long id;

	@Column(name = "TOKEN")
	private String token;

	@Column(name = "SYMBOL_NAME")
	private String symbolName;

	@Column(name = "APP_USER_NAME")
	private String appUserName;

	@Column(name = "PRICE_AT_CREATION_DATE")
	private Double priceAtCreationDate;

	@Column(name = "CREATION_DATE")
	private String creationDate;

	@Transient
	private Double currentPrice;

	@Transient
	private Double overallProfitLoss;

	@Transient
	private Double overallChangePercentage;

}
