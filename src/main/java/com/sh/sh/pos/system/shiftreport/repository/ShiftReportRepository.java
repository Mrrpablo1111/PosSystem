package com.sh.sh.pos.system.shiftreport.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sh.sh.pos.system.branch.model.Branch;
import com.sh.sh.pos.system.shiftreport.model.ShiftReport;
import com.sh.sh.pos.system.user.model.User;

public interface ShiftReportRepository extends JpaRepository<ShiftReport, Long> {
	
	List<ShiftReport> findByCashier(User cashier);
	
	List<ShiftReport> findByBranch(Branch branch);
	
	Optional<ShiftReport> findTopByCashierAndShiftEndIsNullOrderByShiftStartDesc(User cashier);
	
	Optional<ShiftReport> findByCashierAndShiftStartBetween(User cashier, LocalDateTime start, LocalDateTime end);

}
