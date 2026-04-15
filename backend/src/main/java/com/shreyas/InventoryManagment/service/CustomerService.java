package com.shreyas.InventoryManagment.service;

import com.shreyas.InventoryManagment.Reporitory.CustomerRepository;
import com.shreyas.InventoryManagment.dto.CustomerDTO;
import com.shreyas.InventoryManagment.entity.Customer;
import com.shreyas.InventoryManagment.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Slf4j
@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    public Customer createCustomer(CustomerDTO dto) {
        if (dto.getPhone() != null && customerRepository.existsByPhone(dto.getPhone()))
            throw new IllegalArgumentException("A customer with phone " + dto.getPhone() + " already exists");

        Customer customer = Customer.builder()
                .name(dto.getName())
                .phone(dto.getPhone())
                .email(dto.getEmail())
                .address(dto.getAddress())
                .build();

        return customerRepository.save(customer);
    }

    public Customer updateCustomer(Integer id, CustomerDTO dto) {
        Customer customer = getById(id);

        // Allow phone change only if the new number isn't taken by someone else
        if (dto.getPhone() != null && !dto.getPhone().equals(customer.getPhone())) {
            if (customerRepository.existsByPhone(dto.getPhone()))
                throw new IllegalArgumentException("Phone number already in use");
        }

        customer.setName(dto.getName());
        customer.setPhone(dto.getPhone());
        customer.setEmail(dto.getEmail());
        customer.setAddress(dto.getAddress());
        return customerRepository.save(customer);
    }

    public Customer getById(Integer id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));
    }

    public Optional<Customer> findByPhone(String phone) {
        return customerRepository.findByPhone(phone);
    }

    public Page<Customer> getAll(Pageable pageable) {
        return customerRepository.findAll(pageable);
    }

    public Page<Customer> search(String query, Pageable pageable) {
        return customerRepository.search(query, pageable);
    }

    public void deleteCustomer(Integer id) {
        Customer c = getById(id);
        customerRepository.delete(c);
    }

    /**
     * Called by SalesService after a successful sale.
     * Awards 1 loyalty point per ₹100 spent (rounded down).
     */
    @Transactional
    public void recordPurchase(Integer customerId, BigDecimal saleTotal) {
        Customer customer = getById(customerId);
        customer.setTotalPurchaseAmount(customer.getTotalPurchaseAmount().add(saleTotal));

        int pointsEarned = saleTotal.divide(BigDecimal.valueOf(100), 0, java.math.RoundingMode.DOWN).intValue();
        customer.setLoyaltyPoints(customer.getLoyaltyPoints() + pointsEarned);

        customerRepository.save(customer);
        log.info("Customer {} earned {} points (total: {})", customer.getName(), pointsEarned, customer.getLoyaltyPoints());
    }
}