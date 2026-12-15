package com.khalidlatif.banking.service;
import com.khalidlatif.banking.domain.*;import com.khalidlatif.banking.dto.Dtos.*;
import com.khalidlatif.banking.exception.ApiExceptions.*;
import com.khalidlatif.banking.repository.*;
import org.springframework.data.domain.*;import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.*;import java.util.UUID;
@Service public class BankingService {
 final AccountRepository accounts;final TransactionRepository txs;final LedgerRepository ledger;
 public BankingService(AccountRepository a,TransactionRepository t,LedgerRepository l){accounts=a;txs=t;ledger=l;}
 @Transactional public Account create(CreateAccount r){
  String num="DE"+UUID.randomUUID().toString().replace("-","").substring(0,18).toUpperCase();
  return accounts.save(new Account(num,r.ownerName(),r.email(),r.currency()==null?"EUR":r.currency()));}
 @Transactional(readOnly=true) public Account get(Long id){return accounts.findById(id).orElseThrow(()->new NotFound("Account "+id+" not found"));}
 @Transactional(readOnly=true) public Page<Account> list(Pageable p){return accounts.findAll(p);}
 @Transactional(readOnly=true) public PaymentTransaction getTx(Long id){return txs.findById(id).orElseThrow(()->new NotFound("Transaction "+id+" not found"));}
 @Transactional(readOnly=true) public Page<LedgerEntry> history(Long id,Pageable p){get(id);return ledger.findByAccountIdOrderByIdDesc(id,p);}
 static BigDecimal norm(BigDecimal a){return a.setScale(2,RoundingMode.UNNECESSARY);}
 @Transactional public PaymentTransaction deposit(Long id,BigDecimal raw){
  Account a=get(id);BigDecimal amt=norm(raw);a.balance=a.balance.add(amt);accounts.save(a);
  PaymentTransaction t=tx(PaymentTransaction.Type.DEPOSIT,null,id,amt,a.currency,null);
  ledger.save(new LedgerEntry(t.id,id,LedgerEntry.Direction.CREDIT,amt,a.balance));return t;}
 @Transactional public PaymentTransaction withdraw(Long id,BigDecimal raw){
  Account a=get(id);BigDecimal amt=norm(raw);
  if(a.balance.compareTo(amt)<0) throw new Unprocessable("Insufficient funds: balance "+a.balance+" "+a.currency);
  a.balance=a.balance.subtract(amt);accounts.save(a);
  PaymentTransaction t=tx(PaymentTransaction.Type.WITHDRAWAL,id,null,amt,a.currency,null);
  ledger.save(new LedgerEntry(t.id,id,LedgerEntry.Direction.DEBIT,amt,a.balance));return t;}
 /**
  * Atomic transfer: debit, credit and both ledger entries commit together or not at all.
  * Idempotency-Key makes client retries safe — a replay returns the original transaction.
  * @Version on Account gives optimistic locking (409) under concurrent updates.
  */
 @Transactional public PaymentTransaction transfer(TransferRequest r,String key){
  if(key==null||key.isBlank()) throw new Unprocessable("Idempotency-Key header is required for transfers");
  BigDecimal amt=norm(r.amount());
  var existing=txs.findByIdempotencyKey(key);
  if(existing.isPresent()){PaymentTransaction t=existing.get();
   if(t.type==PaymentTransaction.Type.TRANSFER&&t.sourceAccountId.equals(r.sourceAccountId())
     &&t.destinationAccountId.equals(r.destinationAccountId())&&t.amount.compareTo(amt)==0) return t;
   throw new Conflict("Idempotency-Key already used with different transfer details");}
  if(r.sourceAccountId().equals(r.destinationAccountId())) throw new Unprocessable("Source and destination accounts must differ");
  // Load in id order to reduce deadlock risk if row locks are added later.
  Account first=get(Math.min(r.sourceAccountId(),r.destinationAccountId()));
  Account second=get(Math.max(r.sourceAccountId(),r.destinationAccountId()));
  Account src=r.sourceAccountId().equals(first.id)?first:second;
  Account dst=src==first?second:first;
  if(!src.currency.equals(dst.currency)) throw new Unprocessable("Currency mismatch: "+src.currency+" vs "+dst.currency);
  if(src.balance.compareTo(amt)<0) throw new Unprocessable("Insufficient funds: balance "+src.balance+" "+src.currency);
  src.balance=src.balance.subtract(amt);dst.balance=dst.balance.add(amt);
  accounts.save(src);accounts.save(dst);
  PaymentTransaction t=tx(PaymentTransaction.Type.TRANSFER,src.id,dst.id,amt,src.currency,key);
  ledger.save(new LedgerEntry(t.id,src.id,LedgerEntry.Direction.DEBIT,amt,src.balance));
  ledger.save(new LedgerEntry(t.id,dst.id,LedgerEntry.Direction.CREDIT,amt,dst.balance));
  return t;}
 PaymentTransaction tx(PaymentTransaction.Type type,Long s,Long d,BigDecimal amt,String cur,String key){
  PaymentTransaction t=new PaymentTransaction();t.type=type;t.sourceAccountId=s;t.destinationAccountId=d;
  t.amount=amt;t.currency=cur;t.idempotencyKey=key;return txs.save(t);}
}
