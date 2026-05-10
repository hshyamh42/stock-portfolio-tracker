package com.angelbroking.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class LiveTradingPriceDTO {
    private Double ltp;
    private Double closePrice;
    private String symbolName;
    private String token;
    private Double open;
    private Double high;
    private Double low;
    private String exchange;
}
