package com.digitalBanking.digitalBanking.repositories;

import com.digitalBanking.digitalBanking.entities.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BankAccountRepository extends JpaRepository<BankAccount, String> {
}
