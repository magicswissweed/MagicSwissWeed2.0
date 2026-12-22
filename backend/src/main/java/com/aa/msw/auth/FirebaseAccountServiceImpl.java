package com.aa.msw.auth;

import com.aa.msw.database.helpers.id.UserExtId;
import com.google.firebase.auth.AuthErrorCode;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Profile("!test")
@Service
public class FirebaseAccountServiceImpl implements FirebaseAccountService {

    private final FirebaseAuth firebaseAuth;

    public FirebaseAccountServiceImpl(FirebaseAuth firebaseAuth) {
        this.firebaseAuth = firebaseAuth;
    }

    private static boolean isAccountMissing(FirebaseAuthException e) {
        return e.getAuthErrorCode() == AuthErrorCode.USER_NOT_FOUND;
    }

    @Override
    public boolean accountExists(UserExtId extUserId) {
        try {
            firebaseAuth.getUser(extUserId.getId());
            return true;
        } catch (FirebaseAuthException e) {
            if (isAccountMissing(e)) {
                return false;
            }
            throw new FirebaseAccountException(e.getErrorCode());
        }
    }

    @Override
    public void deleteAccountIfExists(UserExtId extUserId) {
        try {
            firebaseAuth.deleteUser(extUserId.getId());
        } catch (FirebaseAuthException e) {
            if (!isAccountMissing(e)) {
                throw new FirebaseAccountException(e.getErrorCode());
            }
        }
    }
}
