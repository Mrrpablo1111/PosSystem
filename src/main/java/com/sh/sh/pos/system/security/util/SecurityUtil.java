package com.sh.sh.pos.system.security.util;

import com.sh.sh.pos.system.inventory.model.InventoryTransaction;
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

        if (branch.getStore() == null) {
            throw new AccessDeniedException(
                    "Branch is not assigned to a store"
            );
        }

        User user = getCurrentUser();

        switch (user.getRole()) {

            case ROLE_ADMIN:
                return;

            case ROLE_STORE_ADMIN:
                requireStoreAdmin(branch.getStore(), user);
                return;

            case ROLE_STORE_MANAGER:
                requireStoreMembership(branch.getStore(), user);
                return;

            case ROLE_BRANCH_MANAGER:

                boolean isAssignedManager =
                        branch.getManager() != null
                                && Objects.equals(
                                branch.getManager().getId(),
                                user.getId()
                        );

                if (!isAssignedManager) {
                    throw new AccessDeniedException(
                            "You are not authorized to access this branch"
                    );
                }

                return;

            case ROLE_BRANCH_ADMIN:
                // Do not grant access until you define how a
                // branch admin is assigned to a branch.
                throw new AccessDeniedException(
                        "Branch admin is not authorized for this branch"
                );

            default:
                throw new AccessDeniedException(
                        "Your role is not permitted to access this branch"
                );
        }
    }

    public void checkAuthority(Inventory inventory) {

        if (inventory == null) {
            throw new AccessDeniedException("Inventory not found");
        }

        if (inventory.getBranch() == null) {
            throw new AccessDeniedException(
                    "Inventory is not assigned to a branch"
            );
        }

        if (inventory.getWarehouse() == null) {
            throw new AccessDeniedException(
                    "Inventory is not assigned to a warehouse"
            );
        }

        if (inventory.getProduct() == null) {
            throw new AccessDeniedException(
                    "Inventory is not assigned to a product"
            );
        }

        Branch branch = inventory.getBranch();

        if (inventory.getWarehouse().getBranch() == null
                || !Objects.equals(
                inventory.getWarehouse().getBranch().getId(),
                branch.getId()
        )) {
            throw new AccessDeniedException(
                    "Inventory warehouse does not belong to its branch"
            );
        }

        if (branch.getStore() == null
                || inventory.getProduct().getStore() == null
                || !Objects.equals(
                branch.getStore().getId(),
                inventory.getProduct().getStore().getId()
        )) {
            throw new AccessDeniedException(
                    "Inventory product does not belong to its branch store"
            );
        }

        if (inventory.getProductVariant() != null) {
            if (inventory.getProductVariant().getProduct() == null
                    || !Objects.equals(
                    inventory.getProductVariant().getProduct().getId(),
                    inventory.getProduct().getId()
            )) {
                throw new AccessDeniedException(
                        "Inventory variant does not belong to its product"
                );
            }
        }

        checkAuthority(branch);
    }

    public void checkAuthority(InventoryTransaction transaction) {

        if (transaction == null) {
            throw new AccessDeniedException(
                    "Inventory transaction not found"
            );
        }

        if (transaction.getBranch() == null) {
            throw new AccessDeniedException(
                    "Transaction is not assigned to a branch"
            );
        }

        if (transaction.getWarehouse() == null
                || transaction.getProduct() == null) {
            throw new AccessDeniedException(
                    "Transaction warehouse and product are required"
            );
        }

        Branch branch = transaction.getBranch();

        if (branch.getStore() == null
                || transaction.getProduct().getStore() == null
                || !Objects.equals(
                branch.getStore().getId(),
                transaction.getProduct().getStore().getId()
        )) {
            throw new AccessDeniedException(
                    "Transaction product does not belong to its branch store"
            );
        }

        if (transaction.getWarehouse().getBranch() == null
                || !Objects.equals(
                transaction.getWarehouse().getBranch().getId(),
                branch.getId()
        )) {
            throw new AccessDeniedException(
                    "Transaction warehouse does not belong to its branch"
            );
        }

        if (transaction.getProductVariant() != null
                && !Objects.equals(
                transaction.getProductVariant().getProduct().getId(),
                transaction.getProduct().getId()
        )) {
            throw new AccessDeniedException(
                    "Transaction variant does not belong to its product"
            );
        }

        checkAuthority(branch);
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
    public Long getCurrentStoreId() {
        User user = getCurrentUser();

        if (user.getStore() == null || user.getStore().getId() == null) {
            throw new AccessDeniedException(
                    "Authenticated user is not assigned to a store"
            );
        }

        return user.getStore().getId();
    }
}