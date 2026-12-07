package com.vr.miniautorizador.infrastructure.persistence.repository;

import com.vr.miniautorizador.infrastructure.persistence.entity.TransactionEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TransactionJpaRepository extends JpaRepository<TransactionEntity, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TransactionEntity t WHERE t.idempotencyKey = :idempotencyKey")
    Optional<TransactionEntity> findByIdempotencyKeyWithLock(@Param("idempotencyKey") String idempotencyKey);
}
