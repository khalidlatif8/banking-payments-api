package com.khalidlatif.banking.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;import java.time.Instant;
@Entity @Table(name="payment_transactions")
public class PaymentTransaction {
 public enum Type{DEPOSIT,WITHDRAWAL,TRANSFER} public enum Status{COMPLETED}
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(unique=true) public String idempotencyKey;
 @Enumerated(EnumType.STRING) @Column(nullable=false) public Type type;
 public Long sourceAccountId; public Long destinationAccountId;
 @Column(nullable=false,precision=19,scale=2) public BigDecimal amount;
 @Column(nullable=false,length=3) public String currency;
 @Enumerated(EnumType.STRING) @Column(nullable=false) public Status status=Status.COMPLETED;
 @Column(nullable=false) public Instant createdAt=Instant.now();
}
