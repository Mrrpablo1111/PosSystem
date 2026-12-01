package com.sh.sh.pos.system.branch.dto;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import com.sh.sh.pos.system.domain.BranchStatus;
import com.sh.sh.pos.system.domain.BranchType;
import com.sh.sh.pos.system.user.dto.UserDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class BranchDTO {

	private Long id;
	private String name;
	private String address;
	private String phone;
	private String email;
	private List<String> workingDays;
	private LocalTime openTime;
	private LocalTime closeTime;
	private BranchType branchType;
	private BranchStatus status;
	private Long storeId;
	private Long managerId;
	private UserDTO  manager;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;


//	public BranchDTO(Long id, String name, String address){
//		this.id = id;
//		this.name = name;
//		this.address = address;
//	}
}
