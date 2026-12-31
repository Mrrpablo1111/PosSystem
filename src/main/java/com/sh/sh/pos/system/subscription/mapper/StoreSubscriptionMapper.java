
package com.sh.sh.pos.system.subscription.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.sh.sh.pos.system.subscription.dto.response.CurrentSubscriptionResponse;
import com.sh.sh.pos.system.subscription.model.StoreSubscription;

@Mapper(componentModel = "spring")
public interface StoreSubscriptionMapper {

    @Mapping(target = "storeId", source = "store.id")
    @Mapping(target = "planId", source = "subscriptionPlan.id")
    @Mapping(target = "planName", source = "subscriptionPlan.name")
    @Mapping(target = "planCode", source = "subscriptionPlan.code")
    CurrentSubscriptionResponse toCurrentResponse(
            StoreSubscription subscription
    );
}
