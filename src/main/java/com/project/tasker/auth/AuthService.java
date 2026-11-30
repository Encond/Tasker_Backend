package com.project.tasker.auth;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.project.tasker.account.Account;
import com.project.tasker.account.AccountService;
import com.project.tasker.auth.code.AuthCodeService;
import com.project.tasker.auth.token.AuthResult;
import com.project.tasker.auth.token.AuthTokenService;
import com.project.tasker.email.EmailService;

import lombok.AllArgsConstructor;

@AllArgsConstructor
@Service
public class AuthService {

	private final AccountService accountService;
	private final AuthTokenService authTokenService;
	private final AuthCodeService authCodeService;
	private final EmailService emailService;

	private final PasswordEncoder passwordEncoder;

	public AuthMethod determineLoginMethod(final String email) {
		final Account account = this.accountService.get(email).orElse(null);

		if (account == null || !account.hasPassword()) {
			return AuthMethod.CODE;
		}

		return AuthMethod.PASSWORD;
	}

	public void requestLoginCode(final String email) {
		final String code = this.authCodeService.create(email);
		this.emailService.sendLoginCode(email, code);
	}

	public AuthResult loginWithCode(final String email, final String code) {
		final String storedCode = this.authCodeService.consume(email);

		if (storedCode != code) {
			// TODO: Exception
		}

		final Account account = this.accountService.get(email).orElseGet(() -> this.accountService.create(email));
		return this.authTokenService.issue(account);
	}

	public AuthResult loginWithPassword(final String email, final String password) {
		final Optional<Account> accountOptional = this.accountService.get(email);
		if (accountOptional.isEmpty()) {
			// TODO: Exception
		}

		final Account account = accountOptional.get();
		if (!account.hasPassword() || !this.passwordEncoder.matches(password, account.getPasswordHash())) {
			// TODO: Exception
		}

		return this.authTokenService.issue(account);
	}

}
