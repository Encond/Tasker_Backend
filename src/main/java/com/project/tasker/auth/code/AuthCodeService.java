package com.project.tasker.auth.code;

import java.security.SecureRandom;

import org.springframework.stereotype.Service;

import com.project.tasker.storage.RedisStore;

import lombok.AllArgsConstructor;

@AllArgsConstructor
@Service
public class AuthCodeService {

	private final AuthCodeProperties authCodeProperties;
	private final RedisStore redisStore;

	private final SecureRandom secureRandom;

	public String create(final String email) {
		final String code = this.generateCode();
		this.redisStore.create(this.authCodeProperties.keyPrefix() + email, code, this.authCodeProperties.expiration());
		return code;
	}

	public String consume(final String email) {
		return this.redisStore.consume(this.authCodeProperties.keyPrefix() + email);
	}

	private String generateCode() {
		return String.format("%06d", this.secureRandom.nextInt(1_000_000));
	}

}
