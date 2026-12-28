package com.aa.msw.auth;

import com.aa.msw.auth.threadlocal.UserContext;
import com.aa.msw.database.exceptions.NoSuchUserException;
import com.aa.msw.database.helpers.id.UserExtId;
import com.aa.msw.database.helpers.id.UserId;
import com.aa.msw.database.repository.dao.UserDao;
import com.aa.msw.database.services.UserDbService;
import com.aa.msw.model.User;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class RequestUserLoader {

    private static final Logger LOG = LoggerFactory.getLogger(RequestUserLoader.class);

    private final UserDao userDao;
    private final UserDbService userDbService;
    private final FirebaseAccountService firebaseAccountService;

    public RequestUserLoader(UserDao userDao, UserDbService userDbService, FirebaseAccountService firebaseAccountService) {
        this.userDao = userDao;
        this.userDbService = userDbService;
        this.firebaseAccountService = firebaseAccountService;
    }

    /**
     * @return false if the request has to be aborted. The status of the response is already set in this case.
     */
    public boolean loadOrRegisterUser(UserExtId extUserId, String email, HttpServletResponse response) throws NoSuchUserException {
        try {
            UserContext.setCurrentUser(userDao.getUser(extUserId));
            return true;
        } catch (NoSuchUserException e) { // on register or downsync from firebase
            return registerUserIfFirebaseAccountExists(extUserId, email, response);
        }
    }

    private boolean registerUserIfFirebaseAccountExists(UserExtId extUserId, String email, HttpServletResponse response) throws NoSuchUserException {
        try {
            if (!firebaseAccountService.accountExists(extUserId)) {
                response.setStatus(HttpStatus.UNAUTHORIZED.value());
                return false;
            }
        } catch (FirebaseAccountException e) {
            LOG.error("Could not check if the Firebase account of an unknown user exists", e);
            response.setStatus(HttpStatus.SERVICE_UNAVAILABLE.value());
            return false;
        }
        UserContext.setCurrentUser(new User(new UserId(), extUserId, email, ""));
        userDbService.registerUserAndAddPublicSpots();
        UserContext.setCurrentUser(getUserRegisteredByThisOrParallelRequest(extUserId));
        return true;
    }

    private User getUserRegisteredByThisOrParallelRequest(UserExtId extUserId) throws NoSuchUserException {
        return userDao.getUser(extUserId);
    }
}
