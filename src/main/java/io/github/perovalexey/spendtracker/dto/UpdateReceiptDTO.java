package io.github.perovalexey.spendtracker.dto;

import lombok.Data;
import io.github.perovalexey.spendtracker.entity.Category;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class UpdateReceiptDTO {
    private Long id;
    private String shopName;
    private LocalDate date; // YYYY-MM-DD
    private LocalTime time; // HH:mm
    private Category category;
    private Double total;
}

