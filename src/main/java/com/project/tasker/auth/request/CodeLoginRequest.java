package com.project.tasker.auth.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CodeLoginRequest(@NotBlank @Email String email, @NotBlank String code) {

}
