package com.sh.sh.pos.system.shiftreport.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.sh.sh.pos.system.shiftreport.dto.request.EndShiftRequest;
import com.sh.sh.pos.system.shiftreport.dto.request.StartShiftRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.shiftreport.mapper.ShiftReportMapper;
import com.sh.sh.pos.system.shiftreport.model.ShiftReport;
import com.sh.sh.pos.system.shiftreport.dto.response.ShiftReportDTO;
import com.sh.sh.pos.system.shiftreport.service.ShiftReportService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/shift-reports")
@RequiredArgsConstructor
public class ShiftReportController {

	private final ShiftReportService shiftReportService;

	@PostMapping("/start")
	public ResponseEntity<ShiftReportDTO> startShift(
			@Valid @RequestBody StartShiftRequest request
	) {
		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(shiftReportService.startShift(request));
	}

	@PatchMapping("/end")
	public ResponseEntity<ShiftReportDTO> endShift(
			@Valid @RequestBody EndShiftRequest request
	) {
		return ResponseEntity.ok(
				shiftReportService.endShift(request.getClosingCash())
		);
	}

	@GetMapping("/current")
	public ResponseEntity<ShiftReportDTO> getCurrentShiftProgress() {
		return ResponseEntity.ok(
				shiftReportService.getCurrentShiftProgress()
		);
	}

	@GetMapping("/{id}")
	public ResponseEntity<ShiftReportDTO> getById(
			@PathVariable Long id
	) {
		return ResponseEntity.ok(
				shiftReportService.getShiftReportById(id)
		);
	}

	@GetMapping("/cashier/{cashierId}")
	public ResponseEntity<List<ShiftReportDTO>> getByCashier(
			@PathVariable Long cashierId
	) {
		return ResponseEntity.ok(
				shiftReportService.getShiftReportsByCashier(cashierId)
		);
	}

	@GetMapping("/branch/{branchId}")
	public ResponseEntity<List<ShiftReportDTO>> getByBranch(
			@PathVariable Long branchId
	) {
		return ResponseEntity.ok(
				shiftReportService.getShiftReportsByBranch(branchId)
		);
	}

	@GetMapping("/cashier/{cashierId}/by-date")
	public ResponseEntity<ShiftReportDTO> getByCashierAndDate(
			@PathVariable Long cashierId,
			@RequestParam
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
			LocalDate date
	) {
		return ResponseEntity.ok(
				shiftReportService.getShiftReportByCashierAndDate(
						cashierId,
						date
				)
		);
	}

}
