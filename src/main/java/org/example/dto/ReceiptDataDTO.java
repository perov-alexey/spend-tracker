package org.example.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class ReceiptDataDTO {
    @JsonProperty("shop_name")
    private String shopName;

    @JsonProperty("date")
    private String date; // YYYY-MM-DD

    @JsonProperty("time")
    private String time; // HH:MM

    @JsonProperty("items")
    private List<ItemDTO> items;

    @JsonProperty("total")
    private Double total;
}

