package com.aa.msw.database.services;

import com.aa.msw.auth.threadlocal.UserContext;
import com.aa.msw.database.helpers.id.UserId;
import com.aa.msw.database.repository.dao.SpotDao;
import com.aa.msw.database.repository.dao.UserDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserDbService {
    private final UserDao userDao;
    private final SpotDao spotDao;
    private final SpotDbService spotDbService;

    public UserDbService(UserDao userDao, SpotDao spotDao, SpotDbService spotDbService) {
        this.userDao = userDao;
        this.spotDao = spotDao;
        this.spotDbService = spotDbService;
    }

    @Transactional
    public void registerUserAndAddPublicSpots() {
        boolean isNewUser = userDao.persistIfNotExists(UserContext.getCurrentUser());
        if (isNewUser) {
            spotDbService.addAllPublicSpotsToUser();
        }
    }

    @Transactional
    public void deleteUserAndPrivateSpots(UserId userId) {
        spotDao.deletePrivateSpotsOfUser(userId);
        userDao.delete(userId);
    }
}
