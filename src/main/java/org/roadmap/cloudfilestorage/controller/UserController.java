package org.roadmap.cloudfilestorage.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.roadmap.cloudfilestorage.dto.ErrorResponseDto;
import org.roadmap.cloudfilestorage.dto.UserResponseDto;
import org.roadmap.cloudfilestorage.session.AuthInterceptor;
import org.roadmap.cloudfilestorage.session.SessionData;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
@Tag(name = "User", description = "User group")
public class UserController {

    @GetMapping("/me")
    @Operation(summary = "Get current user.")
    @ApiResponse(responseCode = "200", description = "User is authenticated.")
    @ApiResponse(responseCode = "401", description = "User is not authenticated.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @ApiResponse(responseCode = "500", description = "Unknown error.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    public UserResponseDto me(@RequestAttribute(AuthInterceptor.SESSION_DATA) SessionData sessionData) {
        return new UserResponseDto(sessionData.username());
    }
}
