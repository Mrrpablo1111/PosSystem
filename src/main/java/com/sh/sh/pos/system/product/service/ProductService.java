package com.sh.sh.pos.system.product.service;


import java.util.List;

import com.sh.sh.pos.system.common.request.PageRequestDTO;
import com.sh.sh.pos.system.common.response.PageResponse;

import com.sh.sh.pos.system.product.dto.request.ProductUpdateRequestDTO;

import com.sh.sh.pos.system.product.dto.response.ProductDTO;
import com.sh.sh.pos.system.product.dto.response.ProductSummaryDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface ProductService {


	ProductDTO createProduct(ProductDTO productDTO);

	ProductDTO updateProduct(Long id, ProductUpdateRequestDTO requestDTO);

	ProductDTO getProductById(Long id);

	PageResponse<ProductDTO> getAllProducts(PageRequestDTO request);

	ProductDTO getProductByBarcode(String barcode);

	void deleteProduct(Long id);

	List<ProductDTO> getProductByStoreId(Long storeId);

	Page<ProductSummaryDTO> searchProducts(Long storeId, String keyword, Pageable pageable);


	ProductDTO activateProduct(Long id);
	ProductDTO deactivateProduct(Long id);
}