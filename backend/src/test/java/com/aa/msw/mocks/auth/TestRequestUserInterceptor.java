package com.aa.msw.mocks.auth;

import com.aa.msw.auth.RequestUserLoader;
import com.aa.msw.auth.threadlocal.UserContext;
import com.aa.msw.database.exceptions.NoSuchUserException;
import com.aa.msw.database.helpers.id.UserExtId;
import com.aa.msw.integrationtest.TestUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.NotImplementedException;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import static com.aa.msw.integrationtest.TestUser.ALL_TEST_USERS;

@Profile("test")
@Component
public class TestRequestUserInterceptor implements HandlerInterceptor {

    private final RequestUserLoader requestUserLoader;

    public TestRequestUserInterceptor(RequestUserLoader requestUserLoader) {
        this.requestUserLoader = requestUserLoader;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws NoSuchUserException {
        String token = request.getHeader("authorization");
        boolean isLoggedOut = token == null;
        if (isLoggedOut) {
            return true;
        }
        TestUser testUser = getTestUser(token);
        UserExtId extUserId = new UserExtId(testUser.extUserId());
        return requestUserLoader.loadOrRegisterUser(extUserId, testUser.email(), response);
    }

    private TestUser getTestUser(String tokenValue) {
        for (TestUser testUser : ALL_TEST_USERS) {
            if (("Bearer " + testUser.token()).equals(tokenValue)) {
                return testUser;
            }
        }
        throw new NotImplementedException("Looks like the testUser with the token " + tokenValue + " does not exist.");
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }
}

