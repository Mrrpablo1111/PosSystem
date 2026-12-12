package com.sh.sh.pos.system.product.dto.request;

import com.sh.sh.pos.system.product.dto.response.ProductVariantDTO;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;


@Getter
@Setter
@Builder
public class ProductVariantGenerationResultDTO {
    private int totalGenerated;

    private List<ProductVariantDTO> variants;
}
