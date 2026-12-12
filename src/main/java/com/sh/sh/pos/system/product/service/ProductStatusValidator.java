package com.sh.sh.pos.system.product.service;

import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.product.model.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductStatusValidator {
    public void requireActive(Product product) {
        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new UserException(
                    "Cannot modify this product because it is inactive. Please activate it first."
            );
        }
    }
}
