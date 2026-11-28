package com.project.tasker.auth.token.refresh;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.tasker.account.Account;

import lombok.AllArgsConstructor;

@AllArgsConstructor
@Service
public class RefreshTokenService {

	private final RefreshTokenRepository refreshTokenRepository;
	private final RefreshTokenProperties refreshTokenProperties;

	private final SecureRandom secureRandom;

	public String create(final Account account) {
		final String token = this.generate();

		final String tokenHash = this.hash(token);
		final Instant expiresAt = Instant.now().plus(this.refreshTokenProperties.expiration());
		final RefreshToken refreshToken = RefreshToken.of(tokenHash, expiresAt, account);
		this.refreshTokenRepository.save(refreshToken);

		return token;
	}

	@Transactional
	public RefreshTokenResult rotate(final String token) {
		final RefreshToken refreshToken = this.refreshTokenRepository.findByTokenHash(token).orElseThrow(/* TODO: Exception */);

		if (refreshToken.isExpired()) {
			// TODO: Exception
		}

		final Account account = refreshToken.getAccount();
		this.refreshTokenRepository.delete(refreshToken);

		return new RefreshTokenResult(this.create(account), account);
	}

	@Transactional
	public void revoke(final String token) {
		this.refreshTokenRepository.findByTokenHash(this.hash(token)).ifPresent(this.refreshTokenRepository::delete);
	}

	private String generate() {
		final byte[] bytes = new byte[32];
		this.secureRandom.nextBytes(bytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}

	private String hash(final String token) {
		try {
			final MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
			final byte[] hash = messageDigest.digest(token.getBytes(StandardCharsets.UTF_8));
			return Base64.getEncoder().encodeToString(hash);
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("SHA-256 is not available", e);
		}
	}

}
