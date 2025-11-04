package com.digitalBanking.digitalBanking.repositories;

import com.digitalBanking.digitalBanking.entities.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
