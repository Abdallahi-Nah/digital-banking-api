package com.digitalBanking.digitalBanking.dtos;

import com.digitalBanking.digitalBanking.entities.Customer;
import com.digitalBanking.digitalBanking.entities.Operation;
import com.digitalBanking.digitalBanking.enums.AccountStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class SavingBankAccountDTO extends BankAccountDTO{
    private String id;
    private Date createdAt;
    private double balance;
    private AccountStatus status;
    private String currency;
    private CustomerDTO customerDTO;
    private double interestRate;
}
