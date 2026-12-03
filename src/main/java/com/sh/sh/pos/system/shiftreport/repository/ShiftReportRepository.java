package com.sh.sh.pos.system.shiftreport.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.branch.model.Branch;
import com.sh.sh.pos.system.shiftreport.model.ShiftReport;
import com.sh.sh.pos.system.user.model.User;

public interface ShiftReportRepository extends JpaRepository<ShiftReport, Long> {

	Optional<ShiftReport>
	findTopByCashierAndShiftEndIsNullOrderByShiftStartDesc(User cashier);

	boolean existsByCashierAndShiftEndIsNull(User cashier);

	List<ShiftReport> findByCashierOrderByShiftStartDesc(User cashier);

	List<ShiftReport> findByBranchIdOrderByShiftStartDesc(Long branchId);

	List<ShiftReport> findByBranch_Store_IdOrderByShiftStartDesc(Long storeId);

	List<ShiftReport>
	findByCashierAndShiftStartGreaterThanEqualAndShiftStartLessThanOrderByShiftStartDesc(
			User cashier,
			LocalDateTime from,
			LocalDateTime to
	);

}
