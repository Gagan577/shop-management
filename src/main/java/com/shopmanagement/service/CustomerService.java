package com.shopmanagement.service;

import com.shopmanagement.dto.CustomerDTO;
import com.shopmanagement.entity.Customer;
import com.shopmanagement.entity.Customer.LoyaltyTier;
import com.shopmanagement.exception.ResourceNotFoundException;
import com.shopmanagement.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    public List<CustomerDTO> getAllCustomers() {
        log.debug("Fetching all customers");
        return customerRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<CustomerDTO> getActiveCustomers() {
        return customerRepository.findByIsActiveTrue().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public CustomerDTO getCustomerById(Long id) {
        log.debug("Fetching customer with id: {}", id);
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        return convertToDTO(customer);
    }

    public CustomerDTO getCustomerByCode(String code) {
        Customer customer = customerRepository.findByCustomerCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with code: " + code));
        return convertToDTO(customer);
    }

    public CustomerDTO getCustomerByEmail(String email) {
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with email: " + email));
        return convertToDTO(customer);
    }

    public CustomerDTO createCustomer(CustomerDTO dto) {
        log.info("Creating new customer with email: {}", dto.getEmail());
        
        if (customerRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Customer with email " + dto.getEmail() + " already exists");
        }
        
        Customer customer = convertToEntity(dto);
        customer.setCustomerCode("CUST-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        customer.setLoyaltyPoints(0);
        customer.setLoyaltyTier(LoyaltyTier.BRONZE);
        customer.setIsActive(true);
        
        Customer savedCustomer = customerRepository.save(customer);
        log.info("Created customer with id: {}", savedCustomer.getId());
        
        return convertToDTO(savedCustomer);
    }

    public CustomerDTO updateCustomer(Long id, CustomerDTO dto) {
        log.info("Updating customer with id: {}", id);
        
        Customer existingCustomer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        
        existingCustomer.setFirstName(dto.getFirstName());
        existingCustomer.setLastName(dto.getLastName());
        existingCustomer.setPhone(dto.getPhone());
        existingCustomer.setAddress(dto.getAddress());
        existingCustomer.setCity(dto.getCity());
        existingCustomer.setPostalCode(dto.getPostalCode());
        existingCustomer.setCountry(dto.getCountry());
        existingCustomer.setDateOfBirth(dto.getDateOfBirth());
        
        if (dto.getIsActive() != null) {
            existingCustomer.setIsActive(dto.getIsActive());
        }
        
        Customer savedCustomer = customerRepository.save(existingCustomer);
        log.info("Updated customer with id: {}", savedCustomer.getId());
        
        return convertToDTO(savedCustomer);
    }

    public void deleteCustomer(Long id) {
        log.info("Deactivating customer with id: {}", id);
        
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        
        customer.setIsActive(false);
        customerRepository.save(customer);
        log.info("Deactivated customer with id: {}", id);
    }

    public CustomerDTO addLoyaltyPoints(Long id, Integer points) {
        log.info("Adding {} loyalty points to customer id: {}", points, id);
        
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        
        customer.setLoyaltyPoints(customer.getLoyaltyPoints() + points);
        updateLoyaltyTier(customer);
        
        Customer savedCustomer = customerRepository.save(customer);
        return convertToDTO(savedCustomer);
    }

    public CustomerDTO deductLoyaltyPoints(Long id, Integer points) {
        log.info("Deducting {} loyalty points from customer id: {}", points, id);
        
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        
        if (customer.getLoyaltyPoints() < points) {
            throw new IllegalArgumentException("Insufficient loyalty points");
        }
        
        customer.setLoyaltyPoints(customer.getLoyaltyPoints() - points);
        updateLoyaltyTier(customer);
        
        Customer savedCustomer = customerRepository.save(customer);
        return convertToDTO(savedCustomer);
    }

    public List<CustomerDTO> getCustomersByLoyaltyTier(LoyaltyTier tier) {
        return customerRepository.findByLoyaltyTier(tier).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<CustomerDTO> searchCustomers(String name) {
        return customerRepository.searchByName(name).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private void updateLoyaltyTier(Customer customer) {
        int points = customer.getLoyaltyPoints();
        
        if (points >= 10000) {
            customer.setLoyaltyTier(LoyaltyTier.PLATINUM);
        } else if (points >= 5000) {
            customer.setLoyaltyTier(LoyaltyTier.GOLD);
        } else if (points >= 1000) {
            customer.setLoyaltyTier(LoyaltyTier.SILVER);
        } else {
            customer.setLoyaltyTier(LoyaltyTier.BRONZE);
        }
    }

    private CustomerDTO convertToDTO(Customer customer) {
        return CustomerDTO.builder()
                .id(customer.getId())
                .customerCode(customer.getCustomerCode())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .address(customer.getAddress())
                .city(customer.getCity())
                .postalCode(customer.getPostalCode())
                .country(customer.getCountry())
                .dateOfBirth(customer.getDateOfBirth())
                .loyaltyPoints(customer.getLoyaltyPoints())
                .loyaltyTier(customer.getLoyaltyTier())
                .isActive(customer.getIsActive())
                .build();
    }

    private Customer convertToEntity(CustomerDTO dto) {
        return Customer.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .address(dto.getAddress())
                .city(dto.getCity())
                .postalCode(dto.getPostalCode())
                .country(dto.getCountry())
                .dateOfBirth(dto.getDateOfBirth())
                .build();
    }
}
