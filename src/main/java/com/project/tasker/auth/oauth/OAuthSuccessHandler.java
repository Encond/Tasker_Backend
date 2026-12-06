package com.project.tasker.auth.oauth;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.project.tasker.account.Account;
import com.project.tasker.oauth.OAuthProvider;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@Component
public class OAuthSuccessHandler implements AuthenticationSuccessHandler {

	private final OAuthService oAuthService;
	private final OAuthExchangeCodeService oAuthExchangeCodeService;

	@Override
	// @formatter:off
	public void onAuthenticationSuccess(final HttpServletRequest request,
										final HttpServletResponse response,
										final Authentication authentication) throws IOException, ServletException {
	// @formatter:on
		final OAuthSessionAttributes sessionAttributes = this.oAuthService.getSessionAttributes(request.getSession(false));
		final OAuthUserIdentity identity = this.extractUserIdentity(authentication);

		switch (sessionAttributes.operation()) {
		case LOGIN:
			final Account account = this.oAuthService.login(identity);
			final String exchangeCode = this.oAuthExchangeCodeService.create(account.getId());
			response.sendRedirect("/oauth/exchange" + exchangeCode); // TODO: Change URL
			break;
		case LINK:
			this.oAuthService.link(identity, sessionAttributes.accountId());
			response.sendRedirect(""); // TODO: Change URL
			break;
		}
	}

	private OAuthUserIdentity extractUserIdentity(final Authentication authentication) {
		final OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

		final OAuthProvider provider = extractProvider(authentication);
		final String providerUserId = switch (provider) {
		case GOOGLE -> oAuth2User.getAttribute("sub");
		};
		final String email = oAuth2User.getAttribute("email");

		return new OAuthUserIdentity(provider, providerUserId, email);
	}

	private OAuthProvider extractProvider(final Authentication authentication) {
		final String provider = ((OAuth2AuthenticationToken) authentication).getAuthorizedClientRegistrationId();
		return OAuthProvider.valueOf(provider.toUpperCase());
	}

}
