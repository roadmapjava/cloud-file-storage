package org.roadmap.cloudfilestorage.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
public class AuthController {

    private final AuthService authService;
    private final SessionCookieManager sessionCookieManager;
    private final SessionService sessionService;

    @PostMapping("/sign-up")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDto signUp(HttpServletResponse response,
                                  @RequestBody @Valid UserRequestDto userRequestDto) {
        AuthResult authResult = authService.signUp(userRequestDto);
        sessionCookieManager.write(response, authResult.sessionId());
        return new UserResponseDto(authResult.username());
    }

    @PostMapping("/sign-in")
    public UserResponseDto signIn(HttpServletResponse response,
                                  @RequestBody @Valid UserRequestDto userRequestDto) {
        AuthResult authResult = authService.signIn(userRequestDto);
        sessionCookieManager.write(response, authResult.sessionId());
        return new UserResponseDto(authResult.username());
    }

    @PostMapping("/sign-out")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void signOut(HttpServletRequest request, HttpServletResponse response) {
        Optional<String> sessionId = sessionCookieManager.read(request);
        sessionId.ifPresent(sessionService::delete);
        sessionCookieManager.clear(response);
    }
}
