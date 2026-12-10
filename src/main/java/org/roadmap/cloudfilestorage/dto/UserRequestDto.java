package org.roadmap.cloudfilestorage.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserRequestDto(@NotBlank(message = "Username cannot be blank.")
                             @Size(min = 4, max = 64, message = "Username must be between 4 and 64 characters.")
                             @Pattern(regexp = "^[a-zA-Z0-9_]+$",
                                     message = "Username can contain only latin letters, numbers and underscore.")
                             @Schema(example = "user")
                             String username,

                             @NotBlank(message = "Password cannot be blank.")
                             @Size(min = 6, max = 64, message = "Password must be between 6 and 64 characters.")
                             @Schema(example = "123456")
                             String password) {
}
