package com.paylite.payment;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {

	Optional<Payment> findByIdAndMerchantId(UUID id, UUID merchantId);

	// SELECT ... FOR UPDATE: other transactions must wait until this one finishes.
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select p from Payment p where p.id = :id and p.merchantId = :merchantId")
	Optional<Payment> lockByIdAndMerchantId(UUID id, UUID merchantId);

	Page<Payment> findByMerchantIdOrderByCreatedAtDesc(UUID merchantId, Pageable pageable);
}