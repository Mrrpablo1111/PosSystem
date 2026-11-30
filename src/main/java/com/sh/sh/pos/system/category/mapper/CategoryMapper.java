package com.sh.sh.pos.system.category.mapper;

import com.sh.sh.pos.system.category.model.Category;
import com.sh.sh.pos.system.category.dto.CategoryDTO;

public class CategoryMapper {
	private CategoryMapper() {
	}
	public static CategoryDTO toDTO(Category category) {
		if (category == null) {
            return null;
        }
		return CategoryDTO.builder()
				.id(category.getId())
				.name(category.getName())
				.storeId(category.getStore() != null ? category.getStore().getId() : null)
				.build();
	}

}
