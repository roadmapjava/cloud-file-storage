package org.roadmap.cloudfilestorage.service;

import lombok.RequiredArgsConstructor;
import org.roadmap.cloudfilestorage.dto.UserRequestDto;
import org.roadmap.cloudfilestorage.entity.User;
import org.roadmap.cloudfilestorage.exception.UnauthorizedException;
import org.roadmap.cloudfilestorage.exception.UserAlreadyExistsException;
import org.roadmap.cloudfilestorage.repository.UserRepository;
import org.roadmap.cloudfilestorage.session.SessionData;
import org.roadmap.cloudfilestorage.session.SessionService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SessionService sessionService;

    public AuthResult signUp(UserRequestDto userRequestDto) {
        String username = userRequestDto.username().toLowerCase(Locale.ROOT);
        String passwordHash = passwordEncoder.encode(userRequestDto.password());
        User user = new User(username, passwordHash);
        try {
            user = userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            throw new UserAlreadyExistsException("User with this username already exists.", e);
        }
        return createSessionFor(user);
    }

    public AuthResult signIn(UserRequestDto userRequestDto) {
        String username = userRequestDto.username().toLowerCase(Locale.ROOT);
        Optional<User> found = userRepository.findByUsername(username);
        if (found.isEmpty() || !passwordEncoder.matches(userRequestDto.password(), found.get().getPasswordHash())) {
            throw new UnauthorizedException("Invalid username or password.");
        }
        User user = found.get();
        return createSessionFor(user);
    }

    private AuthResult createSessionFor(User user) {
        String sessionId = sessionService.create(new SessionData(user.getId(), user.getUsername()));
        return new AuthResult(sessionId, user.getUsername());
    }
}
