package com.khalidlatif.banking.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;import java.time.Instant;
@Entity @Table(name="accounts")
public class Account {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,unique=true) public String accountNumber;
 @Column(nullable=false) public String ownerName;
 @Column(nullable=false) public String email;
 @Column(nullable=false,length=3) public String currency;
 @Column(nullable=false,precision=19,scale=2) public BigDecimal balance=BigDecimal.ZERO;
 @Version public long version;
 @Column(nullable=false) public Instant createdAt=Instant.now();
 public Account(){} public Account(String n,String o,String e,String c){accountNumber=n;ownerName=o;email=e;currency=c;}
}
