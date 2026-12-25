package io.github.perovalexey.spendtracker.service;

import io.github.perovalexey.spendtracker.client.ReceiptParserClient;
import io.github.perovalexey.spendtracker.dto.ReceiptDataDTO;
import io.github.perovalexey.spendtracker.dto.UpdateReceiptDTO;
import io.github.perovalexey.spendtracker.entity.Category;
import io.github.perovalexey.spendtracker.entity.Receipt;
import io.github.perovalexey.spendtracker.entity.ValidationStatus;
import io.github.perovalexey.spendtracker.mapper.ReceiptMapper;
import io.github.perovalexey.spendtracker.repository.ReceiptRepository;
import io.github.perovalexey.spendtracker.validator.ReceiptValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.*;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReceiptServiceTest {

    @Mock
    ReceiptRepository receiptRepository;
    @Mock
    ReceiptParserClient receiptParserClient;
    @Spy
    ReceiptValidator receiptValidator;
    @Spy
    ReceiptMapper receiptMapper;

    @InjectMocks
    ReceiptService receiptService;

    @TempDir
    Path tempReceiptPhotoDir;

    @Captor
    ArgumentCaptor<Receipt> receiptCaptor;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(receiptService, "storagePath", tempReceiptPhotoDir.toString());
    }

    @Test
    void uploadAndProcessReceipt_validInput_savedCorrectly() throws IOException {
        byte[] receiptPhoto = {1, 2, 3};

        ReceiptDataDTO parsedReceiptDTO = createValidParsedDTO();

        MultipartFile inputData = new MockMultipartFile("receipt", receiptPhoto);

        when(receiptParserClient.parse(inputData)).thenReturn(parsedReceiptDTO);
        when(receiptRepository.save(any(Receipt.class))).thenAnswer(returnsFirstArg());

        Receipt savedReceipt = receiptService.uploadAndProcessReceipt(inputData);

        assertEquals("TEST_SHOP_NAME", savedReceipt.getShopNameRaw(), "Parsed shop name should match raw shop name in the saved receipt");
        assertEquals("100.0", savedReceipt.getTotalRaw(), "Parsed total should match raw total in the saved receipt");
        assertEquals(LocalDate.now().toString(), savedReceipt.getDateRaw(), "Parsed date should match raw date in the saved receipt");
        assertEquals("10:00", savedReceipt.getTimeRaw(), "Parsed time should match raw time in the saved receipt");
        assertEquals("HEALTHCARE", savedReceipt.getCategoryRaw(), "Parsed category should match raw category in the saved receipt");

        assertEquals("TEST_SHOP_NAME", savedReceipt.getShopName(), "Receipt shop name should match shop name in the saved receipt");
        assertEquals(100, savedReceipt.getTotal(), "Receipt total should match total in the saved receipt");
        assertEquals(LocalDate.now(), savedReceipt.getDate(), "Receipt date should match date in the saved receipt");
        assertEquals(LocalTime.of(10, 0), savedReceipt.getTime(), "Receipt time should match time in the saved receipt");
        assertEquals(Category.HEALTHCARE, savedReceipt.getCategory(), "Receipt category should match category in the saved receipt");

        assertEquals(ValidationStatus.VALID, savedReceipt.getValidationStatus(), "Receipt should be validated");

        verify(receiptRepository, description("Receipt should be saved in the repository")).save(any(Receipt.class));

        byte[] savedReceiptPhoto = Files.readAllBytes(tempReceiptPhotoDir.resolve(savedReceipt.getFilename()));
        assertArrayEquals(receiptPhoto, savedReceiptPhoto, "Saved receipt photo doesn't match uploaded photo");
    }

    @Test
    void uploadAndProcessReceipt_invalidDate_savedButValidationFails() {
        ReceiptDataDTO parsedReceiptDTO = createValidParsedDTO();
        parsedReceiptDTO.setDate("01/01/2026");

        MultipartFile inputData = new MockMultipartFile("receipt", new byte[] {1, 2, 3});

        when(receiptParserClient.parse(inputData)).thenReturn(parsedReceiptDTO);
        when(receiptRepository.save(any(Receipt.class))).thenAnswer(returnsFirstArg());

        Receipt savedReceipt = receiptService.uploadAndProcessReceipt(inputData);

        assertEquals("01/01/2026", savedReceipt.getDateRaw(), "Parsed date should match raw date in the saved receipt");
        assertEquals(LocalTime.of(10, 0), savedReceipt.getTime(), "Even if date is not properly passed, other valid fields (e.g. receipt time in this case) should still be saved");
        assertNull(savedReceipt.getDate(), "Saved receipt date should be null if parser returned invalid format");

        assertEquals(ValidationStatus.INVALID, savedReceipt.getValidationStatus(), "Validation status of saved receipt should be set to INVALID if parser returned invalid format");

        verify(receiptRepository, description("Receipt should be saved in the repository")).save(any(Receipt.class));
    }

    @Test
    void uploadAndProcessReceipt_parserThrows_nothingSavedErrorReturned() throws IOException {
        MultipartFile inputData = new MockMultipartFile("receipt", new byte[] {1, 2, 3});

        RuntimeException parserException = new RuntimeException("Some parser error");
        when(receiptParserClient.parse(inputData)).thenThrow(parserException);

        Throwable receiptServiceException = assertThrows(RuntimeException.class,
                () -> receiptService.uploadAndProcessReceipt(inputData),
                "RuntimeException should be thrown if parsing fails");

        assertSame(parserException, receiptServiceException.getCause(), "Parser exception should be added as cause to the receipt service exception");

        verify(receiptRepository, never().description("Nothing should be saved if parsing fails")).save(any(Receipt.class));

        try (Stream<Path> directoryList = Files.list(tempReceiptPhotoDir)) {
            assertEquals(0, directoryList.count(), "No images should be saved on disk");
        }
    }

    @Test
    void getAllReceipts_receiptsExist_receiptsReturned() {
        Receipt existingReceipt = createValidReceipt();
        List<Receipt> existingReceipts = List.of(existingReceipt);
        Page<Receipt> expectedPage = new PageImpl<>(existingReceipts);

        Pageable request = PageRequest.of(1, 10);

        when(receiptRepository.findAll(request)).thenReturn(expectedPage);

        Page<Receipt> serviceCallResult = receiptService.getAllReceipts(request);

        assertSame(expectedPage, serviceCallResult, "Unexpected set of receipts has been returned from service");
    }

    @Test
    void getAllReceipts_receiptsNotExist_emptyPageReturned() {
        Page<Receipt> receipts = new PageImpl<>(Collections.emptyList());

        when(receiptRepository.findAll(any(Pageable.class))).thenReturn(receipts);

        Page<Receipt> serviceCallResult = receiptService.getAllReceipts(Pageable.unpaged());

        assertTrue(serviceCallResult.isEmpty(), "Empty page should be returned if no receipts present in repository");
    }

    @Test
    void getReceiptById_existingId_returnsReceipt() {
        Receipt existingReceipt = createValidReceipt();
        Long testId = existingReceipt.getId();

        when(receiptRepository.findById(testId)).thenReturn(Optional.of(existingReceipt));

        Receipt receipt = receiptService.getReceiptById(testId);

        assertSame(existingReceipt, receipt, "Unexpected receipt has been returned");
    }

    @Test
    void getReceiptById_missingId_errorThrown() {
        Long testId = 1L;

        assertThrows(RuntimeException.class,
                () -> receiptService.getReceiptById(testId),
                "RuntimeException should be thrown if Receipt ID is missing in the repository");
    }

    @Test
    void getReceiptsImage_existingId_receiptImageReturned() throws IOException {
        byte[] receiptImage = {1, 2, 3};

        String receiptPhotoFileName = "test.jpg";
        Path receiptPhotoPath = tempReceiptPhotoDir.resolve(receiptPhotoFileName);
        Files.write(receiptPhotoPath, receiptImage);

        Receipt existingReceipt = createValidReceipt();
        Long existingReceiptId = existingReceipt.getId();
        existingReceipt.setFilename(receiptPhotoFileName);

        when(receiptRepository.findById(existingReceiptId)).thenReturn(Optional.of(existingReceipt));

        Resource returnedReceiptImage = receiptService.getReceiptsImage(existingReceiptId);

        assertArrayEquals(receiptImage, returnedReceiptImage.getContentAsByteArray(), "Receipt image returned by ReceiptService doesn't match expected image");
    }

    @Test
    void getReceiptsImage_missingId_errorThrown() {
        Long testId = 1L;

        assertThrows(RuntimeException.class,
                () -> receiptService.getReceiptsImage(testId),
                "RuntimeException should be thrown if Receipt ID is missing in the repository");
    }

    @Test
    void updateReceipt_validUpdateDTO_receiptSavedWithNewFields() {
        Receipt existingReceipt = createValidReceipt();
        Long testId = existingReceipt.getId();

        when(receiptRepository.findById(testId)).thenReturn(Optional.of(existingReceipt));
        when(receiptRepository.save(any(Receipt.class))).thenAnswer(returnsFirstArg());

        String newShopName = "NEW_TEST_SHOP_NAME";
        LocalDate newDate = LocalDate.now();
        LocalTime newTime = LocalTime.now();
        double newTotal = 200;
        Category newCategory = Category.FOOD_GROCERIES;

        UpdateReceiptDTO updateReceiptDTO = new UpdateReceiptDTO();
        updateReceiptDTO.setShopName(newShopName);
        updateReceiptDTO.setDate(newDate);
        updateReceiptDTO.setTime(newTime);
        updateReceiptDTO.setTotal(newTotal);
        updateReceiptDTO.setCategory(newCategory);

        receiptService.updateReceipt(testId, updateReceiptDTO);

        verify(receiptRepository).save(receiptCaptor.capture());

        Receipt savedReceipt = receiptCaptor.getValue();
        assertEquals(newShopName, savedReceipt.getShopName(), "Shop name has not been updated");
        assertEquals(newDate, savedReceipt.getDate(), "Date has not been updated");
        assertEquals(newTime, savedReceipt.getTime(), "Time has not been updated");
        assertEquals(newTotal, savedReceipt.getTotal(), "Total value has not been updated");
        assertEquals(newCategory, savedReceipt.getCategory(), "Category has not been updated");
        assertEquals(ValidationStatus.VALID, savedReceipt.getValidationStatus(), "Validation should be successful after update");
    }

    @Test
    void updateReceipt_partialUpdate_onlyIntendedFieldsShouldBeUpdated() {
        Receipt existingReceipt = createValidReceipt();
        Long oldId = existingReceipt.getId();
        Double oldTotal = existingReceipt.getTotal();
        LocalDate oldDate = existingReceipt.getDate();
        LocalTime oldTime = existingReceipt.getTime();
        Category oldCategory = existingReceipt.getCategory();

        when(receiptRepository.findById(oldId)).thenReturn(Optional.of(existingReceipt));
        when(receiptRepository.save(any(Receipt.class))).thenAnswer(returnsFirstArg());

        String newShopName = "NEW_TEST_SHOP_NAME";
        UpdateReceiptDTO updateReceiptDTO = new UpdateReceiptDTO();
        updateReceiptDTO.setShopName(newShopName);

        receiptService.updateReceipt(oldId, updateReceiptDTO);

        verify(receiptRepository).save(receiptCaptor.capture());

        Receipt savedReceipt = receiptCaptor.getValue();
        assertEquals(newShopName, savedReceipt.getShopName(), "Shop name has not been updated");
        assertEquals(oldTotal, savedReceipt.getTotal(), "Old total value should not be updated if it's not a part of UpdateReceiptDTO object");
        assertEquals(oldDate, savedReceipt.getDate(), "Old date value should not be updated if it's not a part of UpdateReceiptDTO object");
        assertEquals(oldTime, savedReceipt.getTime(), "Old time value should not be updated if it's not a part of UpdateReceiptDTO object");
        assertEquals(oldCategory, savedReceipt.getCategory(), "Old category value should not be updated if it's not a part of UpdateReceiptDTO object");
    }

    @Test
    void updateReceipt_invalidTotal_receiptSavedWithValidationStatusInvalid() {
        Receipt existingReceipt = createValidReceipt();
        Long testId = existingReceipt.getId();

        when(receiptRepository.findById(testId)).thenReturn(Optional.of(existingReceipt));
        when(receiptRepository.save(any(Receipt.class))).thenAnswer(returnsFirstArg());

        double newTotal = -100;

        UpdateReceiptDTO updateReceiptDTO = new UpdateReceiptDTO();
        updateReceiptDTO.setTotal(newTotal);

        receiptService.updateReceipt(testId, updateReceiptDTO);

        verify(receiptRepository).save(receiptCaptor.capture());

        Receipt savedReceipt = receiptCaptor.getValue();
        assertEquals(newTotal, savedReceipt.getTotal(), "Total value has not been updated");
        assertEquals(ValidationStatus.INVALID, savedReceipt.getValidationStatus(), "Validation status should be set to INVALID if invalid value has been passed");
    }

    @Test
    void updateReceipt_missingId_errorThrown() {
        Long notExistingId = 1L;

        UpdateReceiptDTO updateReceiptDTO = new UpdateReceiptDTO();

        assertThrows(RuntimeException.class,
                () -> receiptService.updateReceipt(notExistingId, updateReceiptDTO),
                "RuntimeException should be thrown if Receipt ID is missing in the repository");

        verify(receiptRepository, never()).save(any());
    }

    @Test
    void deleteReceipt_existingIdExistingPhoto_deletesFileAndRecord() throws IOException {
        String receiptPhotoFileName = "test.jpg";
        Path receiptPhotoPath = tempReceiptPhotoDir.resolve(receiptPhotoFileName);
        Files.createFile(receiptPhotoPath);

        boolean receiptPhotoExists = Files.exists(receiptPhotoPath);
        assertTrue(receiptPhotoExists, "Temporary receipt photo file has not been created");

        Receipt existingReceipt = createValidReceipt();
        existingReceipt.setFilename(receiptPhotoFileName);
        Long testId = existingReceipt.getId();

        when(receiptRepository.findById(testId)).thenReturn(Optional.of(existingReceipt));

        receiptService.deleteReceipt(testId);

        receiptPhotoExists = Files.exists(receiptPhotoPath);
        assertFalse(receiptPhotoExists, "Receipt photo file has not been deleted from file system");

        verify(receiptRepository).deleteById(testId);
    }

    @Test
    void deleteReceipt_existingIdMissingPhoto_deletesRecordOnly() {
        String receiptPhotoFileName = "test.jpg";

        Receipt existingReceipt = createValidReceipt();
        existingReceipt.setFilename(receiptPhotoFileName);
        Long testId = existingReceipt.getId();

        when(receiptRepository.findById(testId)).thenReturn(Optional.of(existingReceipt));

        assertDoesNotThrow(() -> receiptService.deleteReceipt(testId),
                "There should be no exception thrown in case if photo does not exist");

        verify(receiptRepository).deleteById(testId);
    }

    @Test
    void deleteReceipt_missingId_errorThrown() {
        Long testId = 1L;

        assertThrows(RuntimeException.class,
                () -> receiptService.deleteReceipt(testId),
                "RuntimeException should be thrown if Receipt ID is missing in the repository");

        verify(receiptRepository, never()).deleteById(testId);
    }

    private Receipt createValidReceipt() {
        Receipt receipt = new Receipt();
        receipt.setId(1L);
        receipt.setShopName("TEST_SHOP_NAME");
        receipt.setTotal(100.0);
        receipt.setDate(LocalDate.now().minusDays(1));
        receipt.setTime(LocalTime.now().minusMinutes(1));
        receipt.setCategory(Category.HEALTHCARE);

        return receipt;
    }

    private ReceiptDataDTO createValidParsedDTO() {
        ReceiptDataDTO dto = new ReceiptDataDTO();
        dto.setShopName("TEST_SHOP_NAME");
        dto.setDate(LocalDate.now().toString());
        dto.setTime("10:00");
        dto.setTotal("100.0");
        dto.setCategory("HEALTHCARE");
        return dto;
    }

}