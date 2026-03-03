package com.example.ezrx.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ReportDto(
        @NotBlank String id,
        @NotBlank String nm,
        @NotBlank String cty,
        @NotBlank String st,
        @NotNull Long ts
) {}
