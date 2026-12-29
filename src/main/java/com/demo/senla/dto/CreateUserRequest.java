package com.demo.senla.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(@NotNull @Positive Long employeeId,
                                @NotBlank @Size(min = 8, max = 256) String password) {
}
