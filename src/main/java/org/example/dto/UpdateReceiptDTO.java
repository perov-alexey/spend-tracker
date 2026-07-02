package org.example.dto;

import lombok.Data;

import java.util.List;

@Data
public class UpdateReceiptDTO {
    private Long id;
    private String shopName;
    private String date; // YYYY-MM-DD
    private String time; // HH:mm
    private List<UpdateItemDTO> items;
    private Double total;
}

