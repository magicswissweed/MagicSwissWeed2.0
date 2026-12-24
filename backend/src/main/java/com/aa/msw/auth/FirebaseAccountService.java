package com.aa.msw.auth;

import com.aa.msw.database.helpers.id.UserExtId;
import com.aa.msw.model.FirebaseAccount;

import java.util.Optional;

public interface FirebaseAccountService {
    boolean accountExists(UserExtId extUserId) throws FirebaseAccountException;

    Optional<FirebaseAccount> findAccount(UserExtId extUserId) throws FirebaseAccountException;

    void deleteAccountIfExists(UserExtId extUserId) throws FirebaseAccountException;
}
