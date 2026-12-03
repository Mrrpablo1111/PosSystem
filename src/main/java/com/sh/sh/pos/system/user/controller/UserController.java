package com.sh.sh.pos.system.user.controller;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.sh.sh.pos.system.exception.UserException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import com.sh.sh.pos.system.domain.UserRole;

import com.sh.sh.pos.system.user.mapper.UserMapper;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.user.dto.UserDTO;
import com.sh.sh.pos.system.user.dto.UpdateUserDto;
import com.sh.sh.pos.system.user.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

	private final UserService userService;
	private final UserMapper userMapper;

	/**
	 * Get the currently authenticated user's profile.
	 */
	@GetMapping("/profile")
	public ResponseEntity<UserDTO> getUserProfile() throws UserException {

		User currentUser = userService.getCurrentUser();

		return ResponseEntity.ok(userMapper.toDTO(currentUser));
	}

	/**
	 * Get customer list.
	 *
	 * Important: UserService must restrict this list
	 * to the current user's authorized store/branch.
	 */
	@GetMapping("/customers")
	public ResponseEntity<Set<UserDTO>> getCustomerList()
			throws UserException {

		Set<User> users = userService.getUserByRole(
				UserRole.ROLE_CUSTOMER
		);

		Set<UserDTO> response = users.stream()
				.map(userMapper::toDTO)
				.collect(Collectors.toSet());

		return ResponseEntity.ok(response);
	}

	/**
	 * Get cashier list.
	 *
	 * Important: UserService must restrict this list
	 * to the current user's authorized branch/store.
	 */
	@GetMapping("/cashiers")
	public ResponseEntity<Set<UserDTO>> getCashierList()
			throws UserException {

		Set<User> users = userService.getUserByRole(
				UserRole.ROLE_BRANCH_CASHIER
		);

		Set<UserDTO> response = users.stream()
				.map(userMapper::toDTO)
				.collect(Collectors.toSet());

		return ResponseEntity.ok(response);
	}

	/**
	 * Get users visible to the current user.
	 */
	@GetMapping
	public ResponseEntity<List<UserDTO>> getUsersList()
			throws UserException {

		List<User> users = userService.getAllUser();

		List<UserDTO> response = users.stream()
				.map(userMapper::toDTO)
				.toList();

		return ResponseEntity.ok(response);
	}

	/**
	 * Get a user by ID.
	 *
	 * UserService must verify that the requested user
	 * belongs to the current user's authorized scope.
	 */
	@GetMapping("/{userId}")
	public ResponseEntity<UserDTO> getUserById(
			@PathVariable Long userId
	) throws UserException {

		User user = userService.getUserById(userId);

		return ResponseEntity.ok(userMapper.toDTO(user));
	}

	/**
	 * Update the currently authenticated user's profile.
	 */
	@PatchMapping("/profile")
	public ResponseEntity<UserDTO> updateUserProfile(
			@Valid @RequestBody UpdateUserDto updateData
	) throws UserException {

		User currentUser = userService.getCurrentUser();

		User updatedUser = userService.updateUser(
				updateData,
				currentUser
		);

		return ResponseEntity.ok(userMapper.toDTO(updatedUser));
	}
}