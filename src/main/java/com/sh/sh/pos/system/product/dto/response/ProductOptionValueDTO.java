package com.sh.sh.pos.system.product.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductOptionValueDTO {
    private Long id;

    private Long optionId;

    private String value;

}
