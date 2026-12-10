package org.roadmap.cloudfilestorage.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.roadmap.cloudfilestorage.dto.ErrorResponseDto;
import org.roadmap.cloudfilestorage.dto.UserRequestDto;
import org.roadmap.cloudfilestorage.dto.UserResponseDto;
import org.roadmap.cloudfilestorage.service.AuthResult;
import org.roadmap.cloudfilestorage.service.AuthService;
import org.roadmap.cloudfilestorage.session.SessionCookieManager;
import org.roadmap.cloudfilestorage.session.SessionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Authentication group")
public class AuthController {

    private final AuthService authService;
    private final SessionCookieManager sessionCookieManager;
    private final SessionService sessionService;

    @PostMapping("/sign-up")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Sign up for new user.")
    @ApiResponse(responseCode = "201", description = "User created.")
    @ApiResponse(responseCode = "400", description = "Validation error.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @ApiResponse(responseCode = "409", description = "Username already exists.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @ApiResponse(responseCode = "500", description = "Unknown error.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    public UserResponseDto signUp(HttpServletResponse response,
                                  @RequestBody @Valid UserRequestDto userRequestDto) {
        AuthResult authResult = authService.signUp(userRequestDto);
        sessionCookieManager.write(response, authResult.sessionId());
        return new UserResponseDto(authResult.username());
    }

    @PostMapping("/sign-in")
    @Operation(summary = "Sign in for user.")
    @ApiResponse(responseCode = "200", description = "User authenticated.")
    @ApiResponse(responseCode = "400", description = "Validation error.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @ApiResponse(responseCode = "401", description = "Invalid username or password.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @ApiResponse(responseCode = "500", description = "Unknown error.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    public UserResponseDto signIn(HttpServletResponse response,
                                  @RequestBody @Valid UserRequestDto userRequestDto) {
        AuthResult authResult = authService.signIn(userRequestDto);
        sessionCookieManager.write(response, authResult.sessionId());
        return new UserResponseDto(authResult.username());
    }

    @PostMapping("/sign-out")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Sign out for user.")
    @ApiResponse(responseCode = "204", description = "User exited.",
            content = @Content())
    @ApiResponse(responseCode = "401", description = "User is not authenticated.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @ApiResponse(responseCode = "500", description = "Unknown error.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    public void signOut(HttpServletRequest request, HttpServletResponse response) {
        Optional<String> sessionId = sessionCookieManager.read(request);
        sessionId.ifPresent(sessionService::delete);
        sessionCookieManager.clear(response);
    }
}
