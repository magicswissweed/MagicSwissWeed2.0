package com.aa.msw.auth;

import com.aa.msw.database.helpers.id.UserExtId;
import com.aa.msw.model.FirebaseAccount;
import com.google.firebase.auth.AuthErrorCode;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserInfo;
import com.google.firebase.auth.UserRecord;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.stream.Stream;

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

    private static FirebaseAccount toFirebaseAccount(UserRecord userRecord) {
        return new FirebaseAccount(
                userRecord.getEmail(),
                userRecord.isEmailVerified(),
                userRecord.getDisplayName(),
                userRecord.getPhotoUrl(),
                Stream.of(userRecord.getProviderData()).map(UserInfo::getProviderId).toList(),
                toUtcOrNullIfUnset(userRecord.getUserMetadata().getCreationTimestamp()),
                toUtcOrNullIfUnset(userRecord.getUserMetadata().getLastSignInTimestamp())
        );
    }

    private static OffsetDateTime toUtcOrNullIfUnset(long epochMillis) {
        return epochMillis == 0 ? null : Instant.ofEpochMilli(epochMillis).atOffset(ZoneOffset.UTC);
    }

    @Override
    public boolean accountExists(UserExtId extUserId) {
        return findUserRecord(extUserId).isPresent();
    }

    @Override
    public Optional<FirebaseAccount> findAccount(UserExtId extUserId) {
        return findUserRecord(extUserId).map(FirebaseAccountServiceImpl::toFirebaseAccount);
    }

    private Optional<UserRecord> findUserRecord(UserExtId extUserId) {
        try {
            return Optional.of(firebaseAuth.getUser(extUserId.getId()));
        } catch (FirebaseAuthException e) {
            if (isAccountMissing(e)) {
                return Optional.empty();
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
