package com.mitorsh.errorfreetext.model.dto;

import com.mitorsh.errorfreetext.validation.ValidTaskText;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateTaskRequest(
        @NotBlank(message = "text is required")
        @ValidTaskText
        String text,

        @NotBlank(message = "language is required")
        @Pattern(regexp = "(?i)RU|EN", message = "language must be RU or EN")
        String language
) {
}

