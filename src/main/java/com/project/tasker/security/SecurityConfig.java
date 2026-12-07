package com.project.tasker.security;

import java.security.SecureRandom;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.project.tasker.auth.oauth.OAuthSuccessHandler;

@Configuration
public class SecurityConfig {

	@Bean
	SecureRandom secureRandom() {
		return new SecureRandom();
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	// @formatter:off
	SecurityFilterChain securityFilterChain(final HttpSecurity httpSecurity,
											final JwtAuthenticationFilter jwtAuthenticationFilter,
											final OAuthSuccessHandler oAuthSuccessHandler) {
		return httpSecurity
				.csrf(AbstractHttpConfigurer::disable)
				.sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
				.authorizeHttpRequests(http -> http
						.requestMatchers("/auth/method",
										 "/auth/code/request",
										 "/auth/code",
										 "/auth/password",
										 "/auth/refresh").permitAll()

						.requestMatchers("/oauth/authorization/**",
										 "/oauth/exchange/**").permitAll()
						
						.requestMatchers("/account/password/reset").permitAll()
						
						.requestMatchers("/swagger-ui/**",
						        		 "/swagger-ui.html",
						        		 "/v3/api-docs/**").permitAll()
						
						.anyRequest().authenticated()
				)
				.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
				.oauth2Login(oauth -> oauth.successHandler(oAuthSuccessHandler))
				.exceptionHandling(exceptions -> exceptions.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
				.build();
	}
	// @formatter:on

}
