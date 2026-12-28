package com.aa.msw.auth;

import com.aa.msw.database.helpers.id.UserExtId;

public interface FirebaseAccountService {
    boolean accountExists(UserExtId extUserId) throws FirebaseAccountException;

    void deleteAccountIfExists(UserExtId extUserId) throws FirebaseAccountException;
}
