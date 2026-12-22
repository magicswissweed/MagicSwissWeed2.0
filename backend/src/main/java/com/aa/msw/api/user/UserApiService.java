package com.aa.msw.api.user;

import com.aa.msw.auth.FirebaseAccountException;
import com.aa.msw.auth.FirebaseAccountService;
import com.aa.msw.database.repository.dao.UserDao;
import com.aa.msw.database.services.UserDbService;
import com.aa.msw.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserApiService {
    private final UserDao userDao;
    private final UserDbService userDbService;
    private final FirebaseAccountService firebaseAccountService;

    public UserApiService(UserDao userDao, UserDbService userDbService, FirebaseAccountService firebaseAccountService) {
        this.userDao = userDao;
        this.userDbService = userDbService;
        this.firebaseAccountService = firebaseAccountService;
    }

    public boolean isUserPresent(User user) {
        return userDao.find(user.userId()).isPresent();
    }

    /**
     * The Firebase account has to be deleted last: If this fails, the changes in the database are rolled back.
     */
    @Transactional
    public void deleteUser(User user) throws FirebaseAccountException {
        userDbService.deleteUserAndPrivateSpots(user.userId());
        firebaseAccountService.deleteAccountIfExists(user.externalId());
    }
}
