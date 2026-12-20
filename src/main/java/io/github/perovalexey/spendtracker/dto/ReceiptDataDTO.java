package io.github.perovalexey.spendtracker.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ReceiptDataDTO {
    @JsonProperty("shop_name")
    private String shopName;

    @JsonProperty("date")
    private String date; // YYYY-MM-DD

    @JsonProperty("time")
    private String time; // HH:MM

    @JsonProperty("category")
    private String category;

    @JsonProperty("total")
    private String total;
}

