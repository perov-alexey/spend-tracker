package org.example.repository;

import org.example.entity.Category;
import org.example.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
    List<Item> findByCategory(Category category);

    @Query("SELECT i FROM Item i WHERE i.receipt.id = :receiptId")
    List<Item> findByReceiptId(Long receiptId);
}

