
package com.sh.sh.pos.system.employee.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.sh.sh.pos.system.employee.dto.response.EmployeeResponse;
import com.sh.sh.pos.system.user.model.User;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface EmployeeMapper {

    @Mapping(target = "storeId", source = "store.id")
    @Mapping(target = "storeName", source = "store.brand")
    @Mapping(target = "branchId", source = "branch.id")
    @Mapping(target = "branchName", source = "branch.name")
    @Mapping(target = "approvedById", source = "approvedBy.id")
    @Mapping(target = "approvedByName", source = "approvedBy.fullName")
    @Mapping(target = "rejectedById", source = "rejectedBy.id")
    @Mapping(target = "rejectedByName", source = "rejectedBy.fullName")

    EmployeeResponse toResponse(User user);

    List<EmployeeResponse> toResponseList(List<User> users);
}
