package com.sh.sh.pos.system.branch.mapper;


import com.sh.sh.pos.system.branch.dto.BranchDTO;
import com.sh.sh.pos.system.branch.model.Branch;
import com.sh.sh.pos.system.user.mapper.UserMapper;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
		uses = UserMapper.class
)
public interface BranchMapper {

	//Entity to Response
	@Mapping(target = "storeId", source = "store.id")
	@Mapping(target = "managerId", source = "manager.id")
	@Mapping(target = "manager", source = "manager")
	BranchDTO toDTO(Branch branch);

	//Request DTO -> entity

	@Mapping(target = "id", ignore = true)
	@Mapping(target = "store", ignore = true)
	@Mapping(target = "manager", ignore = true)
	@Mapping(target = "status", ignore = true)
	@Mapping(target = "createdAt", ignore = true)
	@Mapping(target = "updatedAt", ignore = true)
	Branch toEntity(BranchDTO branchDTO);

	// Update existing entity
	@BeanMapping(
			nullValuePropertyMappingStrategy =
					NullValuePropertyMappingStrategy.IGNORE
	)
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "store", ignore = true)
	@Mapping(target = "manager", ignore = true)
	@Mapping(target = "status", ignore = true)
	@Mapping(target = "createdAt", ignore = true)
	@Mapping(target = "updatedAt", ignore = true)
	void updateEntityFromDTO(
			BranchDTO branchDTO,
			@MappingTarget Branch branch
	);


}
