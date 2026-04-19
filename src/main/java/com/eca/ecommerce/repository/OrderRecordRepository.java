package com.eca.ecommerce.repository;

import com.eca.ecommerce.model.OrderRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRecordRepository extends JpaRepository<OrderRecord, Long> {
}
