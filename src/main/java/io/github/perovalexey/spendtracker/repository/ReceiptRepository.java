package io.github.perovalexey.spendtracker.repository;

import io.github.perovalexey.spendtracker.entity.Receipt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReceiptRepository extends JpaRepository<Receipt, Long> {
    Page<Receipt> findAll(Pageable pageable);

    List<Receipt> findByDateBetween(LocalDate startDate, LocalDate endDate);

    List<Receipt> findByDateBetween(LocalDate startDate, LocalDate endDate, Sort sort);
}

