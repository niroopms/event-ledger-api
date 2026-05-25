package com.ledger.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ledger.demo.entity.AccountBalance;

public interface AccountBalanceRepository
        extends JpaRepository<AccountBalance, String> {
}
