package io.github.perovalexey.spendtracker.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import io.github.perovalexey.spendtracker.dto.ReceiptDataDTO;
import io.github.perovalexey.spendtracker.entity.Category;
import io.github.perovalexey.spendtracker.entity.Receipt;
import io.github.perovalexey.spendtracker.entity.ValidationStatus;
import io.github.perovalexey.spendtracker.repository.ReceiptRepository;
import org.hibernate.boot.model.naming.IllegalIdentifierException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.UUID;

import io.github.perovalexey.spendtracker.dto.UpdateReceiptDTO;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReceiptService {

    private final ReceiptRepository receiptRepository;
    private final WebClient webClient;

    @Value("${receipt.parser.url}")
    private String parserServiceUrl;
    @Value("${receipt.storage.path}")
    private String storagePath;

    @Transactional
    public Receipt uploadAndProcessReceipt(MultipartFile file) {
        try {
            log.info("Processing receipt from uploaded file: {}", file.getOriginalFilename());

            // Build multipart form data
            MultipartBodyBuilder builder = new MultipartBodyBuilder();
            builder.part("file", file.getResource());

            // Call the external receipt parsing service with the file
            ReceiptDataDTO receiptData = webClient
                    .post()
                    .uri(parserServiceUrl)
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(BodyInserters.fromMultipartData(builder.build()))
                    .retrieve()
                    .bodyToMono(ReceiptDataDTO.class)
                    .block();

            if (receiptData == null) {
                throw new RuntimeException("Failed to parse receipt: Service returned null");
            }

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String filename = timestamp + "_" + UUID.randomUUID() + ".jpg";

            Path path = Paths.get(storagePath, filename);
            Files.createDirectories(path.getParent());
            file.transferTo(path);

            // Convert DTO to entity and save
            Receipt receipt = convertDTOToEntity(receiptData);
            receipt.setFilename(filename);

            boolean isValidReceipt = validateReceipt(receipt);
            if (isValidReceipt) {
                receipt.setValidationStatus(ValidationStatus.VALID);
            } else {
                receipt.setValidationStatus(ValidationStatus.INVALID);
            }

            Receipt savedReceipt = receiptRepository.save(receipt);

            log.info("Receipt successfully saved with ID: {}", savedReceipt.getId());
            return savedReceipt;

        } catch (Exception e) {
            log.error("Error processing receipt: {}", e.getMessage(), e);
            throw new RuntimeException("Error processing receipt: " + e.getMessage(), e);
        }
    }

    private Receipt convertDTOToEntity(ReceiptDataDTO dto) {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        ValidationStatus validationStatus = ValidationStatus.VALID;

        // Populate the Receipt entity with raw data from parser service
        Receipt receipt = Receipt.builder()
                .shopNameRaw(dto.getShopName())
                .dateRaw(dto.getDate())
                .timeRaw(dto.getTime())
                .totalRaw(dto.getTotal())
                .categoryRaw(dto.getCategory())
                .build();

        // Populate the Receipt entity with parsed values. If all values are good, set validation status to VALID,
        // else skip failed field and set status to INVALID
        receipt.setShopName(dto.getShopName());

        try {
            if (dto.getDate() != null) {
                receipt.setDate(LocalDate.parse(dto.getDate(), dateFormatter));
            } else {
                throw new IllegalArgumentException("Receipt date is set to null");
            }
        } catch (IllegalArgumentException | DateTimeParseException e) {
            log.warn("Can't parse \"date\" field: \"{}\", setting validation status to INVALID", dto.getDate());
            validationStatus = ValidationStatus.INVALID;
        }

        try {
            if (dto.getTime() != null) {
                receipt.setTime(LocalTime.parse(dto.getTime(), timeFormatter));
            } else {
                throw new IllegalArgumentException("Receipt time is set to null");
            }
        } catch (IllegalArgumentException | DateTimeParseException e) {
            log.warn("Can't parse \"time\" field: \"{}\", setting validation status to INVALID", dto.getTime());
            validationStatus = ValidationStatus.INVALID;
        }

        try {
            if (dto.getTotal() != null) {
                receipt.setTotal(Double.valueOf(dto.getTotal()));
            } else {
                throw new NumberFormatException("Receipt total is set to null");
            }
        } catch (NumberFormatException e) {
            log.warn("Can't parse \"total\" field: \"{}\", setting validation status to INVALID", dto.getTotal());
            validationStatus = ValidationStatus.INVALID;
        }

        try {
            receipt.setCategory(Category.valueOf(dto.getCategory()));
        } catch (IllegalIdentifierException e) {
            log.warn("Can't parse \"category\" field: \"{}\", setting validation status to INVALID", dto.getCategory());
            validationStatus = ValidationStatus.INVALID;
        }

        receipt.setValidationStatus(validationStatus);

        return receipt;
    }

    private boolean validateReceipt(Receipt receipt) {
        if (receipt.getShopName() == null || receipt.getShopName().isEmpty()) {
            return false;
        }
        if (receipt.getDate() == null || receipt.getDate().isBefore(LocalDate.now().minusDays(60)) || receipt.getDate().isAfter(LocalDate.now().plusDays(1))) {
            return false;
        }
        if (receipt.getTime() == null) {
            return false;
        }
        if (receipt.getCategory() == null) {
            return false;
        }
        if (receipt.getTotal() < 0) {
            return false;
        }

        return true;
    }

    public Page<Receipt> getAllReceipts(Pageable pageable) {
        return receiptRepository.findAll(pageable);
    }

    public Receipt getReceiptById(Long id) {
        return receiptRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Receipt not found with ID: " + id));
    }

    public Resource getReceiptsImage(Long id) {
        Receipt receipt = receiptRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Receipt not found with ID: " + id));

        Path path = Paths.get(storagePath, receipt.getFilename());
        return new FileSystemResource(path);
    }

    @Transactional
    public Receipt updateReceipt(Long id, UpdateReceiptDTO dto) {
        Receipt receipt = receiptRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Receipt not found with ID: " + id));

        if (dto.getShopName() != null) receipt.setShopName(dto.getShopName());
        if (dto.getDate() != null) receipt.setDate(dto.getDate());
        if (dto.getTime() != null) receipt.setTime(dto.getTime());
        if (dto.getTotal() != null) receipt.setTotal(dto.getTotal());
        if (dto.getCategory() != null) receipt.setCategory(dto.getCategory());

        boolean isValidReceipt = validateReceipt(receipt);
        if (isValidReceipt) {
            receipt.setValidationStatus(ValidationStatus.VALID);
        } else {
            receipt.setValidationStatus(ValidationStatus.INVALID);
        }

        Receipt saved = receiptRepository.save(receipt);
        log.info("Receipt updated with ID: {}", saved.getId());
        return saved;
    }

    @Transactional
    public void deleteReceipt(Long id) {
        log.info("Deleting receipt with ID: {}", id);

        Receipt receipt = receiptRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Receipt not found with ID: " + id));

        if (receipt.getFilename() != null) {
            Path path = Paths.get(storagePath, receipt.getFilename());
            try {
                Files.deleteIfExists(path);
            } catch (IOException e) {
                log.error("Error deleting file: {}", path, e);
            }
        }

        receiptRepository.deleteById(id);
        log.info("Receipt successfully deleted with ID: {}", id);
    }
}

