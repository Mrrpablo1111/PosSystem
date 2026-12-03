package com.sh.sh.pos.system.category.repository;

import java.util.List;
import java.util.Optional;

import com.sh.sh.pos.system.supplier.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.category.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
	List<Category> findByStoreId(long storyId);
	Optional<Category> findByIdAndStoreId(Long id, Long storeId);
}
