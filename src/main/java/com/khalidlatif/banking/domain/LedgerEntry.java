package com.khalidlatif.banking.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;import java.time.Instant;
/** One side of a double-entry posting. A transfer writes a DEBIT and a CREDIT of equal amount. */
@Entity @Table(name="ledger_entries")
public class LedgerEntry {
 public enum Direction{DEBIT,CREDIT}
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public Long transactionId;
 @Column(nullable=false) public Long accountId;
 @Enumerated(EnumType.STRING) @Column(nullable=false) public Direction direction;
 @Column(nullable=false,precision=19,scale=2) public BigDecimal amount;
 @Column(nullable=false,precision=19,scale=2) public BigDecimal balanceAfter;
 @Column(nullable=false) public Instant createdAt=Instant.now();
 public LedgerEntry(){} public LedgerEntry(Long t,Long a,Direction d,BigDecimal amt,BigDecimal bal){transactionId=t;accountId=a;direction=d;amount=amt;balanceAfter=bal;}
}
