package com.sh.sh.pos.system.product.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductVariantValueDTO {

    private Long optionValueId;

    private String optionName;

    private String value;
}
