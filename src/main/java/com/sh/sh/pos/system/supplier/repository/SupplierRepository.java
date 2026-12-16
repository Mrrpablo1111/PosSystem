package com.sh.sh.pos.system.supplier.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.supplier.model.Supplier;


public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    Optional<Supplier> findByCode(String code);
    List<Supplier> findAllByStore_Id(Long storeId);
    boolean existsByCodeAndStore_Id(String code, Long storeId);
    List<Supplier> findByStoreId(Long storeId);
    Optional<Supplier> findByIdAndStoreId(Long id, Long storeId);

    boolean existsByCode(String code);
}