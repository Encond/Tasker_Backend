package com.project.tasker.auth.oauth;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.project.tasker.storage.RedisStore;

import lombok.AllArgsConstructor;

@AllArgsConstructor
@Service
public class OAuthExchangeCodeService {

	private final OAuthExchangeCodeProperties properties;
	private final RedisStore redisStore;

	private final SecureRandom secureRandom;

	public String create(final UUID accountId) {
		final String code = this.generateCode();
		this.redisStore.create(this.properties.keyPrefix() + code, accountId.toString(), this.properties.timeout());
		return code;
	}

	public String consume(final String code) {
		return this.redisStore.consume(this.properties.keyPrefix() + code);
	}

	private String generateCode() {
		final byte[] bytes = new byte[32];
		this.secureRandom.nextBytes(bytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}

}
