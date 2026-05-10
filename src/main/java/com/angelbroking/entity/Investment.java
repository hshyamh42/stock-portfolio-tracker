package com.angelbroking.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;


@Getter
@Setter
@Entity
@Table(name = "Investment")
public class Investment {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID")
    private Long id;

    @Column(name = "TOKEN")
    private Long token;

    @Column(name = "SYMBOL")
    private String symbol;

    @Column(name = "QUANTITY")
    private Long quantity;

    @Column(name = "AVG_PRICE")
    private Double avgPrice;

    @Column(name = "CREATED_DATE")
    private Date createdDate;

    @Column(name = "USERNAME")
    private String username;

    @Transient
    private Double dayProfitLossPercentage;

    @Transient
    private Double cumulativeProfitOrLoss;

    @Transient
    private Double cumulativeProfitOrLossPercentage;

    @Transient
    private Double ltp;

    @Transient
    private Double dayProfitLoss;

}
