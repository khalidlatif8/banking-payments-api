package com.khalidlatif.banking.repository;
import com.khalidlatif.banking.domain.LedgerEntry;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface LedgerRepository extends JpaRepository<LedgerEntry,Long>{Page<LedgerEntry> findByAccountIdOrderByIdDesc(Long accountId,Pageable p);}
