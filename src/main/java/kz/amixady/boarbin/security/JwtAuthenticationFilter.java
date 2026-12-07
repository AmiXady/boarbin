package kz.amixady.boarbin.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kz.amixady.boarbin.auth.port.AccessTokenProvider;
import kz.amixady.boarbin.auth.port.RevokedSessionStore;
import kz.amixady.boarbin.auth.port.exception.SessionStoreUnavailableException;
import kz.amixady.boarbin.auth.port.model.AccessTokenClaims;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final AccessTokenProvider accessTokenProvider;
    private final RevokedSessionStore revokedSessionStore;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (header != null && header.startsWith(BEARER_PREFIX)
                && SecurityContextHolder.getContext().getAuthentication() == null) {

            String token = header.substring(BEARER_PREFIX.length()).strip();

            try {
                authenticate(token);
            } catch (SessionStoreUnavailableException ex) {
                SecurityContextHolder.clearContext();
                response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private void authenticate(String token) {
        try {
            AccessTokenClaims claims = accessTokenProvider.parseAndValidate(token);

            if (revokedSessionStore.isRevoked(claims.sessionId())) {
                SecurityContextHolder.clearContext();
                return;
            }

            var principal = new AuthenticatedUser(
                    claims.userId(),
                    claims.email(),
                    claims.role()
            );

            var authorities = List.of(
                    new SimpleGrantedAuthority("ROLE_" + claims.role().name())
            );

            var authentication = new UsernamePasswordAuthenticationToken(
                    principal, null, authorities
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (JwtException | IllegalArgumentException ex) {
            SecurityContextHolder.clearContext();
        }
    }
}