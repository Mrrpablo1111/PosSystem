package com.sh.sh.pos.system.security.authorization;

import com.sh.sh.pos.system.branch.model.Branch;
import com.sh.sh.pos.system.domain.UserRole;
import com.sh.sh.pos.system.security.util.SecurityUtil;
import com.sh.sh.pos.system.store.model.Store;
import com.sh.sh.pos.system.user.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.nio.file.AccessDeniedException;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class BranchAuthorization {

    private final SecurityUtil securityUtil;
    private final StoreAuthorization storeAuthorization;

    public User getCurrentUser(){
        return securityUtil.getCurrentUser();
    }

    public boolean isBranchManger(User user, Branch branch){
        return user != null
                && branch != null
                && user.getRole() == UserRole.ROLE_BRANCH_MANAGER
                && Objects.equals(
                        user.getBranch().getId(),
                branch.getId()
        );
    }
    // Require store access
    public void requireStoreAccess(Store store) throws AccessDeniedException {
        requireStoreAccess(getCurrentUser(), store);
    }
    public void requireStoreAccess(User user, Store store) throws AccessDeniedException {

        if (!hasStoreAccess(user, store)) {
            throw new AccessDeniedException(
                    "You are not authorized to access this store"
            );
        }
    }
    // Check whether the user can access this store
    public boolean hasStoreAccess(User user, Store store) {

        if (user == null || store == null) {
            return false;
        }

        if (storeAuthorization.isSuperAdmin(user)) {
            return true;
        }

        if (user.getRole() == UserRole.ROLE_STORE_ADMIN) {
            return storeAuthorization.isStoreOwner(user, store);
        }

        if (user.getRole() == UserRole.ROLE_STORE_MANAGER) {
            return user.getStore() != null
                    && Objects.equals(
                    user.getStore().getId(),
                    store.getId()
            );
        }

        return false;
    }

    public boolean hasBranchAccess(Branch branch){
        return hasBranchAccess(getCurrentUser(), branch);
    }

    public boolean hasBranchAccess(User user, Branch branch ){
        if(user == null || branch == null){
            return false;
        }

        //Super admin can access all branch
        if(storeAuthorization.isSuperAdmin(user)){
            return true;
        }

        Store store = branch.getStore();
        if(store == null){
            return false;
        }

        //Store admin can access branches in their own store
        if(user.getRole() == UserRole.ROLE_STORE_ADMIN){
            return storeAuthorization.isStoreOwner(user, store);
        }

        //Store manager can access branches in their assigned store
        if(user.getRole() == UserRole.ROLE_STORE_MANAGER){
            return user.getStore() != null
                    && Objects.equals(user.getStore().getId(), store.getId());
        }
        //Branch manager can access only their assigned branch
        if(user.getRole() == UserRole.ROLE_BRANCH_MANAGER){
            return isBranchManger(user, branch);
        }
        return false;
    }

    //Require branch access
    public void requireBranchAccess(Branch branch) throws AccessDeniedException {
        requireBranchAccess(getCurrentUser(), branch);
    }

    public void requireBranchAccess(User user, Branch branch) throws AccessDeniedException {
        if (!hasBranchAccess(user, branch)
        ) {
            throw new AccessDeniedException(
                    "you are not authorized to access this branch"
            );
        }
    }

}
