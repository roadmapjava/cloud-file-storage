package org.roadmap.cloudfilestorage.controller;

import org.roadmap.cloudfilestorage.dto.UserResponseDto;
import org.roadmap.cloudfilestorage.session.AuthInterceptor;
import org.roadmap.cloudfilestorage.session.SessionData;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @GetMapping("/me")
    public UserResponseDto me(@RequestAttribute(AuthInterceptor.SESSION_DATA) SessionData sessionData) {
        return new UserResponseDto(sessionData.username());
    }
}
