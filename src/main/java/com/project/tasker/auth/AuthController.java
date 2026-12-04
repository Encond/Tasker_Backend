package com.project.tasker.auth;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.project.tasker.auth.request.AuthMethodRequest;
import com.project.tasker.auth.request.CodeLoginRequest;
import com.project.tasker.auth.request.LoginCodeRequest;
import com.project.tasker.auth.request.PasswordLoginRequest;
import com.project.tasker.auth.request.RefreshTokenRequest;
import com.project.tasker.auth.token.AuthResult;
import com.project.tasker.auth.token.AuthTokenService;
import com.project.tasker.auth.token.refresh.RefreshTokenResult;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@RestController
@RequestMapping("/auth")
public class AuthController {

	private final AuthService authService;
	private final AuthTokenService authTokenService;

	@PostMapping("/method")
	public AuthMethod determineAuthMethod(@Valid @RequestBody final AuthMethodRequest request) {
		return this.authService.determineLoginMethod(request.email());
	}

	@PostMapping("/code/request")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void requestLoginCode(@Valid @RequestBody final LoginCodeRequest request) {
		this.authService.requestLoginCode(request.email());
	}

	@PostMapping("/code")
	public AuthResult loginWithCode(@Valid @RequestBody final CodeLoginRequest request) {
		return this.authService.loginWithCode(request.email(), request.code());
	}

	@PostMapping("/password")
	public AuthResult loginWithPassword(@Valid @RequestBody final PasswordLoginRequest request) {
		return this.authService.loginWithPassword(request.email(), request.password());
	}

	@PostMapping("/refresh")
	public AuthResult refresh(@Valid @RequestBody final RefreshTokenResult request) {
		return this.authTokenService.refresh(request.refreshToken());
	}

	@PostMapping("/logout")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void logout(@Valid @RequestBody final RefreshTokenRequest request) {
		this.authTokenService.revoke(request.refreshToken());
	}

}
