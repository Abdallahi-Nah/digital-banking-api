package com.digitalBanking.digitalBanking.services;

import com.digitalBanking.digitalBanking.dtos.*;
import com.digitalBanking.digitalBanking.entities.*;
import com.digitalBanking.digitalBanking.enums.OpType;
import com.digitalBanking.digitalBanking.mappers.BankAccountMapperImpl;
import com.digitalBanking.digitalBanking.repositories.BankAccountRepository;
import com.digitalBanking.digitalBanking.repositories.CustomerRepository;
import com.digitalBanking.digitalBanking.repositories.OperationRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Transactional
@RequiredArgsConstructor
public class BankAccountServicesImpl implements IBankAccountServices {
    private final CustomerRepository customerRepository;
    private final BankAccountRepository bankAccountRepository;
    private final OperationRepository operationRepository;
    private final BankAccountMapperImpl bankAccountMapper;

    @Override
    public CustomerDTO saveCustomer(CustomerDTO customerDTO) {
        Customer customer = bankAccountMapper.fromCustomerDTO(customerDTO);
        Customer savedCustomer = customerRepository.save(customer);
        return bankAccountMapper.fromCustomer(savedCustomer);
    }

    @Override
    public List<CustomerDTO> listCustomers() {
        List<Customer> customers = customerRepository.findAll();
        List<CustomerDTO> customersDTOS = customers.stream()
                .map(customer -> bankAccountMapper.fromCustomer(customer))
                .collect(Collectors.toList());
        return customersDTOS;
    }

    @Override
    public CustomerDTO getCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(()->new RuntimeException("customer not found"));
        return bankAccountMapper.fromCustomer(customer);
    }

    @Override
    public BankAccount getBankAccount2(String accountId) {
        return bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Bank account not found"));
    }

    @Override
    public void debit(String accountId, double amount, String description) {
        BankAccount bankAccount = getBankAccount2(accountId);
        if(bankAccount.getBalance() < amount) {
            throw new RuntimeException("Insufficient balance");
        }
        Operation operation = new Operation();
        operation.setBankAccount(bankAccount);
        operation.setAmount(amount);
        operation.setDate(new Date());
        operation.setType(OpType.DEBIT);
        operation.setDescription(description);
        operationRepository.save(operation);

        bankAccount.setBalance(bankAccount.getBalance() - amount);
        bankAccountRepository.save(bankAccount);
    }

    @Override
    public void credit(String accountId, double amount, String description) {
        BankAccount bankAccount = getBankAccount2(accountId);
        Operation operation = new Operation();
        operation.setBankAccount(bankAccount);
        operation.setAmount(amount);
        operation.setDate(new Date());
        operation.setType(OpType.CREDIT);
        operation.setDescription(description);
        operationRepository.save(operation);

        bankAccount.setBalance(bankAccount.getBalance() + amount);
        bankAccountRepository.save(bankAccount);
    }

    @Override
    public void transfer(String accountIdSource, String accountIdDestination, double amount, String description) {
        BankAccount bankAccountSource = getBankAccount2(accountIdSource);
        BankAccount bankAccountDestination = getBankAccount2(accountIdDestination);

        if (bankAccountSource == null) {
            throw new RuntimeException("Bank account source not found");
        }

        if (bankAccountDestination == null) {
            throw new RuntimeException("Bank account destination not found");
        }

        debit(accountIdSource, amount, description);
        credit(accountIdDestination, amount, description);
    }

    @Override
    public List<BankAccountDTO> bankAccountDTOList() {
        List<BankAccount> bankAccounts = bankAccountRepository.findAll();

        List<BankAccountDTO> bankAccountDTOS = bankAccounts.stream().map(bankAccount -> {
            if (bankAccount instanceof SavingAccount) {
                return bankAccountMapper.fromSavingAccount((SavingAccount) bankAccount);
            } else {
                return bankAccountMapper.fromCurrentAccount((CurrentAccount) bankAccount);
            }
        }).toList();
        return bankAccountDTOS;
    }

    @Override
    public CustomerDTO updateCustomer(CustomerDTO customerDTO) {
        Customer customer = bankAccountMapper.fromCustomerDTO(customerDTO);
        Customer savedCustomer = customerRepository.save(customer);
        return bankAccountMapper.fromCustomer(savedCustomer);
    }

    @Override
    public void deleteCustomer(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        List<BankAccount> bankAccounts = customer.getBankAccounts();

        for(BankAccount bankAccount:bankAccounts) {
            operationRepository.deleteAll(bankAccount.getOperations());
        }

        bankAccountRepository.deleteAll(customer.getBankAccounts());

        customerRepository.delete(customer);
    }

    @Override
    public CurrentBankAccountDTO saveCurrentBankAccount(double initialBalance, double overDraft, Long customerId) {
        CurrentAccount bankAccount;
        Customer customer = customerRepository.findById(customerId).orElse(null);

        if(customer == null) {
            throw new RuntimeException("Customer not found");
        } else {
            bankAccount = new CurrentAccount();
            bankAccount.setId(UUID.randomUUID().toString());
            bankAccount.setCreatedAt(new Date());
            bankAccount.setBalance(initialBalance);
            bankAccount.setCustomer(customer);
            bankAccount.setOverDraft(overDraft);
            bankAccountRepository.save(bankAccount);
            return bankAccountMapper.fromCurrentAccount(bankAccount);
        }
    }

    @Override
    public SavingBankAccountDTO saveSavingAccount(double initialBalance, double interestRate, Long customerId) {
        SavingAccount bankAccount;
        Customer customer = customerRepository.findById(customerId).orElse(null);

        if(customer == null) {
            throw new RuntimeException("Customer not found");
        } else {
            bankAccount = new SavingAccount();
            bankAccount.setId(UUID.randomUUID().toString());
            bankAccount.setCreatedAt(new Date());
            bankAccount.setBalance(initialBalance);
            bankAccount.setCustomer(customer);
            bankAccount.setInterestRate(interestRate);

            bankAccountRepository.save(bankAccount);
            return bankAccountMapper.fromSavingAccount(bankAccount);
        }
    }

    @Override
    public BankAccountDTO getBankAccount(String accountId) {
        BankAccount bankAccount = bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Bank account not found"));
        if(bankAccount instanceof SavingAccount) {
            SavingAccount savingAccount = (SavingAccount) bankAccount;
            return bankAccountMapper.fromSavingAccount(savingAccount);
        } else {
            CurrentAccount currentAccount = (CurrentAccount) bankAccount;
            return bankAccountMapper.fromCurrentAccount(currentAccount);
        }
    }

    @Override
    public List<OperationDTO> getBankAccountOperations(String bankAccountId) {
        List<Operation> operations = operationRepository.findByBankAccount_Id(bankAccountId);
        List<OperationDTO> operationsDTOs = operations.stream().map(bankAccountMapper::fromOperation).toList();
        return operationsDTOs;
    }

    @Override
    public AccountHistoryDTO getAccountHistory(String bankAccountId, int page, int size) {
        BankAccount bankAccount = bankAccountRepository.findById(bankAccountId).orElseThrow(
                () -> new RuntimeException("Bank account not found")
        );
        Page<Operation> accountOperations = operationRepository.findByBankAccount_Id(bankAccountId, PageRequest.of(page, size));
        AccountHistoryDTO accountHistoryDTO = new AccountHistoryDTO();
        Stream<OperationDTO> operationDTOStream = accountOperations.getContent().stream().map(operation -> {
            return bankAccountMapper.fromOperation(operation);
        });
        accountHistoryDTO.setOperationDTOS(operationDTOStream.toList());
        accountHistoryDTO.setAccountId(bankAccount.getId());
        accountHistoryDTO.setBalance(bankAccount.getBalance());
        accountHistoryDTO.setCurrentPage(page);
        accountHistoryDTO.setPageSize(size);
        accountHistoryDTO.setTotalPages(accountOperations.getTotalPages());
        return accountHistoryDTO;
    }
}
