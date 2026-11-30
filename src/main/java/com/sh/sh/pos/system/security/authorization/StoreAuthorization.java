package com.sh.sh.pos.system.security.authorization;

import com.sh.sh.pos.system.domain.UserRole;
import com.sh.sh.pos.system.exception.UserException;
import com.sh.sh.pos.system.security.permission.RolePermissions;
import com.sh.sh.pos.system.security.util.SecurityUtil;
import com.sh.sh.pos.system.store.model.Store;
import com.sh.sh.pos.system.user.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StoreAuthorization {
    private final SecurityUtil securityUtil;

    public User getCurrentUser() {
        return securityUtil.getCurrentUser();
    }

    public boolean isStoreOwner(Store store) {
        return isStoreOwner(getCurrentUser(), store);
    }


    public boolean isStoreOwner(User user, Store store) {
        return user != null
                && store != null
                && store.getStoreAdmin() != null
                && store.getStoreAdmin().getId().equals(user.getId());
    }

    // Check whether the user is a super admin
    public boolean isSuperAdmin(){
        return isSuperAdmin(getCurrentUser());
    }
    public boolean isSuperAdmin(User user) {
        return user != null && user.getRole() == UserRole.ROLE_ADMIN;
    }

    public void requirePermission(String permission){
        requirePermission(getCurrentUser(), permission);
    }

    public void requirePermission(User user, String permission) {
        if (user == null || user.getRole() == null) {
            throw new AccessDeniedException("Authentication required");
        }
        if (!RolePermissions.hasPermission(user.getRole(), permission)) {
            throw new AccessDeniedException("You do now have permission to perform this action");
        }
    }

    public void requiredStoreOwnerOrSuperAdmin(Store store){
        requireStoreOwnerOrSuperAdmin(getCurrentUser(), store);
    }
    public void requireStoreOwnerOrSuperAdmin(User user, Store store) {
        if (isSuperAdmin(user) || isStoreOwner(user, store)) {
            return;
        }

        throw new UserException(
                "You can only manage your own store"
        );
    }

    public void requireSuperAdmin(){
        requireSuperAdmin(getCurrentUser());
    }
    public void requireSuperAdmin(User user) {
        if (!isSuperAdmin(user)) {
            throw new UserException(
                    "Only the super admin can perform this action");
        }
    }
}
