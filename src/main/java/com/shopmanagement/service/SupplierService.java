package com.shopmanagement.service;

import com.shopmanagement.dto.SupplierDTO;
import com.shopmanagement.entity.Supplier;
import com.shopmanagement.entity.Supplier.SupplierStatus;
import com.shopmanagement.exception.ResourceNotFoundException;
import com.shopmanagement.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public List<SupplierDTO> getAllSuppliers() {
        log.debug("Fetching all suppliers");
        return supplierRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public SupplierDTO getSupplierById(Long id) {
        log.debug("Fetching supplier with id: {}", id);
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + id));
        return convertToDTO(supplier);
    }

    public SupplierDTO getSupplierByCode(String code) {
        log.debug("Fetching supplier with code: {}", code);
        Supplier supplier = supplierRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with code: " + code));
        return convertToDTO(supplier);
    }

    public SupplierDTO createSupplier(SupplierDTO dto) {
        log.info("Creating new supplier with code: {}", dto.getCode());
        
        if (supplierRepository.findByCode(dto.getCode()).isPresent()) {
            throw new IllegalArgumentException("Supplier with code " + dto.getCode() + " already exists");
        }
        
        Supplier supplier = convertToEntity(dto);
        supplier.setStatus(SupplierStatus.PENDING);
        
        Supplier savedSupplier = supplierRepository.save(supplier);
        log.info("Created supplier with id: {}", savedSupplier.getId());
        
        return convertToDTO(savedSupplier);
    }

    public SupplierDTO updateSupplier(Long id, SupplierDTO dto) {
        log.info("Updating supplier with id: {}", id);
        
        Supplier existingSupplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + id));
        
        existingSupplier.setName(dto.getName());
        existingSupplier.setContactPerson(dto.getContactPerson());
        existingSupplier.setEmail(dto.getEmail());
        existingSupplier.setPhone(dto.getPhone());
        existingSupplier.setAddress(dto.getAddress());
        existingSupplier.setCity(dto.getCity());
        existingSupplier.setCountry(dto.getCountry());
        existingSupplier.setNotes(dto.getNotes());
        
        if (dto.getStatus() != null) {
            existingSupplier.setStatus(dto.getStatus());
        }
        
        Supplier savedSupplier = supplierRepository.save(existingSupplier);
        log.info("Updated supplier with id: {}", savedSupplier.getId());
        
        return convertToDTO(savedSupplier);
    }

    public SupplierDTO approveSupplier(Long id) {
        log.info("Approving supplier with id: {}", id);
        
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + id));
        
        supplier.setStatus(SupplierStatus.APPROVED);
        Supplier savedSupplier = supplierRepository.save(supplier);
        
        return convertToDTO(savedSupplier);
    }

    public SupplierDTO rejectSupplier(Long id) {
        log.info("Rejecting supplier with id: {}", id);
        
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + id));
        
        supplier.setStatus(SupplierStatus.REJECTED);
        Supplier savedSupplier = supplierRepository.save(supplier);
        
        return convertToDTO(savedSupplier);
    }

    public SupplierDTO suspendSupplier(Long id) {
        log.info("Suspending supplier with id: {}", id);
        
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + id));
        
        supplier.setStatus(SupplierStatus.SUSPENDED);
        Supplier savedSupplier = supplierRepository.save(supplier);
        
        return convertToDTO(savedSupplier);
    }

    public void deleteSupplier(Long id) {
        log.info("Deleting supplier with id: {}", id);
        
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + id));
        
        supplierRepository.delete(supplier);
        log.info("Deleted supplier with id: {}", id);
    }

    public List<SupplierDTO> getSuppliersByStatus(SupplierStatus status) {
        return supplierRepository.findByStatus(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<SupplierDTO> searchSuppliers(String name) {
        return supplierRepository.findByNameContainingIgnoreCase(name).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private SupplierDTO convertToDTO(Supplier supplier) {
        return SupplierDTO.builder()
                .id(supplier.getId())
                .code(supplier.getCode())
                .name(supplier.getName())
                .contactPerson(supplier.getContactPerson())
                .email(supplier.getEmail())
                .phone(supplier.getPhone())
                .address(supplier.getAddress())
                .city(supplier.getCity())
                .country(supplier.getCountry())
                .status(supplier.getStatus())
                .notes(supplier.getNotes())
                .build();
    }

    private Supplier convertToEntity(SupplierDTO dto) {
        return Supplier.builder()
                .code(dto.getCode())
                .name(dto.getName())
                .contactPerson(dto.getContactPerson())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .address(dto.getAddress())
                .city(dto.getCity())
                .country(dto.getCountry())
                .notes(dto.getNotes())
                .build();
    }
}
