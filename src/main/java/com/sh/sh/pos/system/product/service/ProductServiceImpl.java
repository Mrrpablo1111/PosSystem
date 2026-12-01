package com.sh.sh.pos.system.product.service;

import java.util.List;
import java.util.function.Consumer;

import com.sh.sh.pos.system.common.request.PageRequestDTO;
import com.sh.sh.pos.system.common.response.PageResponse;
import com.sh.sh.pos.system.common.util.PageableUtil;
import com.sh.sh.pos.system.security.principal.UserPrincipal;
import com.sh.sh.pos.system.security.util.SecurityUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sh.sh.pos.system.domain.UnitType;
import com.sh.sh.pos.system.domain.UserRole;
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

        if (productDTO.getStoreId() == null) {
            throw new UserException("Store ID is required.");
        }

        // Load the store and verify that the current user can access it.
        Store store = getAuthorizedStore(productDTO.getStoreId());

        validateSkuUnique(productDTO.getSku(), null);
        validateBarcodeUnique(productDTO.getBarcode(), null);

        Category category = resolveCategory(productDTO.getCategoryId());
        Supplier supplier = resolveSupplier(productDTO.getSupplierId());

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
        checkAuthority(product.getStore());

        return productMapper.toDTO(product);
    }

    // ---------------------------------------------------------
    // GET ALL PRODUCTS
    // ---------------------------------------------------------

    @Override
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
    public ProductDTO getProductByBarcode(String barcode) {

        if (barcode == null || barcode.isBlank()) {
            throw new UserException("Barcode is required.");
        }

        Product product = productRepository.findByBarcode(barcode.trim())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found for barcode: " + barcode
                ));

        checkAuthority(product.getStore());

        return productMapper.toDTO(product);
    }

    // ---------------------------------------------------------
    // GET PRODUCTS BY STORE
    // ---------------------------------------------------------

    @Override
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

    // ---------------------------------------------------------
    // UPDATE
    // ---------------------------------------------------------

    @Override
    @Transactional
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {

        Product product = findProduct(id);

        // Verify access to the product's existing store.
        checkAuthority(product.getStore());

        // Do not allow an update to move a product to another store.
        if (productDTO.getStoreId() != null
                && !productDTO.getStoreId().equals(product.getStore().getId())) {
            throw new AccessDeniedException(
                    "You cannot move a product to another store."
            );
        }

        // Validate only when the client submits a value.
        if (productDTO.getSku() != null) {
            validateSkuUnique(productDTO.getSku(), id);
        }

        if (productDTO.getBarcode() != null) {
            validateBarcodeUnique(productDTO.getBarcode(), id);
        }

        // Null means: keep the existing value.
        applyIfPresent(productDTO.getName(), product::setName);
        applyIfPresent(productDTO.getDescription(), product::setDescription);
        applyIfPresent(productDTO.getSku(), product::setSku);
        applyIfPresent(productDTO.getBarcode(), product::setBarcode);
        applyIfPresent(productDTO.getImage(), product::setImage);
        applyIfPresent(productDTO.getMrp(), product::setMrp);
        applyIfPresent(productDTO.getSellingPrice(), product::setSellingPrice);
        applyIfPresent(productDTO.getCostPrice(), product::setCostPrice);
        applyIfPresent(productDTO.getBrand(), product::setBrand);
        applyIfPresent(
                productDTO.getDefaultReorderLevel(),
                product::setDefaultReorderLevel
        );
        applyIfPresent(productDTO.getActive(), product::setActive);
        applyIfPresent(productDTO.getWeight(), product::setWeight);

        // Convert the submitted unit to the entity enum.
        if (productDTO.getUnit() != null
                && !productDTO.getUnit().isBlank()) {

            try {
                product.setUnit(
                        UnitType.valueOf(
                                productDTO.getUnit().trim().toUpperCase()
                        )
                );
            } catch (IllegalArgumentException exception) {
                throw new UserException(
                        "Invalid unit type: " + productDTO.getUnit()
                                + ". Valid values: "
                                + java.util.Arrays.toString(UnitType.values())
                );
            }
        }

        // Update relationships only when IDs are provided.
        if (productDTO.getCategoryId() != null) {
            product.setCategory(
                    findCategory(productDTO.getCategoryId())
            );
        }

        if (productDTO.getSupplierId() != null) {
            product.setSupplier(
                    resolveSupplier(productDTO.getSupplierId())
            );
        }

        Product updatedProduct = productRepository.save(product);

        return productMapper.toDTO(updatedProduct);
    }

    // ---------------------------------------------------------
    // DELETE (SOFT DELETE)
    // ---------------------------------------------------------

    @Override
    @Transactional
    public void deleteProduct(Long id) {

        Product product = findProduct(id);

        checkAuthority(product.getStore());

        // Preserve product history for orders and stock movements.
        product.setActive(false);

        productRepository.save(product);
    }

    // ---------------------------------------------------------
    // AUTHORIZATION
    // ---------------------------------------------------------

    private User getCurrentUser() {
        return securityUtil.getCurrentUser();
    }

    private Store getCurrentStore() {

        User user = getCurrentUser();

        if (user.getStore() == null) {
            throw new AccessDeniedException(
                    "Your account is not assigned to a store."
            );
        }

        return user.getStore();
    }

    private Store getAuthorizedStore(Long storeId) {

        Store store = findStore(storeId);

        checkAuthority(store);

        return store;
    }

    private void checkAuthority(Store store) {

        User user = getCurrentUser();

        boolean isStoreAdmin =
                user.getRole() == UserRole.ROLE_STORE_ADMIN
                        && store.getStoreAdmin() != null
                        && store.getStoreAdmin().getId().equals(user.getId());

        boolean isStoreManager =
                user.getRole() == UserRole.ROLE_STORE_MANAGER
                        && user.getStore() != null
                        && user.getStore().getId().equals(store.getId());

        if (!isStoreAdmin && !isStoreManager) {
            throw new AccessDeniedException(
                    "You are not authorized to access this store."
            );
        }
    }

    // ---------------------------------------------------------
    // VALIDATION
    // ---------------------------------------------------------

    private void validateSkuUnique(String sku, Long excludeId) {

        if (sku == null || sku.isBlank()) {
            return;
        }

        boolean exists = excludeId == null
                ? productRepository.existsBySku(sku)
                : productRepository.existsBySkuAndIdNot(sku, excludeId);

        if (exists) {
            throw new UserException("SKU already exists: " + sku);
        }
    }

    private void validateBarcodeUnique(String barcode, Long excludeId) {

        if (barcode == null || barcode.isBlank()) {
            return;
        }

        boolean exists = excludeId == null
                ? productRepository.existsByBarcode(barcode)
                : productRepository.existsByBarcodeAndIdNot(
                barcode,
                excludeId
        );

        if (exists) {
            throw new UserException("Barcode already exists: " + barcode);
        }
    }

    // ---------------------------------------------------------
    // PRIVATE HELPERS
    // ---------------------------------------------------------

    private Product findProduct(Long id) {

        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + id
                ));
    }

    private Store findStore(Long storeId) {

        return storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Store not found with id: " + storeId
                ));
    }

    private Category findCategory(Long categoryId) {

        if (categoryId == null) {
            return null;
        }

        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with id: " + categoryId
                ));
    }

    private Category resolveCategory(Long categoryId) {
        return findCategory(categoryId);
    }

    private Supplier resolveSupplier(Long supplierId) {

        if (supplierId == null) {
            return null;
        }

        return supplierRepository.findById(supplierId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Supplier not found with id: " + supplierId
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