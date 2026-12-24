package com.sh.sh.pos.system.user.mapper;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.sh.sh.pos.system.branch.mapper.BranchMapper;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.user.dto.UserDTO;
import org.mapstruct.*;

@Mapper(
		componentModel = "spring",
		unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface UserMapper {

	/**
	 * Convert User entity to UserDTO.
	 */
	@Mapping(target = "branchId", source = "branch.id")
	@Mapping(target = "storeId", source = "store.id")
	@Mapping(target = "branchName", source = "branch.name")
	@Mapping(target = "password", ignore = true)
//	@Mapping(target = "username", ignore = true)
	UserDTO toDTO(User user);

	/**
	 * Convert a list of users to DTOs.
	 */
	List<UserDTO> toDTOList(List<User> users);

	/**
	 * Convert a set of users to DTOs.
	 */
	Set<UserDTO> toDTOSet(Set<User> users);

	/**
	 * Convert UserDTO to User entity.
	 *
	 * Sensitive and relationship fields are intentionally ignored.
	 */
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "password", ignore = true)
	@Mapping(target = "store", ignore = true)
	@Mapping(target = "branch", ignore = true)
	@Mapping(target = "role", ignore = true)
	@Mapping(target = "verified", ignore = true)
	@Mapping(target = "createdAt", ignore = true)
	@Mapping(target = "updatedAt", ignore = true)
	User toEntity(UserDTO dto);

	/**
	 * Update existing User entity from DTO.
	 * Null properties do not overwrite existing values.
	 */
	@BeanMapping(
			nullValuePropertyMappingStrategy =
					NullValuePropertyMappingStrategy.IGNORE
	)
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "email", ignore = true)
	@Mapping(target = "password", ignore = true)
	@Mapping(target = "store", ignore = true)
	@Mapping(target = "branch", ignore = true)
	@Mapping(target = "role", ignore = true)
	@Mapping(target = "verified", ignore = true)
	@Mapping(target = "createdAt", ignore = true)
	@Mapping(target = "updatedAt", ignore = true)
	void updateEntity(
			UserDTO dto,
			@MappingTarget User user
	);
}