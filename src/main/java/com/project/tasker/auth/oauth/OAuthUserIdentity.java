package com.project.tasker.auth.oauth;

import com.project.tasker.oauth.OAuthProvider;

public record OAuthUserIdentity(OAuthProvider provider, String providerUserId, String email) {

}
