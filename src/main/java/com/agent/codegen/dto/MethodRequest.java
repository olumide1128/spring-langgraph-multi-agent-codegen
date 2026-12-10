package com.agent.codegen.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MethodRequest(
        @NotBlank(message = "Requirement must not be blank.")
        @Size(
            min = 10,
            max = 350,
            message = "Requirement must be between 10 and 350 characters and describe a single Java method to generate."
        )
        String requirement
) {}
