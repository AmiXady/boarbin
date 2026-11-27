package kz.amixady.boarbin.auth.service;

import kz.amixady.boarbin.auth.domain.IpAddress;
import kz.amixady.boarbin.auth.domain.RawRefreshToken;
import kz.amixady.boarbin.auth.domain.UserAgent;
import kz.amixady.boarbin.auth.domain.UserSession;
import kz.amixady.boarbin.auth.domain.exception.InvalidCredentialsException;
import kz.amixady.boarbin.auth.port.AccessTokenProvider;
import kz.amixady.boarbin.auth.port.RefreshTokenGenerator;
import kz.amixady.boarbin.auth.infrastructure.token.JwtProperties;
import kz.amixady.boarbin.auth.port.model.GeneratedRefreshToken;
import kz.amixady.boarbin.auth.port.RevokedSessionStore;
import kz.amixady.boarbin.auth.repository.UserSessionRepository;
import kz.amixady.boarbin.auth.web.dto.LoginRequest;
import kz.amixady.boarbin.auth.web.dto.RegisterRequest;
import kz.amixady.boarbin.user.domain.EmailAddress;
import kz.amixady.boarbin.user.domain.User;
import kz.amixady.boarbin.user.domain.exception.EmailAlreadyExistsException;
import kz.amixady.boarbin.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserSessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccessTokenProvider accessTokenProvider;
    private final RefreshTokenGenerator refreshTokenGenerator;
    private final JwtProperties jwtProperties;
    private final RevokedSessionStore revokedSessionStore;
    private final Clock clock;

    @Transactional
    public void register(RegisterRequest request) {
        Instant now = clock.instant();
        EmailAddress email = new EmailAddress(request.email());

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(email);
        }

        User user = User.register(email, request.username(), request.password(), passwordEncoder, now);

        try {
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            throw new EmailAlreadyExistsException(email);
        }
    }

    @Transactional
    public AuthTokens login(LoginRequest request, String rawIp, String rawUserAgent) {
        Instant now = clock.instant();
        User user = authenticate(request);
        return openNewSession(user, rawIp, rawUserAgent, now);
    }

    @Transactional
    public AuthTokens refresh(RawRefreshToken rawToken) {
        Instant now = clock.instant();
        UserSession session = findActiveSession(rawToken, now);
        return rotateSessionTokens(session, now);
    }

    @Transactional
    public void logout(RawRefreshToken rawToken){
        Instant now = clock.instant();
        String tokenHash = refreshTokenGenerator.hash(rawToken);

        sessionRepository.findByRefreshTokenHash(tokenHash)
                .filter(session -> session.isActive(now))
                .ifPresent(session -> revokeSession(session, now));

    }

    private User authenticate(LoginRequest request) {
        EmailAddress email = new EmailAddress(request.email());
        User user = userRepository.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);

        verifyPassword(user, request.password());
        return user;
    }

    private void verifyPassword(User user, String rawPassword) {
        if (!user.passwordMatches(rawPassword, passwordEncoder)) {
            throw new InvalidCredentialsException();
        }
    }

    private AuthTokens openNewSession(User user, String rawIp, String rawUserAgent, Instant now) {
        GeneratedRefreshToken refreshToken = refreshTokenGenerator.generate();

        UserSession session = buildSession(user, refreshToken.tokenHash(), rawIp, rawUserAgent, now);
        session = sessionRepository.save(session);

        String accessToken = accessTokenProvider.generate(user, session.getId());
        return new AuthTokens(accessToken, refreshToken.token());
    }

    private void revokeSession(UserSession session, Instant now) {
        session.revoke(now);
        revokedSessionStore.revoke(session.getId(), jwtProperties.accessTokenTtl());
    }

    private UserSession buildSession(
            User user,
            String tokenHash,
            String rawIp,
            String rawUserAgent,
            Instant now
    ) {
        Instant expiresAt = now.plus(jwtProperties.refreshTokenTtl());
        return UserSession.create(
                user,
                tokenHash,
                UserAgent.ofNullable(rawUserAgent),
                IpAddress.ofNullable(rawIp),
                expiresAt,
                now
        );
    }

    private UserSession findActiveSession(RawRefreshToken rawToken, Instant now) {
        String tokenHash = refreshTokenGenerator.hash(rawToken);
        return sessionRepository.findByRefreshTokenHash(tokenHash)
                .filter(session -> session.isActive(now))
                .orElseThrow(InvalidCredentialsException::new);
    }

    private AuthTokens rotateSessionTokens(UserSession session, Instant now) {
        GeneratedRefreshToken newRefreshToken = refreshTokenGenerator.generate();
        Instant newExpiresAt = now.plus(jwtProperties.refreshTokenTtl());

        session.rotate(newRefreshToken.tokenHash(), newExpiresAt, now);
        String newAccessToken = accessTokenProvider.generate(session.getUser(), session.getId());

        return new AuthTokens(newAccessToken, newRefreshToken.token());
    }
}
