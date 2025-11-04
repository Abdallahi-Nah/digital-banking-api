package com.digitalBanking.digitalBanking.web;

import com.digitalBanking.digitalBanking.dtos.CustomerDTO;
import com.digitalBanking.digitalBanking.entities.Customer;
import com.digitalBanking.digitalBanking.services.IBankAccountServices;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Slf4j
public class CustomerRestController {
    private final IBankAccountServices iBankAccountServices;

    @GetMapping("/customers")
    public List<CustomerDTO> getCustomers() {
        return iBankAccountServices.listCustomers();
    }

    @GetMapping("/customers/{id}")
    public CustomerDTO getCustomer(@PathVariable(name = "id") Long id) {
        return iBankAccountServices.getCustomer(id);
    }

    @PostMapping("/customers")
    public CustomerDTO saveCustomer(@RequestBody CustomerDTO customerDTO) {
        return iBankAccountServices.saveCustomer(customerDTO);
    }

    @PutMapping("/customers/{customerId}")
    public CustomerDTO updateCustomer(@PathVariable Long customerId, @RequestBody CustomerDTO customerDTO) {
        customerDTO.setId(customerId);
        return iBankAccountServices.updateCustomer(customerDTO);
    }

    @DeleteMapping("/customers/{id}")
    public void deleteCustomer(@PathVariable Long id) {
        iBankAccountServices.deleteCustomer(id);
    }
}
