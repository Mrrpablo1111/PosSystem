package com.sh.sh.pos.system.product.service;

import java.util.List;
import java.util.function.Consumer;

import com.sh.sh.pos.system.common.request.PageRequestDTO;
import com.sh.sh.pos.system.common.response.PageResponse;
import com.sh.sh.pos.system.common.util.PageableUtil;

import com.sh.sh.pos.system.product.dto.request.ProductUpdateRequestDTO;
import com.sh.sh.pos.system.security.util.SecurityUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.domain.UnitType;
import com.sh.sh.pos.system.exception.ResourceNotFoundException;
import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.product.mapper.ProductMapper;
import com.sh.sh.pos.system.category.model.Category;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.store.model.Store;
import com.sh.sh.pos.system.supplier.model.Supplier;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.product.dto.response.ProductDTO;
import com.sh.sh.pos.system.category.repository.CategoryRepository;
import com.sh.sh.pos.system.product.repository.ProductRepository;
import com.sh.sh.pos.system.store.repository.StoreRepository;
import com.sh.sh.pos.system.supplier.repository.SupplierRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final StoreRepository storeRepository;
    private final SupplierRepository supplierRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    private final SecurityUtil securityUtil;

    // ---------------------------------------------------------
    // CREATE
    // ---------------------------------------------------------

    @Override
    @Transactional
    public ProductDTO createProduct(ProductDTO productDTO) {

        if (productDTO == null) {
            throw new UserException("Product request is required.");
        }

        if (productDTO.getName() == null
                || productDTO.getName().isBlank()) {
            throw new UserException("Product name is required.");
        }

        if (productDTO.getSellingPrice() == null) {
            throw new UserException("Selling price is required.");
        }

        // Get the store from the authenticated user.
        Store store = getCurrentStore();

        // If a client still sends storeId, don't allow another store's ID.
        if (productDTO.getStoreId() != null
                && !productDTO.getStoreId().equals(store.getId())) {
            throw new AccessDeniedException(
                    "You cannot create products for another store."
            );
        }

        // Validate uniqueness inside this store.
        validateSkuUnique(productDTO.getSku(), store.getId(), null);
        validateBarcodeUnique(productDTO.getBarcode(), store.getId(), null);

        // Verify that category and supplier belong to this store.
        Category category = resolveCategory(
                productDTO.getCategoryId(),
                store.getId()
        );

        Supplier supplier = resolveSupplier(
                productDTO.getSupplierId(),
                store.getId()
        );

        Product product = productMapper.toEntity(
                productDTO,
                store,
                category,
                supplier
        );

        Product savedProduct = productRepository.save(product);

        return productMapper.toDTO(savedProduct);
    }

    // ---------------------------------------------------------
    // GET BY ID
    // ---------------------------------------------------------

    @Override
    public ProductDTO getProductById(Long id) {

        Product product = findProduct(id);

        // A user must not read another store's product.
        securityUtil.checkAuthority(product.getStore());

        return productMapper.toDTO(product);
    }

    // ---------------------------------------------------------
    // GET ALL PRODUCTS
    // ---------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductDTO> getAllProducts(PageRequestDTO request) {

        Store store = getCurrentStore();

        Pageable pageable = PageableUtil.create(
                request.getPage(),
                request.getSize(),
                request.getSortBy(),
                request.getDirection()
        );

        // Important: never use findAll(pageable) for a multi-tenant
        // product listing because it returns products from every store.
        Page<Product> products = productRepository.findByStoreId(
                store.getId(),
                pageable
        );

        Page<ProductDTO> productDTOs = products.map(productMapper::toDTO);

        return PageResponse.from(productDTOs);
    }

    // ---------------------------------------------------------
    // GET BY BARCODE
    // ---------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public ProductDTO getProductByBarcode(String barcode) {

        if (barcode == null || barcode.isBlank()) {
            throw new UserException("Barcode is required.");
        }

        Product product = productRepository.findByBarcode(barcode.trim())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found for barcode: " + barcode
                ));

        securityUtil.checkAuthority(product.getStore());

        return productMapper.toDTO(product);
    }

    // ---------------------------------------------------------
    // GET PRODUCTS BY STORE
    // ---------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductByStoreId(Long storeId) {

        Store store = getAuthorizedStore(storeId);

        return productRepository.findByStoreId(store.getId())
                .stream()
                .map(productMapper::toDTO)
                .toList();
    }

    // ---------------------------------------------------------
    // SEARCH
    // ---------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> searchBykeyword(Long storeId, String keyword) {

        Store store = getAuthorizedStore(storeId);

        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }

        return productRepository.searchByKeyword(
                        store.getId(),
                        keyword.trim()
                )
                .stream()
                .map(productMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional
    public ProductDTO activateProduct(Long id) {
        Product product = productRepository.findById(id).orElseThrow(
                () -> new RuntimeException("Product not found for id:" + id));

        securityUtil.checkAuthority(product);

        if(Boolean.TRUE.equals(product.getActive())){
            throw new IllegalStateException(
                    "Product is already active"
            );
        }

        product.setActive(true);

        Product savedProduct = productRepository.save(product);

        return productMapper.toDTO(savedProduct);
    }

    @Override
    @Transactional
    public ProductDTO deactivateProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Product not found" + id));

        securityUtil.checkAuthority(product);

        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new IllegalStateException(
                    "Product is already inactive"
            );
        }

        product.setActive(false);

        Product savedProduct = productRepository.save(product);

        return productMapper.toDTO(savedProduct);
    }

    // ---------------------------------------------------------
    // UPDATE
    // ---------------------------------------------------------

    @Override
    @Transactional
    public ProductDTO updateProduct(
            Long id,
            ProductUpdateRequestDTO requestDTO) {

        if (id == null) {
            throw new UserException("Product ID is required.");
        }

        if (requestDTO == null) {
            throw new UserException("Product update request is required.");
        }

        // 1. Find existing product
        Product product = findProduct(id);

        // 2. Check access to the product's store
        Store store = product.getStore();

        if (store == null) {
            throw new UserException("Product is not assigned to a store.");
        }

        securityUtil.checkAuthority(store);

        Long storeId = store.getId();

        // 3. Update name
        if (requestDTO.getName() != null) {
            if (requestDTO.getName().isBlank()) {
                throw new UserException("Product name cannot be blank.");
            }

            product.setName(requestDTO.getName().trim());
        }

        // 4. Update SKU
        if (requestDTO.getSku() != null) {
            String sku = requestDTO.getSku().trim();

            if (sku.isBlank()) {
                throw new UserException("SKU cannot be blank.");
            }

            validateSkuUnique(sku, storeId, id);
            product.setSku(sku);
        }

        // 5. Update barcode
        if (requestDTO.getBarcode() != null) {
            String barcode = requestDTO.getBarcode().trim();

            if (barcode.isBlank()) {
                throw new UserException("Barcode cannot be blank.");
            }

            validateBarcodeUnique(barcode, storeId, id);
            product.setBarcode(barcode);
        }

        // 6. Update normal fields
        applyIfPresent(requestDTO.getDescription(), product::setDescription);
        applyIfPresent(requestDTO.getSellingPrice(), product::setSellingPrice);
        applyIfPresent(requestDTO.getCostPrice(), product::setCostPrice);
        applyIfPresent(requestDTO.getMrp(), product::setMrp);
        applyIfPresent(requestDTO.getImage(), product::setImage);
        applyIfPresent(requestDTO.getBrand(), product::setBrand);
        applyIfPresent(
                requestDTO.getDefaultReorderLevel(),
                product::setDefaultReorderLevel
        );
        applyIfPresent(requestDTO.getActive(), product::setActive);
        applyIfPresent(requestDTO.getWeight(), product::setWeight);

        // 7. Update unit
        if (requestDTO.getUnit() != null) {
            if (requestDTO.getUnit().isBlank()) {
                throw new UserException("Unit cannot be blank.");
            }

            try {
                product.setUnit(
                        UnitType.valueOf(
                                requestDTO.getUnit().trim().toUpperCase()
                        )
                );
            } catch (IllegalArgumentException exception) {
                throw new UserException(
                        "Invalid unit type: " + requestDTO.getUnit()
                );
            }
        }

        // 8. Update category
        if (requestDTO.getCategoryId() != null) {
            Category category = resolveCategory(
                    requestDTO.getCategoryId(),
                    storeId
            );

            product.setCategory(category);
        }

        // 9. Update supplier
        if (requestDTO.getSupplierId() != null) {
            Supplier supplier = resolveSupplier(
                    requestDTO.getSupplierId(),
                    storeId
            );

            product.setSupplier(supplier);
        }

        // 10. Save
        Product updatedProduct = productRepository.save(product);

        // 11. Return response DTO
        return productMapper.toDTO(updatedProduct);
    }

    // ---------------------------------------------------------
    // DELETE (SOFT DELETE)
    // ---------------------------------------------------------

    @Override
    @Transactional
    public void deleteProduct(Long id) {

        Product product = findProduct(id);

        securityUtil.checkAuthority(product.getStore());

        // Preserve product history for orders and stock movements.
        product.setActive(false);

        productRepository.save(product);
    }

    // ---------------------------------------------------------
    // AUTHORIZATION
    // ---------------------------------------------------------

    private Store getCurrentStore() {

        User user = securityUtil.getCurrentUser();

        Store store  = user.getStore();

        if(store == null){
            throw new AccessDeniedException("Your account is not assigned to store");
        }

        securityUtil.checkAuthority(store);

        return store;
    }

    private Store getAuthorizedStore(Long storeId) {

        Store store = findStore(storeId);

        securityUtil.checkAuthority(store);

        return store;
    }



    // ---------------------------------------------------------
    // VALIDATION
    // ---------------------------------------------------------

    private void validateSkuUnique(
            String sku,
            Long storeId,
            Long excludeId
    ) {
        if (sku == null || sku.isBlank()) {
            return;
        }

        String normalizedSku = sku.trim();

        boolean exists = excludeId == null
                ? productRepository.existsByStoreIdAndSku(
                storeId,
                normalizedSku
        )
                : productRepository.existsByStoreIdAndSkuAndIdNot(
                storeId,
                normalizedSku,
                excludeId
        );

        if (exists) {
            throw new UserException(
                    "SKU already exists in this store: " + normalizedSku
            );
        }
    }

    private void validateBarcodeUnique(
            String barcode,
            Long storeId,
            Long excludeId
    ) {
        if (barcode == null || barcode.isBlank()) {
            return;
        }

        String normalizedBarcode = barcode.trim();

        boolean exists = excludeId == null
                ? productRepository.existsByStoreIdAndBarcode(
                storeId,
                normalizedBarcode
        )
                : productRepository.existsByStoreIdAndBarcodeAndIdNot(
                storeId,
                normalizedBarcode,
                excludeId
        );

        if (exists) {
            throw new UserException(
                    "Barcode already exists in this store: " + normalizedBarcode
            );
        }
    }

    // ---------------------------------------------------------
    // PRIVATE HELPERS
    // ---------------------------------------------------------

    private Product findProduct(Long id) {
        if (id == null) {
            throw new UserException("Product ID is required.");
        }
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + id
                ));
    }

    private Store findStore(Long storeId) {

        if(storeId == null){
            throw new UserException("Store ID is required");
        }
        return storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Store not found with id: " + storeId
                ));
    }


    private Category resolveCategory(Long categoryId, Long storeId) {

        if (categoryId == null) {
            return null;
        }

        return categoryRepository.findByIdAndStoreId(categoryId, storeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found in this store."
                ));
    }
    private Supplier resolveSupplier(Long supplierId, Long storeId) {

        if (supplierId == null) {
            return null;
        }

        return supplierRepository.findByIdAndStoreId(supplierId, storeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Supplier not found in this store."
                ));
    }

    private static <T> void applyIfPresent(
            T value,
            Consumer<T> setter
    ) {
        if (value != null) {
            setter.accept(value);
        }
    }
}