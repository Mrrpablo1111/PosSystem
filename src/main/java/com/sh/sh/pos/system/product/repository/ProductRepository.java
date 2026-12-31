package com.sh.sh.pos.system.product.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sh.sh.pos.system.product.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

	// product retrieval
	List<Product> findByStoreId(Long storeId);
	Page<Product> findByStoreId(Long storeId, Pageable pageable);
	Optional<Product> findByIdAndStoreId(Long id, Long storeId);

	// Fetch product + store + store admin for authorization
	@Query("""
        SELECT p
        FROM Product p
        JOIN FETCH p.store s
        JOIN FETCH s.storeAdmin
        WHERE p.id = :productId
    """)
	Optional<Product> findByIdWithStoreAndStoreAdmin(
			@Param("productId") Long productId
	);

	//product search
	@Query("""
        SELECT p
        FROM Product p
        LEFT JOIN p.category c
        LEFT JOIN p.supplier s
        WHERE p.store.id = :storeId
          AND (
              LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
              OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :keyword, '%'))
              OR LOWER(p.barcode) LIKE LOWER(CONCAT('%', :keyword, '%'))
              OR LOWER(p.brand) LIKE LOWER(CONCAT('%', :keyword, '%'))
              OR LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
              OR LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
          )
    """)


	Page<Product> searchByKeyword(
			@Param("storeId") Long storeId,
			@Param("keyword") String keyword,
			Pageable pageable
	);

	// SKU UNIQUENESS
	boolean existsBySku(String sku);
	boolean existsByStoreIdAndSku(Long storeId, String sku);
	boolean existsByStoreIdAndSkuAndIdNot(
			Long storeId,
			String sku,
			Long id
	);
	boolean existsBySkuAndIdNot(String sku, Long id);

	// BARCODE UNIQUENESS
	boolean existsByBarcodeAndIdNot(String barcode, Long id);
	boolean existsByStoreIdAndBarcodeAndIdNot(
			Long storeId,
			String barcode,
			Long id
	);
	Optional<Product> findByStoreIdAndBarcode(
			Long storeId,
			String barcode
	);

	// SKU / BARCODE LOOKUP
	Optional<Product> findBySku(String sku);
	Optional<Product> findByBarcode(String barcode);


	// NAME LOOKUP
	List<Product> findByNameContainingIgnoreCase(String name);


	boolean existsByStoreIdAndBarcode(Long storeId, String barcode);

	long countByStore_IdAndActiveTrue(Long storeId);



}
