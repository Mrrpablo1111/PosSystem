package com.sh.sh.pos.system.barcode.repository;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.barcode.model.ProductBarcode;

public interface ProductBarcodeRepository extends JpaRepository<ProductBarcode, Long> {

    Optional<ProductBarcode> findByStoreIdAndBarcodeAndActiveTrue(Long storeId, String barcode);

    boolean existsByStoreIdAndBarcode(Long storeId, String barcode);

    boolean existsByStoreIdAndBarcodeAndIdNot(Long storeId,
                                              String barcode,
                                              Long id);


    List<ProductBarcode> findByProductIdOrderByPrimaryDescCreatedAtAsc(
            Long productId
    );

    List<ProductBarcode> findByVariantId(Long variantId);

    List<ProductBarcode> findByProductIdAndVariantId(
            Long productId,
            Long variantId
    );

    // Product-level barcode siblings only.
    List<ProductBarcode> findByProduct_IdAndVariantIsNull(Long productId);
}
