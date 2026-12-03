package com.capstone.project.dto;

import java.time.LocalDateTime;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EventRequest(
    @NotBlank @Size(max = 150) String title,
    @NotBlank @Size(max = 4000) String description,
    @NotBlank @Size(max = 200) String location,
    @NotNull LocalDateTime eventDate,
    @NotNull @Min(1) Integer capacity
) {}
