package com.project.tasker.auth.oauth;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.auth.oauth.exchange-code")
public record OAuthExchangeCodeProperties(Duration timeout, String keyPrefix) {

}
