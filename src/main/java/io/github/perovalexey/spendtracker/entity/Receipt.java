package io.github.perovalexey.spendtracker.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "receipts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Receipt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String shopName;

    @Column
    private LocalDate date;

    @Column
    private LocalTime time;

    @Column
    private Category category;

    @Column
    private Double total;

    @Column(nullable = false)
    private ValidationStatus validationStatus;

    @Column
    private String shopNameRaw;

    @Column
    private String dateRaw;

    @Column
    private String timeRaw;

    @Column
    private String categoryRaw;

    @Column
    private String totalRaw;

    @Column
    private String filename;
}

