package com.sh.sh.pos.system.store.service;

import java.util.List;

import com.sh.sh.pos.system.domain.StoreStatus;
import com.sh.sh.pos.system.exception.ResourceNotFoundException;
import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.store.dto.StoreDTO;
import com.sh.sh.pos.system.user.dto.UserDTO;
import com.sh.sh.pos.system.employee.dto.request.CreateEmployeeRequest;
import com.sh.sh.pos.system.employee.dto.response.EmployeeResponse;

public interface StoreService {

	StoreDTO createStore(StoreDTO storeDTO, User user) throws UserException;

	StoreDTO getStoreById(Long id)
			throws ResourceNotFoundException, UserException;

	List<StoreDTO> getAllStores(StoreStatus status) throws UserException;

	StoreDTO getStoreByAdminId() throws UserException;

	StoreDTO updateStore(Long id, StoreDTO storeDTO)
			throws ResourceNotFoundException, UserException;

	void deactivateStore(Long id)
			throws UserException, ResourceNotFoundException;

	StoreDTO getStoreByEmployee() throws UserException;

	List<UserDTO> getEmployeesByStore(Long storeId) throws UserException;

	StoreDTO moderateStore(Long storeId, StoreStatus status)
			throws ResourceNotFoundException, UserException;

	EmployeeResponse addEmployee(
			Long storeId,
			CreateEmployeeRequest request
	);
}