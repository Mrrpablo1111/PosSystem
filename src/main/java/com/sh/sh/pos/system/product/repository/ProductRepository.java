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
	
	List<Product> findByStoreId(Long storeId);
	Page<Product> findByStoreId(Long storeId, Pageable pageable);
	  @Query("""
        SELECT p
        FROM Product p
        LEFT JOIN p.category c
        LEFT JOIN p.supplier s
        WHERE p.store.id = :storeId
        AND (
            LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%'))
            OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :query, '%'))
            OR LOWER(p.barcode) LIKE LOWER(CONCAT('%', :query, '%'))
            OR LOWER(p.brand) LIKE LOWER(CONCAT('%', :query, '%'))
            OR LOWER(c.name) LIKE LOWER(CONCAT('%', :query, '%'))
            OR LOWER(s.name) LIKE LOWER(CONCAT('%', :query, '%'))
        )
    """)
	List<Product> searchByKeyword(@Param("storeId") Long storeId, @Param("query") String keyword);
	boolean existsBySku(String sku);

	boolean existsBySkuAndIdNot(String sku, Long id);
	boolean existsByBarcodeAndIdNot(String barcode, Long id);

	Optional<Product> findBySku(String sku);

	Optional<Product> findByBarcode(String barcode);

	List<Product> findByNameContainingIgnoreCase(String name);

    boolean existsByBarcode(String barcode);

	boolean existsByStoreIdAndSku(Long storeId, String sku);
	boolean existsByStoreIdAndSkuAndIdNot(
			Long storeId,
			String sku,
			Long id
	);
	boolean existsByStoreIdAndBarcodeAndIdNot(
			Long storeId,
			String barcode,
			Long id
	);
	boolean existsByStoreIdAndBarcode(Long storeId, String barcode);
	@Query("""
    SELECT p
    FROM Product p
    WHERE p.store.id = :storeId
      AND LOWER(p.barcode) = LOWER(:barcode)
""")
	Optional<Product> findByStoreIdAndBarcode(
			@Param("storeId") Long storeId,
			@Param("barcode") String barcode
	);


}
