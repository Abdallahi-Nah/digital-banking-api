package com.digitalBanking.digitalBanking.web;

import com.digitalBanking.digitalBanking.dtos.AccountHistoryDTO;
import com.digitalBanking.digitalBanking.dtos.BankAccountDTO;
import com.digitalBanking.digitalBanking.dtos.OperationDTO;
import com.digitalBanking.digitalBanking.entities.BankAccount;
import com.digitalBanking.digitalBanking.entities.Operation;
import com.digitalBanking.digitalBanking.services.IBankAccountServices;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class BankAccountRestController {
    private final IBankAccountServices iBankAccountServices;

    @GetMapping("/accounts/{bankAccountId}")
    public BankAccountDTO getBankAccountDTO(@PathVariable String bankAccountId) {
        return iBankAccountServices.getBankAccount(bankAccountId);
    }

    @GetMapping("/accounts")
    public List<BankAccountDTO> getBankAccounts() {
        return iBankAccountServices.bankAccountDTOList();
    }

    @GetMapping("/accounts/{bankAccountId}/operations")
    public List<OperationDTO> getBankAccountOperations(@PathVariable String bankAccountId) {
        return iBankAccountServices.getBankAccountOperations(bankAccountId);
    }

    @GetMapping("/accounts/{bankAccountId}/pageOperations")
    public AccountHistoryDTO getBankAccountOperations(
            @PathVariable String bankAccountId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "5") int size) {
        return iBankAccountServices.getAccountHistory(bankAccountId, page, size);
    }
}
