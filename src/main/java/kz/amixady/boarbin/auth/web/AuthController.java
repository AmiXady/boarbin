package kz.amixady.boarbin.auth.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import kz.amixady.boarbin.auth.domain.RawRefreshToken;
import kz.amixady.boarbin.auth.infrastructure.token.JwtProperties;
import kz.amixady.boarbin.auth.service.AuthTokens;
import kz.amixady.boarbin.auth.service.AuthService;
import kz.amixady.boarbin.auth.web.dto.AuthResponse;
import kz.amixady.boarbin.auth.web.dto.LoginRequest;
import kz.amixady.boarbin.auth.web.dto.RegisterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final String REFRESH_TOKEN_COOKIE = "refreshToken";
    private static final String REFRESH_COOKIE_PATH = "/api/v1/auth";

    private final AuthService authService;
    private final ClientInfoExtractor clientInfoExtractor;
    private final JwtProperties jwtProperties;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = REFRESH_TOKEN_COOKIE, required = false)
            String rawRefreshToken
    ) {
        if (rawRefreshToken != null && !rawRefreshToken.isBlank()) {
            authService.logout(new RawRefreshToken(rawRefreshToken));
        }

        ResponseCookie cookie = ResponseCookie.from(REFRESH_TOKEN_COOKIE, "")
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path(REFRESH_COOKIE_PATH)
                .maxAge(0)
                .build();

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .build();
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        String ip = clientInfoExtractor.extractIp(httpRequest);
        String userAgent = clientInfoExtractor.extractUserAgent(httpRequest);

        AuthTokens tokens = authService.login(request, ip, userAgent);
        return buildTokenResponse(tokens);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(name = REFRESH_TOKEN_COOKIE, required = false) String rawRefreshToken
    ) {
        RawRefreshToken rawToken = new RawRefreshToken(rawRefreshToken);
        AuthTokens tokens = authService.refresh(rawToken);
        return buildTokenResponse(tokens);
    }

    private ResponseEntity<AuthResponse> buildTokenResponse(AuthTokens tokens) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_TOKEN_COOKIE, tokens.refreshToken().value())
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path(REFRESH_COOKIE_PATH)
                .maxAge(jwtProperties.refreshTokenTtl())
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(new AuthResponse(tokens.accessToken()));
    }
}
