package com.sh.sh.pos.system.shiftreport.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.shiftreport.dto.request.StartShiftRequest;
import com.sh.sh.pos.system.shiftreport.dto.response.ShiftReportDTO;
import com.sh.sh.pos.system.shiftreport.model.ShiftReport;

public interface ShiftReportService {


	ShiftReportDTO startShift(StartShiftRequest request);

	ShiftReportDTO endShift(BigDecimal closingCash);

	ShiftReportDTO getCurrentShiftProgress();

	ShiftReportDTO getShiftReportById(Long id);

	ShiftReportDTO getShiftReportByCashierAndDate(
			Long cashierId,
			LocalDate date
	);

	List<ShiftReportDTO> getShiftReportsByCashier(Long cashierId);

	List<ShiftReportDTO> getShiftReportsByBranch(Long branchId);

}
