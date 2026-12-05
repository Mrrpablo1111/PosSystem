package com.sh.sh.pos.system.product.service;

import java.util.List;

import com.sh.sh.pos.system.common.request.PageRequestDTO;
import com.sh.sh.pos.system.common.response.PageResponse;
import com.sh.sh.pos.system.product.dto.request.ProductRequestDTO;
import com.sh.sh.pos.system.product.dto.request.ProductUpdateRequestDTO;
import com.sh.sh.pos.system.security.principal.UserPrincipal;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.product.dto.response.ProductDTO;

public interface ProductService {


	ProductDTO createProduct(ProductDTO productDTO);

	ProductDTO updateProduct(Long id, ProductUpdateRequestDTO requestDTO);

	ProductDTO getProductById(Long id);

	PageResponse<ProductDTO> getAllProducts(PageRequestDTO request);

	ProductDTO getProductByBarcode(String barcode);

	void deleteProduct(Long id);

	List<ProductDTO> getProductByStoreId(Long storeId);

	List<ProductDTO> searchBykeyword(Long storeId, String keyword);

	ProductDTO activateProduct(Long id);
	ProductDTO deactivateProduct(Long id);
}