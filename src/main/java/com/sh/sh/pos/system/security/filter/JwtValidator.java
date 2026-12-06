package com.sh.sh.pos.system.security.filter;

import java.io.IOException;

import com.sh.sh.pos.system.security.jwt.JwtConstant;
import com.sh.sh.pos.system.security.jwt.JwtProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.sh.sh.pos.system.user.model.User;
import com.sh.sh.pos.system.user.repository.UserRepository;
import com.sh.sh.pos.system.security.principal.UserPrincipal;
import com.sh.sh.pos.system.service.redisservice.JwtBlackListService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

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
        log.debug(
                "JWT filter running: method={}, uri={}",
                request.getMethod(),
                uri
        );



        String header =
                request.getHeader(JwtConstant.JWT_HEADER);



        //  No Authorization header

        if (header == null || header.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }

        // Must be Bearer token


        if (!header.startsWith("Bearer ")) {

            log.debug(
                    "Invalid Authorization header format → {} {}",
                    request.getMethod(),
                    request.getRequestURI()
            );

            filterChain.doFilter(request, response);
            return;
        }

        String token =
                header.substring(7).trim();
        log.debug(
                "JWT token format: length={}, containsTwoDots={}, startsWithEyJ={}",
                token.length(),
                token.chars().filter(ch -> ch == '.').count() == 2,
                token.startsWith("eyJ")
        );

        if (token.isBlank()) {
            log.warn("Empty Bearer token: {}", uri);
            filterChain.doFilter(request, response);
            return;
        }

        Authentication currentAuthentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (currentAuthentication != null
                && currentAuthentication.isAuthenticated()
                && currentAuthentication.getPrincipal() instanceof UserPrincipal) {

            filterChain.doFilter(request, response);
            return;
        }

        log.info("AUTH CHECK AFTER SET: authenticated={}, principal={}, authorities={}",
                currentAuthentication != null && currentAuthentication.isAuthenticated(),
                currentAuthentication != null
                        ? currentAuthentication.getPrincipal().getClass().getSimpleName()
                        : "null",
                currentAuthentication != null ? currentAuthentication.getAuthorities() : "none");


        try {

            // 4. Validate Access Token
            if (!jwtProvider.validateAccessToken(token)) {
                log.warn("Invalid or expired Access Token: {}", uri);
                SecurityContextHolder.clearContext();
                filterChain.doFilter(request, response);
                return;
            }
            log.info("STEP 1: Access token validated");
            // 5. Check blacklist
            if (jwtBlackListService.isBlacklisted(token)) {
                log.warn("Blacklisted Access Token: {}", uri);
                SecurityContextHolder.clearContext();
                filterChain.doFilter(request, response);
                return;
            }

            log.info("STEP 2: Token blacklist check passed");
            // 6. Extract user ID
            Long userId = jwtProvider.getUserIdFromToken(token);
            log.info("STEP 3: User ID extracted: {}", userId);

            // 7. Load user
            User user = userRepository.findById(userId)
                    .orElse(null);

            if (user == null) {
                log.warn("User not found for JWT: userId={}", userId);
                SecurityContextHolder.clearContext();
                filterChain.doFilter(request, response);
                return;
            }
            log.info("STEP 4: User loaded");

            // 8. Check verification
            if (Boolean.FALSE.equals(user.getVerified())) {
                log.warn("Unverified user: userId={}", userId);
                SecurityContextHolder.clearContext();
                filterChain.doFilter(request, response);
                return;
            }
            log.info("STEP 5: User verification passed");

            // 9. Create application principal
            UserPrincipal userPrincipal = new UserPrincipal(user);
            log.info("STEP 6: UserPrincipal created");
            // 10. Create authenticated Authentication
            Authentication authentication =
                    new UsernamePasswordAuthenticationToken(
                            userPrincipal,
                            null,
                            userPrincipal.getAuthorities()
                    );
            log.info(
                    "STEP 7: Authentication established. UserId={}, Authorities={}",
                    userId,
                    userPrincipal.getAuthorities()
            );
            // 11. Set SecurityContext
            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

            log.debug(
                    "JWT authentication successful: userId={}, authorities={}",
                    userId,
                    userPrincipal.getAuthorities()
            );

        }catch (Exception e) {
                SecurityContextHolder.clearContext();

                log.error(
                        "JWT authentication failed: method={}, uri={}",
                        request.getMethod(),
                        uri,
                        e
                );
            }

        // 12. Continue filter chain
        filterChain.doFilter(request, response);
    }
}