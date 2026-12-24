package com.aa.msw.auth;

import com.aa.msw.database.helpers.id.UserExtId;
import com.aa.msw.model.FirebaseAccount;
import com.google.firebase.ErrorCode;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;

@Profile("test")
@Service
public class FirebaseAccountServiceMock implements FirebaseAccountService {

    public static final OffsetDateTime CREATED_AT = OffsetDateTime.parse("2026-01-02T03:04:05Z");
    public static final OffsetDateTime LAST_LOGIN_AT = OffsetDateTime.parse("2026-02-03T04:05:06Z");

    private final Set<String> missingAccounts = new HashSet<>();
    private boolean available = true;
    private CyclicBarrier parallelChecks = new CyclicBarrier(1);

    @Override
    public boolean accountExists(UserExtId extUserId) {
        throwIfUnavailable();
        waitForParallelChecks();
        return !missingAccounts.contains(extUserId.getId());
    }

    @Override
    public Optional<FirebaseAccount> findAccount(UserExtId extUserId) {
        throwIfUnavailable();
        if (missingAccounts.contains(extUserId.getId())) {
            return Optional.empty();
        }
        return Optional.of(new FirebaseAccount(
                "firebaseEmailOf" + extUserId.getId(),
                true,
                "nameOf" + extUserId.getId(),
                "photoUrlOf" + extUserId.getId(),
                List.of("password", "google.com"),
                CREATED_AT,
                LAST_LOGIN_AT
        ));
    }

    @Override
    public void deleteAccountIfExists(UserExtId extUserId) {
        throwIfUnavailable();
        missingAccounts.add(extUserId.getId());
    }

    public void removeAccount(String extUserId) {
        missingAccounts.add(extUserId);
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public void setNumberOfParallelChecks(int numberOfParallelChecks) {
        parallelChecks = new CyclicBarrier(numberOfParallelChecks);
    }

    public void reset() {
        missingAccounts.clear();
        available = true;
        parallelChecks = new CyclicBarrier(1);
    }

    private void waitForParallelChecks() {
        try {
            parallelChecks.await(10, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private void throwIfUnavailable() {
        if (!available) {
            throw new FirebaseAccountException(ErrorCode.UNAVAILABLE);
        }
    }
}
