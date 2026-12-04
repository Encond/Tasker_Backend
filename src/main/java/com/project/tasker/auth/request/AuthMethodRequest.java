package com.project.tasker.auth.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AuthMethodRequest(@NotBlank @Email String email) {

}
