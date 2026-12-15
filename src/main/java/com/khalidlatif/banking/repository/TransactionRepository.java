package com.khalidlatif.banking.repository;
import com.khalidlatif.banking.domain.PaymentTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface TransactionRepository extends JpaRepository<PaymentTransaction,Long>{Optional<PaymentTransaction> findByIdempotencyKey(String key);}
