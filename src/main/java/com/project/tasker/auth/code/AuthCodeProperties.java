package com.project.tasker.auth.code;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.auth.code")
public record AuthCodeProperties(Duration expiration, String keyPrefix) {

}
