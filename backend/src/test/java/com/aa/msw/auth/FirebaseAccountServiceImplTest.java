package com.aa.msw.auth;

import com.aa.msw.database.helpers.id.UserExtId;
import com.google.firebase.ErrorCode;
import com.google.firebase.auth.AuthErrorCode;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FirebaseAccountServiceImplTest {

    private static final String UID = "someUid";
    private static final UserExtId EXT_USER_ID = new UserExtId(UID);

    private static final FirebaseAuthException ACCOUNT_NOT_FOUND = new FirebaseAuthException(
            ErrorCode.NOT_FOUND, "No user record found for " + UID, null, null, AuthErrorCode.USER_NOT_FOUND);
    private static final FirebaseAuthException UNAVAILABLE = new FirebaseAuthException(
            ErrorCode.UNAVAILABLE, "Could not load " + UID, null, null, null);

    @Mock
    private FirebaseAuth firebaseAuth;

    @InjectMocks
    private FirebaseAccountServiceImpl firebaseAccountService;

    private static void assertDoesNotExposeUid(FirebaseAccountException exception) {
        assertFalse(exception.getMessage().contains(UID));
        assertNull(exception.getCause());
    }

    @Test
    void shouldFindExistingAccount() throws Exception {
        when(firebaseAuth.getUser(UID)).thenReturn(mock(UserRecord.class));

        assertTrue(firebaseAccountService.accountExists(EXT_USER_ID));
    }

    @Test
    void shouldNotFindMissingAccount() throws Exception {
        when(firebaseAuth.getUser(UID)).thenThrow(ACCOUNT_NOT_FOUND);

        assertFalse(firebaseAccountService.accountExists(EXT_USER_ID));
    }

    @Test
    void shouldFailIfAccountCannotBeChecked() throws Exception {
        when(firebaseAuth.getUser(UID)).thenThrow(UNAVAILABLE);

        assertDoesNotExposeUid(assertThrows(FirebaseAccountException.class,
                () -> firebaseAccountService.accountExists(EXT_USER_ID)));
    }

    @Test
    void shouldDeleteAccount() throws Exception {
        firebaseAccountService.deleteAccountIfExists(EXT_USER_ID);

        verify(firebaseAuth).deleteUser(UID);
    }

    @Test
    void shouldIgnoreMissingAccountOnDeletion() throws Exception {
        doThrow(ACCOUNT_NOT_FOUND).when(firebaseAuth).deleteUser(UID);

        assertDoesNotThrow(() -> firebaseAccountService.deleteAccountIfExists(EXT_USER_ID));
    }

    @Test
    void shouldFailIfAccountCannotBeDeleted() throws Exception {
        doThrow(UNAVAILABLE).when(firebaseAuth).deleteUser(UID);

        assertDoesNotExposeUid(assertThrows(FirebaseAccountException.class,
                () -> firebaseAccountService.deleteAccountIfExists(EXT_USER_ID)));
    }
}
