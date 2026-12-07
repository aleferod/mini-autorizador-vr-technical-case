package com.vr.miniautorizador.infrastructure.persistence.repository;

import com.vr.miniautorizador.infrastructure.persistence.entity.CardEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CardJpaRepository extends JpaRepository<CardEntity, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM CardEntity c WHERE c.cardNumber = :cardNumber")
    Optional<CardEntity> findByCardNumberWithLock(@Param("cardNumber") String cardNumber);
}
