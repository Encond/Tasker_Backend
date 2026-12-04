package com.project.tasker.auth.oauth;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.tasker.account.Account;
import com.project.tasker.account.AccountService;
import com.project.tasker.auth.token.AuthResult;
import com.project.tasker.auth.token.AuthTokenService;
import com.project.tasker.oauth.OAuthIdentity;
import com.project.tasker.oauth.OAuthIdentityService;
import com.project.tasker.oauth.OAuthProvider;
import com.project.tasker.security.Principal;

import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@Service
public class OAuthService {

	private final OAuthIdentityService identityService;
	private final OAuthExchangeCodeService exchangeCodeService;
	private final AccountService accountService;
	private final AuthTokenService authTokenService;

	@Transactional
	public Account login(final OAuthUserIdentity identity) {
		final Optional<OAuthIdentity> identityOptional = this.identityService.get(identity.provider(), identity.providerUserId());

		if (identityOptional.isEmpty()) {
			if (this.accountService.exists(identity.email())) {
				// TODO: Exception
			}

			final Account account = this.accountService.create(identity.email());
			this.identityService.create(identity.provider(), identity.providerUserId(), account);
			return account;
		}

		return identityOptional.get().getAccount();
	}

	@Transactional
	public void link(final OAuthUserIdentity identity, final UUID accountId) {
		if (this.identityService.exists(identity.provider(), identity.providerUserId())) {
			// TODO: Exception
		}

		final Optional<Account> accountOptional = this.accountService.get(accountId);
		accountOptional.ifPresent(account -> this.identityService.create(identity.provider(), identity.providerUserId(), account));
	}

	public void unlink(final OAuthProvider provider, final UUID accountId) {
		this.identityService.delete(provider, accountId);
	}

	public void setSessionAttributes(final HttpSession session, final OAuthOperation operation, final Principal principal) {
		final OAuthSessionAttributes sessionAttributes = new OAuthSessionAttributes(operation, principal != null ? principal.id() : null);
		session.setAttribute(OAuthOperation.class.getName(), sessionAttributes);
	}

	public OAuthSessionAttributes getSessionAttributes(final HttpSession session) {
		return (OAuthSessionAttributes) session.getAttribute(OAuthOperation.class.getName());
	}

	public AuthResult exchangeCode(final String exchangeCode) {
		final String accountId = this.exchangeCodeService.consume(exchangeCode);

		if (accountId == null) {
			// TODO: Exception
		}
		final Optional<Account> accountOptional = this.accountService.get(UUID.fromString(accountId));

		if (accountOptional.isEmpty()) {
			// TODO: Exception
		}

		return this.authTokenService.issue(accountOptional.get());
	}

}
