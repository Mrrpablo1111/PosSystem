package com.sh.sh.pos.system.product.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sh.sh.pos.system.product.model.ProductVariant;

public interface ProductVariantRepository
        extends JpaRepository<ProductVariant, Long> {


    // Find a variant belonging to a specific store.
    @Query("""
        SELECT v
        FROM ProductVariant v
        WHERE v.id = :variantId
          AND v.product.store.id = :storeId
    """)
    Optional<ProductVariant> findByIdAndStoreId(
            @Param("variantId") Long variantId,
            @Param("storeId") Long storeId
    );

    // Check SKU uniqueness inside a store.
    @Query("""
        SELECT CASE WHEN COUNT(v) > 0 THEN true ELSE false END
        FROM ProductVariant v
        WHERE v.product.store.id = :storeId
          AND LOWER(v.sku) = LOWER(:sku)
    """)
    boolean existsByStoreIdAndSku(
            @Param("storeId") Long storeId,
            @Param("sku") String sku
    );

    // Check SKU uniqueness during update.
    @Query("""
        SELECT CASE WHEN COUNT(v) > 0 THEN true ELSE false END
        FROM ProductVariant v
        WHERE v.product.store.id = :storeId
          AND LOWER(v.sku) = LOWER(:sku)
          AND v.id <> :variantId
    """)
    boolean existsByStoreIdAndSkuAndIdNot(
            @Param("storeId") Long storeId,
            @Param("sku") String sku,
            @Param("variantId") Long variantId
    );

    // Check barcode uniqueness inside a store.
    @Query("""
        SELECT CASE WHEN COUNT(v) > 0 THEN true ELSE false END
        FROM ProductVariant v
        WHERE v.product.store.id = :storeId
          AND LOWER(v.barcode) = LOWER(:barcode)
    """)
    boolean existsByStoreIdAndBarcode(
            @Param("storeId") Long storeId,
            @Param("barcode") String barcode
    );

    // Check barcode uniqueness during update.
    @Query("""
        SELECT CASE WHEN COUNT(v) > 0 THEN true ELSE false END
        FROM ProductVariant v
        WHERE v.product.store.id = :storeId
          AND LOWER(v.barcode) = LOWER(:barcode)
          AND v.id <> :variantId
    """)
    boolean existsByStoreIdAndBarcodeAndIdNot(
            @Param("storeId") Long storeId,
            @Param("barcode") String barcode,
            @Param("variantId") Long variantId
    );

    // Check generated item-code uniqueness.
    boolean existsByItemCode(String itemCode);

    // Get variants and all option-value information needed for mapping.
    @Query("""
        SELECT DISTINCT v
        FROM ProductVariant v
        LEFT JOIN FETCH v.values vv
        LEFT JOIN FETCH vv.optionValue ov
        LEFT JOIN FETCH ov.option o
        WHERE v.product.id = :productId
    """)
    List<ProductVariant> findByProductIdWithValues(
            @Param("productId") Long productId
    );

    // Search variants within a store.
    @Query("""
        SELECT v
        FROM ProductVariant v
        WHERE v.product.store.id = :storeId
          AND (
              LOWER(v.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
              OR LOWER(v.sku) LIKE LOWER(CONCAT('%', :keyword, '%'))
              OR LOWER(v.barcode) LIKE LOWER(CONCAT('%', :keyword, '%'))
              OR LOWER(v.itemCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
          )
    """)
    List<ProductVariant> search(
            @Param("storeId") Long storeId,
            @Param("keyword") String keyword
    );


    // Find a variant by barcode inside a specific store.
    @Query("""
    SELECT v
    FROM ProductVariant v
    WHERE v.product.store.id = :storeId
      AND LOWER(v.barcode) = LOWER(:barcode)
""")
    Optional<ProductVariant> findByStoreIdAndBarcode(
            @Param("storeId") Long storeId,
            @Param("barcode") String barcode
    );


}



