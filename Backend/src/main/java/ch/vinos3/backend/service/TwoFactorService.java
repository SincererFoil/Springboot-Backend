package ch.vinos3.backend.service;

import ch.vinos3.backend.exception.AccountLockedException;
import ch.vinos3.backend.exception.InvalidTwoFactorCodeException;
import ch.vinos3.backend.exception.UserNotFoundException;
import ch.vinos3.backend.user.TwoFactorMethod;
import ch.vinos3.backend.user.User;
import ch.vinos3.backend.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class TwoFactorService {

    private final StringRedisTemplate redisTemplate;
    private final MailService mailService;

    private final UserRepository userRepository;

    private final SecureRandom random = new SecureRandom();

    private static final int CODE_EXPIRATION_MINUTES = 10;
    private static final int MAX_ATTEMPTS = 5;


    public void confirmEnable(String challengeId, String code) {
        String baseKey = "auth:2fa:enable:" + challengeId + ":";

        String savedCode = redisTemplate.opsForValue().get(baseKey + "code");
        String userUuid = redisTemplate.opsForValue().get(baseKey + "user");

        if (savedCode == null || userUuid == null) {
            throw new InvalidTwoFactorCodeException(
                    "2FA challenge expired or does not exist!"
            );
        }

        User user = userRepository
                .findByUuid(UUID.fromString(userUuid))
                .orElseThrow(() ->
                        new UserNotFoundException("User does not exist!")
                );

        if (user.isTwoFactorEnabled()) {
            deleteEnableChallenge(user, challengeId);
            throw new IllegalArgumentException(
                    "Two-factor authentication is already enabled!"
            );
        }

        if (!user.isAccountNonLocked()) {
            deleteEnableChallenge(user, challengeId);
            throw new AccountLockedException(user.getLockedUntil());
        }

        if (!code.equals(savedCode)) {
            Long attempts = redisTemplate.opsForValue()
                    .increment(baseKey + "attempts");

            if (attempts != null && attempts >= MAX_ATTEMPTS) {
                deleteEnableChallenge(user, challengeId);

                user.setLockedUntil(
                        Date.from(
                                Instant.now().plus(Duration.ofHours(12))
                        )
                );

                userRepository.save(user);

                mailService.sendAccountBlockedMail(
                        user.getEmail(),
                        user.getFirstName(),
                        user.getLastName()
                );

                throw new InvalidTwoFactorCodeException(
                        "2FA enable challenge failed"
                );
            }

            throw new InvalidTwoFactorCodeException(
                    "Invalid 2FA-enable code!"
            );
        }

        user.setTwoFactorEnabled(true);
        user.setTwoFactorMethod(TwoFactorMethod.EMAIL);

        userRepository.save(user);

        deleteEnableChallenge(user, challengeId);
    }

    private void deleteEnableChallenge(User user, String challengeId) {

        String baseKey = "auth:2fa:enable:" + challengeId + ":";

        redisTemplate.delete(List.of(
                baseKey + "code",
                baseKey + "user",
                baseKey + "attempts",
                "auth:2fa:enable:user:" + user.getUuid()
        ));
    }


    public String requestEnable(User user) {
        if (user.isTwoFactorEnabled()) {
            throw new IllegalArgumentException(
                    "Two-factor authentication is already enabled!"
            );
        }

        if (!user.isAccountNonLocked()) {
            throw new AccountLockedException(user.getLockedUntil());
        }

        String key = "auth:2fa:enable:user:" + user.getUuid();

        String existingChallengeId =
                redisTemplate.opsForValue().get(key);

        if (existingChallengeId != null) {
            throw new IllegalArgumentException(
                    "2FA enable challenge already exists!"
            );
        }

        String challengeUuid = UUID.randomUUID().toString();

        int number = random.nextInt(1_000_000);

        String code = String.format("%06d", number);

        String redisKeyWithChallengeId = "auth:2fa:enable:" + challengeUuid + ":";

        redisTemplate.opsForValue().set(key, challengeUuid, Duration.ofMinutes(CODE_EXPIRATION_MINUTES));
        redisTemplate.opsForValue().set(redisKeyWithChallengeId + "code", code, Duration.ofMinutes(CODE_EXPIRATION_MINUTES));
        redisTemplate.opsForValue().set(redisKeyWithChallengeId + "user", user.getUuid().toString(), Duration.ofMinutes(CODE_EXPIRATION_MINUTES));
        redisTemplate.opsForValue().set(redisKeyWithChallengeId + "attempts", "0", Duration.ofMinutes(CODE_EXPIRATION_MINUTES));

        mailService.send2faEnableCodeMail(
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                code
        );

        return challengeUuid;
    }

    public String createChallenge(User user) {
        if (!user.isTwoFactorEnabled()) {
            throw new IllegalArgumentException(
                    "Two-factor authentication is not enabled!"
            );
        }

        if (!user.isAccountNonLocked()) {
            throw new AccountLockedException(user.getLockedUntil());
        }

        String key = "auth:2fa:user:" + user.getUuid();

        String existingChallengeId =
                redisTemplate.opsForValue().get(key);

        if (existingChallengeId != null) {
            throw new IllegalArgumentException(
                    "2FA challenge already exists!"
            );
        }

        String challengeUuid = UUID.randomUUID().toString();

        int number = random.nextInt(1_000_000);

        String code = String.format("%06d", number);

        String redisKeyWithChallengeId = "auth:2fa:" + challengeUuid + ":";

        redisTemplate.opsForValue().set(key, challengeUuid, Duration.ofMinutes(CODE_EXPIRATION_MINUTES));
        redisTemplate.opsForValue().set(redisKeyWithChallengeId + "code", code, Duration.ofMinutes(CODE_EXPIRATION_MINUTES));
        redisTemplate.opsForValue().set(redisKeyWithChallengeId + "user", user.getUuid().toString(), Duration.ofMinutes(CODE_EXPIRATION_MINUTES));
        redisTemplate.opsForValue().set(redisKeyWithChallengeId + "attempts", "0", Duration.ofMinutes(CODE_EXPIRATION_MINUTES));

        mailService.send2faCodeMail(
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                code
        );

        return challengeUuid;
    }

    public User verifyChallenge(String challengeId, String code) {

        String baseKey = "auth:2fa:" + challengeId + ":";

        String savedCode = redisTemplate.opsForValue().get(baseKey + "code");
        String userUuid = redisTemplate.opsForValue().get(baseKey + "user");

        if (savedCode == null || userUuid == null) {
            throw new InvalidTwoFactorCodeException(
                    "2FA challenge expired or does not exist!"
            );
        }

        User user = userRepository
                .findByUuid(UUID.fromString(userUuid))
                .orElseThrow(() ->
                        new UserNotFoundException("User does not exist!")
                );

        if (!user.isTwoFactorEnabled()) {
            deleteChallenge(user, challengeId);
            throw new IllegalArgumentException(
                    "Two-factor authentication is not enabled!"
            );
        }

        if (!user.isAccountNonLocked()) {
            deleteChallenge(user, challengeId);
            throw new AccountLockedException(user.getLockedUntil());
        }

        if (!code.equals(savedCode)) {
            Long attempts = redisTemplate.opsForValue()
                    .increment(baseKey + "attempts");

            if (attempts != null && attempts >= MAX_ATTEMPTS) {
                deleteChallenge(user, challengeId);

                user.setLockedUntil(
                        Date.from(
                                Instant.now().plus(Duration.ofHours(12))
                        )
                );

                userRepository.save(user);

                mailService.sendAccountBlockedMail(
                        user.getEmail(),
                        user.getFirstName(),
                        user.getLastName()
                );

                throw new InvalidTwoFactorCodeException(
                        "2FA challenge failed"
                );
            }

            throw new InvalidTwoFactorCodeException(
                    "Invalid 2FA code!"
            );
        }

        deleteChallenge(user, challengeId);

        return user;
    }

    private void deleteChallenge(User user, String challengeId) {

        String baseKey = "auth:2fa:" + challengeId + ":";

        redisTemplate.delete(List.of(
                baseKey + "code",
                baseKey + "user",
                baseKey + "attempts",
                "auth:2fa:user:" + user.getUuid()
        ));
    }

}