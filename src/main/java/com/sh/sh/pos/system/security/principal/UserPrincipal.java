
package com.sh.sh.pos.system.security.principal;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import com.sh.sh.pos.system.domain.UserRole;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.sh.sh.pos.system.user.model.User;

import lombok.Getter;

@Getter
public class UserPrincipal implements UserDetails {

    private final Long id;
    private final String email;
    private final String password;
    private final Collection<GrantedAuthority> authorities;

    public UserPrincipal(User user) {

        this.id = user.getId();
        this.email = user.getEmail();
        this.password = user.getPassword();

        Set<GrantedAuthority> grantedAuthorities = new HashSet<>();

        // Add role authority
        UserRole role = user.getRole();

        if (role == null) {
            throw new IllegalArgumentException(
                    "User role cannot be null"
            );
        }

        grantedAuthorities.add(
                new SimpleGrantedAuthority(role.name())
        );

        // Add permissions according to role
        switch (role) {

            case ROLE_ADMIN:
            case ROLE_STORE_ADMIN:
                grantedAuthorities.addAll(
                        permissions(
                                "GOODS_RECEIPT_CREATE",
                                "GOODS_RECEIPT_VIEW",
                                "GOODS_RECEIPT_UPDATE",
                                "GOODS_RECEIPT_DELETE",
                                "GOODS_RECEIPT_APPROVE",
                                "GOODS_RECEIPT_REPORT"
                        )
                );
                break;

            case ROLE_STORE_MANAGER:
                grantedAuthorities.addAll(
                        permissions(
                                "GOODS_RECEIPT_CREATE",
                                "GOODS_RECEIPT_VIEW",
                                "GOODS_RECEIPT_UPDATE",
                                "GOODS_RECEIPT_APPROVE",
                                "GOODS_RECEIPT_REPORT"
                        )
                );
                break;

            case ROLE_BRANCH_MANAGER:
                grantedAuthorities.addAll(
                        permissions(
                                "GOODS_RECEIPT_CREATE",
                                "GOODS_RECEIPT_VIEW",
                                "GOODS_RECEIPT_UPDATE"
                        )
                );
                break;

            default:
                break;
        }

        this.authorities = Set.copyOf(grantedAuthorities);
    }

    private Set<GrantedAuthority> permissions(String... names) {

        Set<GrantedAuthority> result = new HashSet<>();

        for (String name : names) {
            result.add(new SimpleGrantedAuthority(name));
        }

        return result;
    }

    @Override
    public String getUsername() {
        return String.valueOf(id);
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}