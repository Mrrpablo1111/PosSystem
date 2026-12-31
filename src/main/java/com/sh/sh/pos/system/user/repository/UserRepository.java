package com.sh.sh.pos.system.user.repository;

import com.sh.sh.pos.system.domain.AccountStatus;
import com.sh.sh.pos.system.domain.UserRole;
import com.sh.sh.pos.system.branch.model.Branch;
import com.sh.sh.pos.system.store.model.Store;
import com.sh.sh.pos.system.user.model.User;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    Optional<User> findByPhone(String phone);
    boolean existsByPhone(String phone);
    
    Set<User> findByRole(UserRole role);
    List<User> findByStoreId(Long storeId);
    List<User> findByBranchId(Long branchId);

    List<User> findByStoreAndRoleIn(Store store, List<UserRole> roles);
    List<User> findByBranchAndRoleIn(Branch branch, List<UserRole> roles);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u WHERE u.id = :id")
    Optional<User> findByIdForUpdate(@Param("id") Long id);

    @Query("""
    SELECT COUNT(u)
    FROM User u
    WHERE u.store.id = :storeId
      AND u.role IN :roles
      AND u.accountStatus NOT IN :excludedStatuses
""")
    long countEmployeesByStoreId(
            @Param("storeId") Long storeId,
            @Param("roles") List<UserRole> roles,
            @Param("excludedStatuses") List<AccountStatus> excludedStatuses
    );
   
}
