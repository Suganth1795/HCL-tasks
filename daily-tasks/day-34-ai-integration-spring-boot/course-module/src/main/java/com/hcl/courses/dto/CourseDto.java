package com.hcl.courses.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class CourseDto {

    public record CreateCourseRequest(
            @NotBlank @Size(min = 3, max = 20) String code,
            @NotBlank @Size(min = 3, max = 120) String title,
            @NotNull @Positive BigDecimal fee
    ) {}

    public record CourseResponse(
            Long id,
            String code,
            String title,
            BigDecimal fee
    ) {}
}
