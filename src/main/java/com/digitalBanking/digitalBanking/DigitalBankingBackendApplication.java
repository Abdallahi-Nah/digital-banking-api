package com.digitalBanking.digitalBanking;

import com.digitalBanking.digitalBanking.entities.CurrentAccount;
import com.digitalBanking.digitalBanking.entities.Customer;
import com.digitalBanking.digitalBanking.entities.Operation;
import com.digitalBanking.digitalBanking.entities.SavingAccount;
import com.digitalBanking.digitalBanking.enums.AccountStatus;
import com.digitalBanking.digitalBanking.enums.OpType;
import com.digitalBanking.digitalBanking.repositories.BankAccountRepository;
import com.digitalBanking.digitalBanking.repositories.CustomerRepository;
import com.digitalBanking.digitalBanking.repositories.OperationRepository;
import com.digitalBanking.digitalBanking.services.IBankAccountServices;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.Date;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Stream;

@SpringBootApplication
public class DigitalBankingBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(DigitalBankingBackendApplication.class, args);
	}

//	@Bean
//	CommandLineRunner commandLineRunner(IBankAccountServices bankAccountServices) {
//		return args -> {
//			Stream.of("Abdou", "Sidi", "Ali").forEach(nom -> {
//				Customer customer = new Customer();
//				customer.setNom(nom);
//				customer.setEmail(nom + "@gmail.com");
//				bankAccountServices.saveCustomer(customer);
//			});
//
//			bankAccountServices.listCustomers().forEach(customer -> {
//				CurrentAccount currentAccount = bankAccountServices.saveCurrentAccount(9000, 1200, customer.getId());
//				SavingAccount savingAccount = bankAccountServices.saveSavingAccount(10000, 3.5, customer.getId());
//				bankAccountServices.credit(currentAccount.getId(), 3000, "add some money");
//				bankAccountServices.debit(savingAccount.getId(), 2000, "get some money");
//				bankAccountServices.transfer(savingAccount.getId(), currentAccount.getId(), 1000, "your money");
//			});
//		};
//	}

//	@Bean
	CommandLineRunner start(CustomerRepository customerRepository,
							BankAccountRepository bankAccountRepository,
							OperationRepository operationRepository) {
		return args -> {
			Stream.of("Abdou", "Sidi", "Ali").forEach(nom -> {
				Customer customer = new Customer();
				customer.setNom(nom);
				customer.setEmail(nom + "@gmail.com");
				customerRepository.save(customer);
			});
			customerRepository.findAll().forEach(customer -> {
				CurrentAccount currentAccount = new CurrentAccount();
				currentAccount.setId(UUID.randomUUID().toString());
				currentAccount.setCreatedAt(new Date());
				currentAccount.setBalance(Math.random()*90000);
				currentAccount.setStatus(AccountStatus.CREATED);
				currentAccount.setCurrency("UM");
				currentAccount.setOverDraft(9000);
				currentAccount.setCustomer(customer);
				bankAccountRepository.save(currentAccount);
//				========================================================
				SavingAccount savingAccount = new SavingAccount();
				savingAccount.setId(UUID.randomUUID().toString());
				savingAccount.setCreatedAt(new Date());
				savingAccount.setBalance(Math.random()*90000);
				savingAccount.setStatus(AccountStatus.CREATED);
				savingAccount.setCurrency("UM");
				savingAccount.setInterestRate(4.5);
				savingAccount.setCustomer(customer);
				bankAccountRepository.save(savingAccount);
			});
			bankAccountRepository.findAll().forEach(bankAccount -> {
				for (int i = 0; i < 5; i++) {
					Operation operation = new Operation();
					operation.setDate(new Date());
					operation.setAmount(Math.random()*8000);
					operation.setType(Math.random() > 0.5 ? OpType.DEBIT : OpType.CREDIT);
					operation.setBankAccount(bankAccount);
					operationRepository.save(operation);
				}
			});
		};
	}
}
