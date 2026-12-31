
package com.sh.sh.pos.system.security.principal;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import com.sh.sh.pos.system.domain.UserRole;
import com.sh.sh.pos.system.security.permission.RolePermissions;
import com.sh.sh.pos.system.user.model.User;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Getter
public class UserPrincipal implements UserDetails {

    private final Long id;
    private final String email;
    private final String password;
    private final Set<GrantedAuthority> authorities;

    public UserPrincipal(User user) {

        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        this.id = user.getId();
        this.email = user.getEmail();
        this.password = user.getPassword();

        UserRole role = user.getRole();

        if (role == null) {
            throw new IllegalArgumentException(
                    "User role cannot be null"
            );
        }

        Set<GrantedAuthority> grantedAuthorities = new HashSet<>();

        // 1. Add role authority
        grantedAuthorities.add(
                new SimpleGrantedAuthority(role.name())
        );

        // 2. Add all permissions assigned to this role
        RolePermissions.permissionsFor(role)
                .forEach(permission ->
                        grantedAuthorities.add(
                                new SimpleGrantedAuthority(permission)
                        )
                );

        this.authorities = Set.copyOf(grantedAuthorities);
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

}
