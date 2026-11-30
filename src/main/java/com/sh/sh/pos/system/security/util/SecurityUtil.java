package com.sh.sh.pos.system.security.util;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import com.sh.sh.pos.system.domain.UserRole;
import com.sh.sh.pos.system.branch.model.Branch;
import com.sh.sh.pos.system.inventory.model.Inventory;
import com.sh.sh.pos.system.product.model.Product;
import com.sh.sh.pos.system.store.model.Store;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.user.service.UserService;

import lombok.RequiredArgsConstructor;

import java.util.Objects;

@Component
@RequiredArgsConstructor
public class SecurityUtil {

    private final UserService userService;

    //Get the currently authenticated user.
    public User getCurrentUser(){
        User user  = userService.getCurrentUser();
        if(user == null){
            throw new AccessDeniedException("User is not authenticated");
        }
        return user;
    }


    // Get the current
    public Long getCurrentUserId(){
        return getCurrentUser().getId();
    }


    public void checkAuthority(Store store) {
        if (store == null) {
            throw new AccessDeniedException("Store not found");
        }

        User user = getCurrentUser();

        UserRole role = user.getRole();

        if (role == UserRole.ROLE_STORE_ADMIN) {

            boolean isStoreAdmin =
                    store.getStoreAdmin() != null &&
                            Objects.equals(
                                    store.getStoreAdmin().getId(),
                                    user.getId()
                            );

            if (!isStoreAdmin) {
                throw new AccessDeniedException(
                        "You are not authorized to manage this store"
                );
            }

            return;
        }

        if (role == UserRole.ROLE_STORE_MANAGER ||
                role == UserRole.ROLE_BRANCH_MANAGER) {

            boolean belongsToStore =
                    user.getStore() != null &&
                            Objects.equals(
                                    user.getStore().getId(),
                                    store.getId()
                            );

            if (!belongsToStore) {
                throw new AccessDeniedException(
                        "You are not authorized to access this store"
                );
            }

            return;
        }

        throw new AccessDeniedException(
                "Your role is not permitted to perform this action"
        );
    }

    public void checkAuthority(Branch branch) {
        if (branch == null) {
            throw new AccessDeniedException("Branch not found");
        }

        checkAuthority(branch.getStore());
    }

    public void checkAuthority(Inventory inventory) {
        if (inventory == null) {
            throw new AccessDeniedException("Inventory not found");
        }

        checkAuthority(inventory.getBranch());
    }

    public void checkAuthority(Product product) {
        if (product == null) {
            throw new AccessDeniedException("Product not found");
        }

        checkAuthority(product.getStore());

    }
}