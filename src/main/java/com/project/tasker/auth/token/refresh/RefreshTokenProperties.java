package com.project.tasker.auth.token.refresh;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.auth.token.refresh")
public record RefreshTokenProperties(Duration expiration) {

}
