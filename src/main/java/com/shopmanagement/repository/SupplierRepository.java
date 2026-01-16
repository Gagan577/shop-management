package com.shopmanagement.repository;

import com.shopmanagement.entity.Supplier;
import com.shopmanagement.entity.Supplier.SupplierStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    
    Optional<Supplier> findByCode(String code);
    
    Optional<Supplier> findByEmail(String email);
    
    List<Supplier> findByStatus(SupplierStatus status);
    
    List<Supplier> findByCity(String city);
    
    List<Supplier> findByCountry(String country);
    
    List<Supplier> findByNameContainingIgnoreCase(String name);
}
