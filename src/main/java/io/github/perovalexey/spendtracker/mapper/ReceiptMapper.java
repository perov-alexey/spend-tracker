package io.github.perovalexey.spendtracker.mapper;

import io.github.perovalexey.spendtracker.dto.ReceiptDataDTO;
import io.github.perovalexey.spendtracker.entity.Category;
import io.github.perovalexey.spendtracker.entity.Receipt;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Component
@Slf4j
public class ReceiptMapper {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public Receipt toEntity(ReceiptDataDTO dto) {

        // Populate the Receipt entity with raw data from parser service
        Receipt receipt = Receipt.builder()
                .shopNameRaw(dto.getShopName())
                .dateRaw(dto.getDate())
                .timeRaw(dto.getTime())
                .totalRaw(dto.getTotal())
                .categoryRaw(dto.getCategory())
                .build();

        // Populate the Receipt entity with parsed values
        receipt.setShopName(dto.getShopName());

        if (dto.getDate() != null) {
            try {
                receipt.setDate(LocalDate.parse(dto.getDate(), DATE_FORMATTER));
            } catch (DateTimeParseException e) {
                log.warn("Can't parse \"date\" field: \"{}\"", dto.getDate());
            }
        } else {
            log.warn("\"date\" field set to null in DTO, skipping it");
        }

        if (dto.getTime() != null) {
            try {
                receipt.setTime(LocalTime.parse(dto.getTime(), TIME_FORMATTER));
            } catch (DateTimeParseException e) {
                log.warn("Can't parse \"time\" field: \"{}\"", dto.getTime());
            }
        } else {
            log.warn("\"time\" field set to null in DTO, skipping it");
        }

        if (dto.getTotal() != null) {
            try {
                receipt.setTotal(Double.valueOf(dto.getTotal()));
            } catch (NumberFormatException e) {
                log.warn("Can't parse \"total\" field: \"{}\"", dto.getTotal());
            }
        } else {
            log.warn("\"total\" field set to null in DTO, skipping it");
        }

        if (dto.getCategory() != null) {
            try {
                receipt.setCategory(Category.valueOf(dto.getCategory()));
            } catch (IllegalArgumentException e) {
                log.warn("Can't parse \"category\" field: \"{}\"", dto.getCategory());
            }
        } else {
            log.warn("\"category\" field set to null in DTO, skipping it");
        }

        return receipt;
    }

}
