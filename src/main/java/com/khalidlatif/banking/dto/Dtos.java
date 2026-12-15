package com.khalidlatif.banking.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;import java.time.Instant;
import com.khalidlatif.banking.domain.*;
public final class Dtos { private Dtos(){}
 public record CreateAccount(@NotBlank String ownerName,@Email @NotBlank String email,
   @Pattern(regexp="[A-Z]{3}",message="currency must be a 3-letter ISO code") String currency){}
 public record MoneyRequest(@NotNull @DecimalMin(value="0.01",message="amount must be positive")
   @Digits(integer=15,fraction=2) BigDecimal amount){}
 public record TransferRequest(@NotNull Long sourceAccountId,@NotNull Long destinationAccountId,
   @NotNull @DecimalMin(value="0.01",message="amount must be positive") @Digits(integer=15,fraction=2) BigDecimal amount){}
 public record AccountResponse(Long id,String accountNumber,String ownerName,String email,String currency,BigDecimal balance,long version,Instant createdAt){
  public static AccountResponse of(Account a){return new AccountResponse(a.id,a.accountNumber,a.ownerName,a.email,a.currency,a.balance,a.version,a.createdAt);}}
 public record TransactionResponse(Long id,String idempotencyKey,String type,Long sourceAccountId,Long destinationAccountId,BigDecimal amount,String currency,String status,Instant createdAt){
  public static TransactionResponse of(PaymentTransaction t){return new TransactionResponse(t.id,t.idempotencyKey,t.type.name(),t.sourceAccountId,t.destinationAccountId,t.amount,t.currency,t.status.name(),t.createdAt);}}
 public record LedgerEntryResponse(Long id,Long transactionId,Long accountId,String direction,BigDecimal amount,BigDecimal balanceAfter,Instant createdAt){
  public static LedgerEntryResponse of(LedgerEntry e){return new LedgerEntryResponse(e.id,e.transactionId,e.accountId,e.direction.name(),e.amount,e.balanceAfter,e.createdAt);}}
}
