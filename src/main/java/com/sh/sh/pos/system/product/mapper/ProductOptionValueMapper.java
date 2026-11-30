package com.sh.sh.pos.system.product.mapper;

import com.sh.sh.pos.system.product.model.ProductOption;
import com.sh.sh.pos.system.product.model.ProductOptionValue;
import com.sh.sh.pos.system.product.dto.response.ProductOptionValueDTO;

public class ProductOptionValueMapper {
    private ProductOptionValueMapper() {}
    public static ProductOptionValueDTO toDTO(ProductOptionValue value) {

        ProductOptionValueDTO dto = new ProductOptionValueDTO();

        dto.setId(value.getId());
        dto.setValue(value.getValue());

        dto.setOptionId(
                value.getOption() != null
                        ? value.getOption().getId()
                        : null);

        return dto;
    }

    public static ProductOptionValue toEntity(
            ProductOptionValueDTO dto,
            ProductOption option) {

        ProductOptionValue value = new ProductOptionValue();

        value.setId(dto.getId());
        value.setValue(dto.getValue());
        value.setOption(option);

        return value;
    }
}
