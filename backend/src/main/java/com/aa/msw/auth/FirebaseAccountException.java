package com.aa.msw.auth;

import com.google.firebase.ErrorCode;

/**
 * Has no cause on purpose: The messages of Firebase contain the id of the user, which must not be logged.
 */
public class FirebaseAccountException extends RuntimeException {
    public FirebaseAccountException(ErrorCode errorCode) {
        super("Request to Firebase failed with error code " + errorCode);
    }
}
