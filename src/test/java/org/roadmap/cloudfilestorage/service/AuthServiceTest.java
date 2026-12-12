package org.roadmap.cloudfilestorage.service;

import org.junit.jupiter.api.Test;
import org.roadmap.cloudfilestorage.AbstractIntegrationTest;
import org.roadmap.cloudfilestorage.dto.UserRequestDto;
import org.roadmap.cloudfilestorage.exception.UnauthorizedException;
import org.roadmap.cloudfilestorage.exception.UserAlreadyExistsException;
import org.roadmap.cloudfilestorage.session.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.*;

public class AuthServiceTest extends AbstractIntegrationTest {

    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AuthService authService;
    @Autowired
    private SessionService sessionService;

    @Test
    void signUpSavesUser() {
        UserRequestDto userRequestDto = new UserRequestDto("Ivan", "asd123");
        authService.signUp(userRequestDto);
        assertThat(userRepository.findByUsername("ivan")).isNotEmpty();
    }

    @Test
    void signUpReturnsNameInLowerCase() {
        UserRequestDto userRequestDto = new UserRequestDto("John", "asd123");
        AuthResult authResult = authService.signUp(userRequestDto);
        assertThat(authResult.username()).isEqualTo("john");
    }

    @Test
    void signUpSavesHashedPassword() {
        UserRequestDto userRequestDto = new UserRequestDto("Josh", "asd123");
        authService.signUp(userRequestDto);
        String passwordHash = userRepository.findByUsername("josh").get().getPasswordHash();
        assertThat(passwordHash).isNotEqualTo(userRequestDto.password());
        assertThat(passwordEncoder.matches(userRequestDto.password(),
                passwordHash))
                .isTrue();
    }

    @Test
    void signUpWithUsedUsernameThrowsException() {
        UserRequestDto userRequestDto = new UserRequestDto("Ivan", "asd123");
        UserRequestDto userRequestDto2 = new UserRequestDto("IVAN", "asd456");
        authService.signUp(userRequestDto);
        assertThatThrownBy(() -> authService.signUp(userRequestDto2)).isInstanceOf(UserAlreadyExistsException.class);
    }

    @Test
    void signUpCreatesSession() {
        UserRequestDto userRequestDto = new UserRequestDto("Clint", "asd123");
        AuthResult authResult = authService.signUp(userRequestDto);
        assertThat(sessionService.findAndProlong(authResult.sessionId())).isNotEmpty();
    }

    @Test
    void signInWorksAfterSignUp() {
        UserRequestDto userRequestDto = new UserRequestDto("Ivan", "asd123");
        authService.signUp(userRequestDto);
        AuthResult authResult = authService.signIn(new UserRequestDto("IVAN", "asd123"));
        assertThat(authResult.username()).isEqualTo("ivan");
        assertThat(authResult.sessionId()).isNotBlank();
    }

    @Test
    void signInWithIncorrectPasswordThrowsException() {
        UserRequestDto userRequestDto = new UserRequestDto("Clint", "asd123");
        authService.signUp(userRequestDto);
        assertThatThrownBy(() -> authService.signIn(new UserRequestDto("clint", "asd456")))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void signInWithNotExistingUserThrowsException() {
        assertThatThrownBy(() -> authService.signIn(new UserRequestDto("asd123", "asd456")))
                .isInstanceOf(UnauthorizedException.class);
    }
}
