package io.github.perovalexey.spendtracker.service;

import io.github.perovalexey.spendtracker.client.ReceiptParserClient;
import io.github.perovalexey.spendtracker.mapper.ReceiptMapper;
import io.github.perovalexey.spendtracker.validator.ReceiptValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import io.github.perovalexey.spendtracker.dto.ReceiptDataDTO;
import io.github.perovalexey.spendtracker.entity.Receipt;
import io.github.perovalexey.spendtracker.entity.ValidationStatus;
import io.github.perovalexey.spendtracker.repository.ReceiptRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import io.github.perovalexey.spendtracker.dto.UpdateReceiptDTO;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReceiptService {

    private final ReceiptRepository receiptRepository;
    private final ReceiptParserClient receiptParserClient;
    private final ReceiptValidator receiptValidator;
    private final ReceiptMapper receiptMapper;

    @Value("${receipt.storage.path}")
    private String storagePath;

    @Transactional
    public Receipt uploadAndProcessReceipt(MultipartFile file) {
        try {
            log.info("Processing receipt from uploaded file: {}", file.getOriginalFilename());

            ReceiptDataDTO parsedReceiptData = receiptParserClient.parse(file);

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String filename = timestamp + "_" + UUID.randomUUID() + ".jpg";

            Path path = Paths.get(storagePath, filename);
            Files.createDirectories(path.getParent());
            file.transferTo(path);

            // Convert DTO to entity and save
            Receipt receipt = receiptMapper.toEntity(parsedReceiptData);
            receipt.setFilename(filename);

            boolean isValidReceipt = receiptValidator.isValid(receipt);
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

        boolean isValidReceipt = receiptValidator.isValid(receipt);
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

