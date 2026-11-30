package com.sh.sh.pos.system.product.mapper;

import com.sh.sh.pos.system.product.model.ProductOptionValue;
import com.sh.sh.pos.system.product.model.ProductVariantValue;
import com.sh.sh.pos.system.product.dto.response.ProductVariantValueDTO;

public class ProductVariantValueMapper {
        private ProductVariantValueMapper() {
        }

        public static ProductVariantValueDTO toDTO(ProductVariantValue value) {

                ProductVariantValueDTO dto = new ProductVariantValueDTO();

                dto.setId(value.getId());

                dto.setOptionValueId(
                                value.getOptionValue().getId());

                dto.setOptionName(
                                value.getOptionValue()
                                                .getOption()
                                                .getName());

                dto.setValue(
                                value.getOptionValue()
                                                .getValue());

                return dto;
        }

        public static ProductVariantValue toEntity(
                        ProductOptionValue optionValue) {

                ProductVariantValue value = new ProductVariantValue();

                value.setOptionValue(optionValue);

                return value;
        }
}
