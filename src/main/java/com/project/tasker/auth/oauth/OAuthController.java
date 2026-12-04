package com.project.tasker.auth.oauth;

import java.io.IOException;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.tasker.auth.token.AuthResult;
import com.project.tasker.oauth.OAuthProvider;
import com.project.tasker.security.AuthPrincipal;
import com.project.tasker.security.Principal;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@RestController
@RequestMapping("/oauth")
public class OAuthController {

	private final OAuthService oAuthService;

	@PostMapping("/authorization/{provider}")
	public void login(@PathVariable final String provider, final HttpSession session, final HttpServletResponse response) {
		this.oAuthService.setSessionAttributes(session, OAuthOperation.LOGIN, null);

		try {
			response.sendRedirect("/oauth2/authorization" + provider.toLowerCase());
		} catch (IOException e) {
			// TODO: Exception
		}
	}

	@PostMapping("/{provider}/link")
	// @formatter:off
	public void link(@AuthPrincipal final Principal principal,
					 @PathVariable  final String provider,
					 				final HttpSession session,
					 				final HttpServletResponse response) {
	// @formatter:on
		this.oAuthService.setSessionAttributes(session, OAuthOperation.LINK, principal);

		try {
			response.sendRedirect("/oauth2/authorization/" + provider.toLowerCase());
		} catch (IOException e) {
			// TODO: Exception
		}
	}

	@DeleteMapping("/{provider}/unlink")
	public void unlink(@AuthPrincipal final Principal principal, @PathVariable final String provider) {
		this.oAuthService.unlink(OAuthProvider.valueOf(provider.toUpperCase()), principal.id());
	}

	@PostMapping("/exchange/{code}")
	public AuthResult exchange(@PathVariable(name = "code") final String exchangeCode) {
		return this.oAuthService.exchangeCode(exchangeCode);
	}

}
