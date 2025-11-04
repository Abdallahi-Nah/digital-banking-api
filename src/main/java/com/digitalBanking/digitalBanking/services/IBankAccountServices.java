package com.digitalBanking.digitalBanking.services;

import com.digitalBanking.digitalBanking.dtos.*;
import com.digitalBanking.digitalBanking.entities.*;

import java.util.List;

public interface IBankAccountServices {
    CustomerDTO saveCustomer(CustomerDTO customerDTO);
    List<CustomerDTO> listCustomers();
    CustomerDTO getCustomer(Long id);

    void debit(String accountId, double amount, String description);
    void credit(String accountId, double amount, String description);
    void transfer(String accountIdSource, String accountIdDestination, double amount, String description);

    List<BankAccountDTO> bankAccountDTOList();

    CustomerDTO updateCustomer(CustomerDTO customerDTO);

    void deleteCustomer(Long customerId);

    CurrentBankAccountDTO saveCurrentBankAccount(double initialBalance, double overDraft, Long customerId);
    SavingBankAccountDTO saveSavingAccount(double initialBalance, double interestRate, Long customerId);
    BankAccountDTO getBankAccount(String accountId);
    BankAccount getBankAccount2(String accountId);

    List<OperationDTO> getBankAccountOperations(String bankAccountId);


    AccountHistoryDTO getAccountHistory(String bankAccountId, int page, int size);
}
