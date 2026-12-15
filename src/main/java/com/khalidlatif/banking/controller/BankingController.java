package com.khalidlatif.banking.controller;
import com.khalidlatif.banking.dto.Dtos.*;import com.khalidlatif.banking.service.BankingService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api") public class BankingController {
 final BankingService svc; public BankingController(BankingService s){svc=s;}
 @PostMapping("/accounts") ResponseEntity<AccountResponse> create(@Valid @RequestBody CreateAccount r){
  return ResponseEntity.status(HttpStatus.CREATED).body(AccountResponse.of(svc.create(r)));}
 @GetMapping("/accounts/{id}") AccountResponse get(@PathVariable Long id){return AccountResponse.of(svc.get(id));}
 @GetMapping("/accounts") Page<AccountResponse> list(Pageable p){return svc.list(p).map(AccountResponse::of);}
 @PostMapping("/accounts/{id}/deposit") TransactionResponse deposit(@PathVariable Long id,@Valid @RequestBody MoneyRequest r){
  return TransactionResponse.of(svc.deposit(id,r.amount()));}
 @PostMapping("/accounts/{id}/withdraw") TransactionResponse withdraw(@PathVariable Long id,@Valid @RequestBody MoneyRequest r){
  return TransactionResponse.of(svc.withdraw(id,r.amount()));}
 @PostMapping("/transfers") ResponseEntity<TransactionResponse> transfer(@Valid @RequestBody TransferRequest r,
   @RequestHeader(value="Idempotency-Key",required=false) String key){
  return ResponseEntity.status(HttpStatus.CREATED).body(TransactionResponse.of(svc.transfer(r,key)));}
 @GetMapping("/accounts/{id}/transactions") Page<LedgerEntryResponse> history(@PathVariable Long id,Pageable p){
  return svc.history(id,p).map(LedgerEntryResponse::of);}
 @GetMapping("/transactions/{id}") TransactionResponse tx(@PathVariable Long id){return TransactionResponse.of(svc.getTx(id));}
}
