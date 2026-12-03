package com.sh.sh.pos.system.refund.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.refund.model.Refund;
import com.sh.sh.pos.system.user.model.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RefundRepository extends JpaRepository<Refund, Long> {

	List<Refund> findByCashierAndCreatedAtBetween(
			User cashier,
			LocalDateTime start,
			LocalDateTime end
	);

	List<Refund> findByCashierId(Long cashierId);

	List<Refund> findByCashierIdAndCreatedAtBetween(
			Long cashierId,
			LocalDateTime start,
			LocalDateTime end
	);

	List<Refund> findByShiftReportId(Long shiftReportId);

	List<Refund> findByBranchId(Long branchId);

	List<Refund> findByBranchIdAndCashierIdAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(
			Long branchId,
			Long cashierId,
			LocalDateTime from,
			LocalDateTime to
	);

	// Refunds processed by this cashier during this shift.
	@Query("""
        SELECT r
        FROM Refund r
        WHERE r.branch.id = :branchId
          AND r.cashier.id = :cashierId
          AND r.createdAt >= :from
          AND r.createdAt < :to
        ORDER BY r.createdAt DESC
        """)
	List<Refund> findRefundsForShift(
			@Param("branchId") Long branchId,
			@Param("cashierId") Long cashierId,
			@Param("from") LocalDateTime from,
			@Param("to") LocalDateTime to
	);

}
