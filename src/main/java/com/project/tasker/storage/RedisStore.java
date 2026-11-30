package com.project.tasker.storage;

import java.time.Duration;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;

@AllArgsConstructor
@Component
public class RedisStore {

	private final StringRedisTemplate stringRedisTemplate;

	public void create(final String key, final String value, final Duration timeout) {
		this.stringRedisTemplate.opsForValue().set(key, value, timeout);
	}

	public String get(final String key) {
		return this.stringRedisTemplate.opsForValue().get(key);
	}

	public String consume(final String key) {
		return this.stringRedisTemplate.opsForValue().getAndDelete(key);
	}

}
