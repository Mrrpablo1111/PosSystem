
package com.sh.sh.pos.system.user.mapper;

import java.util.List;
import java.util.Set;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.sh.sh.pos.system.user.dto.UserDTO;
import com.sh.sh.pos.system.user.dto.UpdateUserDto;
import com.sh.sh.pos.system.user.model.User;

@Mapper(
		componentModel = "spring",
		unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface UserMapper {

	// Entity -> Response DTO

	@Mapping(target = "branchId", source = "branch.id")
	@Mapping(target = "storeId", source = "store.id")
	@Mapping(target = "branchName", source = "branch.name")
	@Mapping(source = "approvedBy.id", target = "approvedById")
	@Mapping(source = "approvedAt", target = "approvedAt")
	@Mapping(source = "rejectedBy.id", target = "rejectedById")
	@Mapping(source = "rejectedAt", target = "rejectedAt")
	@Mapping(source = "rejectionReason", target = "rejectionReason")
	UserDTO toDTO(User user);

	List<UserDTO> toDTOList(List<User> users);

	Set<UserDTO> toDTOSet(Set<User> users);


	// Update user profile only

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

	// Account verification fields
	@Mapping(target = "accountStatus", ignore = true)
	@Mapping(target = "emailVerified", ignore = true)
	@Mapping(target = "verifiedBy", ignore = true)
	@Mapping(target = "verifiedAt", ignore = true)

	// Employee approval fields
	@Mapping(target = "approvalStatus", ignore = true)
	@Mapping(target = "approvedBy", ignore = true)
	@Mapping(target = "approvedAt", ignore = true)
	@Mapping(target = "rejectedBy", ignore = true)
	@Mapping(target = "rejectedAt", ignore = true)
	@Mapping(target = "rejectionReason", ignore = true)

	// System-managed fields
	@Mapping(target = "lastLogin", ignore = true)
	@Mapping(target = "createdAt", ignore = true)
	@Mapping(target = "updatedAt", ignore = true)

	void updateProfile(
			UpdateUserDto dto,
			@MappingTarget User user
	);
}
