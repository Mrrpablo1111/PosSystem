
package com.sh.sh.pos.system.subscription.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sh.sh.pos.system.subscription.model.SubscriptionPlan;

@Repository
public interface SubscriptionPlanRepository
        extends JpaRepository<SubscriptionPlan, Long> {

    Optional<SubscriptionPlan> findByCode(String code);

    Optional<SubscriptionPlan> findByCodeAndIsActiveTrue(String code);

    List<SubscriptionPlan> findAllByIsActiveTrueOrderByPriceAsc();

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, Long id);
}
