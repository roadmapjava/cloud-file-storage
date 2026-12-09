package org.roadmap.cloudfilestorage.session;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.roadmap.cloudfilestorage.exception.UnauthorizedException;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {
    public static final String SESSION_DATA = "sessionData";
    private final SessionCookieManager sessionCookieManager;
    private final SessionService sessionService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        SessionData sessionData = sessionCookieManager.read(request)
                .flatMap(sessionService::findAndProlong)
                .orElseThrow(() -> new UnauthorizedException("User is not authenticated"));
        request.setAttribute(SESSION_DATA, sessionData);
        return true;
    }
}
