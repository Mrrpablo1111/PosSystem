package com.sh.sh.pos.system.product.controller;

import java.util.List;

import com.sh.sh.pos.system.product.dto.request.ProductUpdateRequestDTO;
import com.sh.sh.pos.system.product.dto.response.ProductSummaryDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


import com.sh.sh.pos.system.product.dto.response.ProductDTO;
import com.sh.sh.pos.system.product.service.ProductService;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/products")
public class ProductController {

	private final ProductService productService;

	// ---------------------------------------------------------
	// CREATE PRODUCT
	// ---------------------------------------------------------

	@PostMapping
	@PreAuthorize("hasAnyRole('STORE_ADMIN', 'STORE_MANAGER')")
	public ResponseEntity<ProductDTO> createProduct(
			@Valid @RequestBody ProductDTO productDTO) {

		ProductDTO createdProduct =
				productService.createProduct(productDTO);

		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(createdProduct);
	}

	// ---------------------------------------------------------
	// GET PRODUCT BY ID
	// ---------------------------------------------------------

	@GetMapping("/{id}")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<ProductDTO> getProductById(
			@PathVariable Long id) {

		return ResponseEntity.ok(
				productService.getProductById(id)
		);
	}

	// ---------------------------------------------------------
	// GET ALL PRODUCTS BY STORE
	// ---------------------------------------------------------

	@GetMapping("/store/{storeId}")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<List<ProductDTO>> getProductsByStoreId(
			@PathVariable Long storeId) {

		return ResponseEntity.ok(
				productService.getProductByStoreId(storeId)
		);
	}

	// ---------------------------------------------------------
	// SEARCH PRODUCTS
	// ---------------------------------------------------------

	@GetMapping("/search")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<Page<ProductSummaryDTO>> searchProducts(
			@RequestParam Long storeId,
			@RequestParam String keyword,
			@PageableDefault(
					size = 20,
					sort = "name",
					direction = Sort.Direction.ASC
			) Pageable pageable
	) {
		return ResponseEntity.ok(
				productService.searchProducts(storeId, keyword, pageable)
		);
	}

	// ---------------------------------------------------------
	// GET PRODUCT BY BARCODE
	// ---------------------------------------------------------

	@GetMapping("/barcode/{barcode}")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<ProductDTO> getProductByBarcode(
			@PathVariable String barcode) {

		return ResponseEntity.ok(
				productService.getProductByBarcode(barcode)
		);
	}

	// ---------------------------------------------------------
	// UPDATE PRODUCT
	// ---------------------------------------------------------

	@PatchMapping("/{id}")
	@PreAuthorize("hasAnyRole('STORE_ADMIN', 'STORE_MANAGER')")
	public ResponseEntity<ProductDTO> updateProduct(
			@PathVariable Long id,
			@Valid @RequestBody ProductUpdateRequestDTO requestDTO) {

		ProductDTO updatedProduct =
				productService.updateProduct(id, requestDTO);

		return ResponseEntity.ok(updatedProduct);
	}

	// ---------------------------------------------------------
	// DELETE PRODUCT
	// ---------------------------------------------------------

	@DeleteMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMIN','STORE_ADMIN', 'STORE_MANAGER')")
	public ResponseEntity<Void> deleteProduct(
			@PathVariable Long id) {

		productService.deleteProduct(id);

		return ResponseEntity.noContent().build();
	}

	@PatchMapping("/{id}/activate")
	@PreAuthorize("hasAnyRole('STORE_ADMIN', 'STORE_MANAGER')")
	public ResponseEntity<ProductDTO> activateProduct(
			@PathVariable Long id) {

		return ResponseEntity.ok(
				productService.activateProduct(id)
		);
	}

	@PatchMapping("/{id}/deactivate")
	@PreAuthorize("hasAnyRole('STORE_ADMIN', 'STORE_MANAGER')")
	public ResponseEntity<ProductDTO> deactivateProduct(
			@PathVariable Long id) {

		return ResponseEntity.ok(
				productService.deactivateProduct(id)
		);
	}
}