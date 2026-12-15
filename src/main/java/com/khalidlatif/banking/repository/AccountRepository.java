package com.khalidlatif.banking.repository;
import com.khalidlatif.banking.domain.Account;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AccountRepository extends JpaRepository<Account,Long>{}
