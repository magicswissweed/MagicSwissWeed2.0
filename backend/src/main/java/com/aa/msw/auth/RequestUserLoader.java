package com.aa.msw.auth;

import com.aa.msw.auth.threadlocal.UserContext;
import com.aa.msw.database.exceptions.NoSuchUserException;
import com.aa.msw.database.helpers.id.UserExtId;
import com.aa.msw.database.helpers.id.UserId;
import com.aa.msw.database.repository.dao.UserDao;
import com.aa.msw.database.services.UserDbService;
import com.aa.msw.model.User;
import org.springframework.stereotype.Component;

@Component
public class RequestUserLoader {

    private final UserDao userDao;
    private final UserDbService userDbService;

    public RequestUserLoader(UserDao userDao, UserDbService userDbService) {
        this.userDao = userDao;
        this.userDbService = userDbService;
    }

    public void loadOrRegisterUser(UserExtId extUserId, String email) {
        try {
            UserContext.setCurrentUser(userDao.getUser(extUserId));
        } catch (NoSuchUserException e) { // on register or downsync from firebase
            UserContext.setCurrentUser(new User(new UserId(), extUserId, email, ""));
            userDbService.registerUserAndAddPublicSpots();
        }
    }
}
