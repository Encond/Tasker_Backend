package com.project.tasker.auth.oauth;

import java.util.UUID;

public record OAuthSessionAttributes(OAuthOperation operation, UUID accountId) {

}
