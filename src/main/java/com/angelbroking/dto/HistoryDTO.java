package com.angelbroking.dto;

import lombok.Data;

@Data
public class HistoryDTO {
    private Double closePrice;
    private String token;
    private Double open;
    private Double high;
    private Double low;
    private String quantity;
}
