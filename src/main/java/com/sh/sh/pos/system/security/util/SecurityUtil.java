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

        if(user.getId() == null){
            throw new AccessDeniedException("Authentication user has no valid ID");
        }
        if (user.getRole() == null) {
            throw new AccessDeniedException(
                    "User role is not assigned."
            );
        }

        return user;
    }




    // Get the current
    public Long getCurrentUserId(){
        return getCurrentUser().getId();
    }

    public UserRole getCurrentUserRole() {
        return getCurrentUser().getRole();
    }

    public boolean isSuperAdmin() {
        return getCurrentUserRole() == UserRole.ROLE_ADMIN;
    }

    public void checkAuthority(Store store) {
        if (store == null) {
            throw new AccessDeniedException("Store not found");
        }

        User user = getCurrentUser();

        switch (user.getRole()) {
            case ROLE_ADMIN:
                return;

            case ROLE_STORE_ADMIN, ROLE_BRANCH_ADMIN:
                requireStoreAdmin(store, user);
                return;

            case ROLE_STORE_MANAGER:
                requireStoreMembership(store, user);
                return;

            case ROLE_BRANCH_MANAGER:
                throw new AccessDeniedException(
                        "Branch Manager cannot access store-wide resources"
                );

            default:
                throw new AccessDeniedException(
                        "Your role is not permitted to access this store"
                );
        }
    }

    private void requireStoreAdmin(Store store,  User user){
        boolean isOwner = store.getStoreAdmin() != null && Objects.equals(store.getStoreAdmin().getId(), user.getId());

        if(!isOwner){
            throw new AccessDeniedException("You are not authorized to manage this store");
        }
    }

    private void requireStoreMembership(Store store, User user){
        boolean belongToStore = user.getStore() != null && Objects.equals(user.getStore().getId(), store.getId());

        if(!belongToStore){
            throw new AccessDeniedException("You are not authorized to access this store");
        }

    }

    public void checkAuthority(Branch branch) {
        if (branch == null) {
            throw new AccessDeniedException("Branch not found");
        }

        if(branch.getStore() == null){
            throw new AccessDeniedException("Branch is not assigned to this store");
        }

        User  user = getCurrentUser();
        switch (user.getRole()){
            case ROLE_STORE_ADMIN:
                requireStoreAdmin(branch.getStore(), user);
                return;

            case ROLE_STORE_MANAGER:
                requireStoreMembership(branch.getStore(), user);
                return;

            case ROLE_BRANCH_MANAGER:

                boolean isAssignedManager =
                        branch.getManager() != null &&
                                Objects.equals(
                                        branch.getManager().getId(),
                                        user.getId()
                                );

                if (!isAssignedManager) {
                    throw new AccessDeniedException(
                            "You are not authorized to access this branch"
                    );
                }

                return;

            default:
                throw new AccessDeniedException(
                        "Your role is not permitted to access this branch"
                );
        }
    }

    public void checkAuthority(Inventory inventory) {
        if (inventory == null) {
            throw new AccessDeniedException(
                    "Inventory is not available"
            );
        }

        if (inventory.getBranch() == null) {
            throw new AccessDeniedException(
                    "Inventory is not assigned to a branch"
            );
        }

        checkAuthority(inventory.getBranch());
    }

    public void checkAuthority(Product product) {
        if (product == null) {
            throw new AccessDeniedException("Product not found");
        }
        Store store = product.getStore();
        if (store == null) {
            throw new AccessDeniedException(
                    "Product is not assigned to a store."
            );
        }
        checkAuthority(product.getStore());

    }
}