
package com.sh.sh.pos.system.subscription.mapper;

import java.util.List;

import com.sh.sh.pos.system.subscription.dto.request.CreateSubscriptionPlanRequest;
import com.sh.sh.pos.system.subscription.dto.request.UpdateSubscriptionPlanRequest;
import org.mapstruct.Mapper;

import com.sh.sh.pos.system.subscription.dto.response.SubscriptionPlanResponse;
import com.sh.sh.pos.system.subscription.model.SubscriptionPlan;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface SubscriptionPlanMapper {

    SubscriptionPlanResponse toResponse(SubscriptionPlan plan);

    List<SubscriptionPlanResponse> toResponseList(
            List<SubscriptionPlan> plans
    );

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "isActive", constant = "true")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    SubscriptionPlan toEntity(CreateSubscriptionPlanRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "code", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(
            UpdateSubscriptionPlanRequest request,
            @MappingTarget SubscriptionPlan plan
    );
}
