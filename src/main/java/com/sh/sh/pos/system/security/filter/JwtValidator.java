
package com.sh.sh.pos.system.security.filter;

import java.io.IOException;

import com.sh.sh.pos.system.domain.AccountStatus;
import com.sh.sh.pos.system.security.jwt.JwtConstant;
import com.sh.sh.pos.system.security.jwt.JwtProvider;
import com.sh.sh.pos.system.security.principal.UserPrincipal;
import com.sh.sh.pos.system.service.redisservice.JwtBlackListService;
import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.user.repository.UserRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtValidator extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;
    private final UserRepository userRepository;
    private final JwtBlackListService jwtBlackListService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String uri = request.getRequestURI();

        try {
            String header = request.getHeader(JwtConstant.JWT_HEADER);

            // No Authorization header: continue normally.
            if (header == null || header.isBlank()) {
                filterChain.doFilter(request, response);
                return;
            }

            // Require Bearer authentication.
            if (!header.startsWith("Bearer ")) {
                log.debug("Invalid Authorization header format: {}", uri);
                SecurityContextHolder.clearContext();
                filterChain.doFilter(request, response);
                return;
            }

            String token = header.substring(7).trim();

            if (token.isBlank()) {
                log.debug("Empty Bearer token: {}", uri);
                SecurityContextHolder.clearContext();
                filterChain.doFilter(request, response);
                return;
            }

            // Avoid replacing an existing authenticated principal.
            Authentication currentAuthentication =
                    SecurityContextHolder.getContext().getAuthentication();

            if (currentAuthentication != null
                    && currentAuthentication.isAuthenticated()
                    && currentAuthentication.getPrincipal()
                    instanceof UserPrincipal) {

                filterChain.doFilter(request, response);
                return;
            }

            // 1. Validate access token.
            if (!jwtProvider.validateAccessToken(token)) {
                rejectAuthentication("Invalid or expired access token", uri);
                filterChain.doFilter(request, response);
                return;
            }

            // 2. Check token blacklist.
            if (jwtBlackListService.isBlacklisted(token)) {
                rejectAuthentication("Access token has been revoked", uri);
                filterChain.doFilter(request, response);
                return;
            }

            // 3. Extract user ID.
            Long userId = jwtProvider.getUserIdFromToken(token);

            if (userId == null) {
                rejectAuthentication("User ID missing from access token", uri);
                filterChain.doFilter(request, response);
                return;
            }

            // 4. Load user.
            User user = userRepository.findById(userId).orElse(null);

            if (user == null) {
                rejectAuthentication("User not found", uri);
                filterChain.doFilter(request, response);
                return;
            }

            // 5. Check email verification.
            if (!user.isEmailVerified()) {
                rejectAuthentication("Email is not verified", uri);
                filterChain.doFilter(request, response);
                return;
            }

            // 6. Check account status.
            if (user.getAccountStatus() != AccountStatus.ACTIVE) {
                rejectAuthentication("Account is not active", uri);
                filterChain.doFilter(request, response);
                return;
            }

            // 7. Build authenticated principal.
            UserPrincipal userPrincipal = new UserPrincipal(user);

            Authentication authentication =
                    new UsernamePasswordAuthenticationToken(
                            userPrincipal,
                            null,
                            userPrincipal.getAuthorities()
                    );

            // 8. Set SecurityContext.
            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

            log.debug(
                    "JWT authentication successful: userId={}, authorities={}",
                    userId,
                    userPrincipal.getAuthorities()
            );

        } catch (RuntimeException ex) {
            SecurityContextHolder.clearContext();

            log.warn(
                    "JWT authentication failed: method={}, uri={}, reason={}",
                    request.getMethod(),
                    uri,
                    ex.getMessage()
            );
        }

        filterChain.doFilter(request, response);
    }

    private void rejectAuthentication(String reason, String uri) {
        log.warn("JWT authentication rejected: uri={}, reason={}", uri, reason);
        SecurityContextHolder.clearContext();
    }
}
