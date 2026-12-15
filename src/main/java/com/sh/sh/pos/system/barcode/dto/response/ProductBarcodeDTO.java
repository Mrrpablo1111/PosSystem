package com.sh.sh.pos.system.barcode.dto.response;

import lombok.Data;

@Data
public class ProductBarcodeDTO {

    private Long id;

    private Long productId;
    private String productName;

    private Long variantId;
    private String variantName;


    private String barcode;
    private String source;
    private String note;

    private Boolean primary;
    private Boolean active;
}
