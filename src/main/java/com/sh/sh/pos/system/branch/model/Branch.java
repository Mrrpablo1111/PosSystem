package com.sh.sh.pos.system.branch.model;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.sh.sh.pos.system.domain.BranchStatus;
import com.sh.sh.pos.system.domain.BranchType;
import com.sh.sh.pos.system.store.model.Store;
import com.sh.sh.pos.system.user.model.User;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(
		name = "branches",
		uniqueConstraints = {
			@UniqueConstraint(
				name = "uk_branch_store_name",
				columnNames = {"store_id", "name"}
		)
},
	indexes = {
		@Index(name = "idx_branch_store_id", columnList = "store_id"),
			@Index(name = "idx_branch_manager_id", columnList = "manager_id")
	}
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class Branch {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 150)
	private String name;

	@Column(length = 250)
	private String address;

	@Column(length = 30)
	private String phone;

	@Column(length = 150)
	private String email;

	@ElementCollection
	@CollectionTable(
			name = "branch_working_days",
			joinColumns = @JoinColumn(name = "branch_id")
	)
	@OrderColumn(name = "day_order")
	@Column(name = "working_day", nullable = false)
	@Enumerated(EnumType.STRING)
	private Set<DayOfWeek> workingDays;

	private LocalTime openTime;

	private LocalTime closeTime;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	@Builder.Default
	private BranchStatus status = BranchStatus.ACTIVE;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	@Builder.Default
	private BranchType branchType = BranchType.STORE;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "store_id", nullable = false)
	private Store store;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "manager_id", unique = true)
	@JsonIgnore
	private User manager;

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(nullable = false)
	private LocalDateTime updatedAt;

	@PrePersist
	protected void onCreated() {
		LocalDateTime now = LocalDateTime.now();
		createdAt = now;
		updatedAt = now;
	}

	@PreUpdate
	protected void onUpdated() {

		updatedAt = LocalDateTime.now();
	}

}
