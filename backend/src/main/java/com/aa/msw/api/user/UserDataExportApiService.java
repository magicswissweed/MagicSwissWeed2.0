package com.aa.msw.api.user;

import com.aa.msw.auth.FirebaseAccountException;
import com.aa.msw.auth.FirebaseAccountService;
import com.aa.msw.auth.threadlocal.UserContext;
import com.aa.msw.database.helpers.UserToSpot;
import com.aa.msw.database.repository.dao.NotificationDao;
import com.aa.msw.database.repository.dao.SpotDao;
import com.aa.msw.database.repository.dao.UserToSpotDao;
import com.aa.msw.gen.api.ApiExportedAccount;
import com.aa.msw.gen.api.ApiExportedFirebaseAccount;
import com.aa.msw.gen.api.ApiExportedSpot;
import com.aa.msw.gen.api.ApiUserDataExport;
import com.aa.msw.model.FirebaseAccount;
import com.aa.msw.model.NotificationSubscription;
import com.aa.msw.model.Spot;
import com.aa.msw.model.User;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

@Service
public class UserDataExportApiService {
    private final UserToSpotDao userToSpotDao;
    private final SpotDao spotDao;
    private final NotificationDao notificationDao;
    private final FirebaseAccountService firebaseAccountService;

    public UserDataExportApiService(UserToSpotDao userToSpotDao, SpotDao spotDao, NotificationDao notificationDao, FirebaseAccountService firebaseAccountService) {
        this.userToSpotDao = userToSpotDao;
        this.spotDao = spotDao;
        this.notificationDao = notificationDao;
        this.firebaseAccountService = firebaseAccountService;
    }

    public ApiUserDataExport exportDataOfCurrentUser() throws FirebaseAccountException {
        User user = UserContext.getCurrentUser();
        return new ApiUserDataExport(
                OffsetDateTime.now(ZoneOffset.UTC),
                new ApiExportedAccount(user.externalId().getId()).email(user.email()),
                getSpotsOfCurrentUser(),
                getPushTokens(user))
                .firebaseAccount(getFirebaseAccountOrNullIfMissing(user));
    }

    private ApiExportedFirebaseAccount getFirebaseAccountOrNullIfMissing(User user) {
        return firebaseAccountService.findAccount(user.externalId())
                .map(UserDataExportApiService::toApiExportedFirebaseAccount)
                .orElse(null);
    }

    private List<ApiExportedSpot> getSpotsOfCurrentUser() {
        return userToSpotDao.getUserToSpotOrdered().stream()
                .map(this::toApiExportedSpotIfNotDeletedMeanwhile)
                .flatMap(Optional::stream)
                .toList();
    }

    private Optional<ApiExportedSpot> toApiExportedSpotIfNotDeletedMeanwhile(UserToSpot userToSpot) {
        return spotDao.find(userToSpot.spotId())
                .map(spot -> toApiExportedSpot(spot, userToSpot));
    }

    private List<String> getPushTokens(User user) {
        return notificationDao.getSubscriptionsForUser(user.userId()).stream()
                .map(NotificationSubscription::subscriptionToken)
                .toList();
    }

    private static ApiExportedFirebaseAccount toApiExportedFirebaseAccount(FirebaseAccount account) {
        return new ApiExportedFirebaseAccount(account.isEmailVerified(), account.loginMethods())
                .email(account.email())
                .name(account.name())
                .photoUrl(account.photoUrl())
                .createdAt(account.createdAt())
                .lastLoginAt(account.lastLoginAt());
    }

    private static ApiExportedSpot toApiExportedSpot(Spot spot, UserToSpot userToSpot) {
        return new ApiExportedSpot(
                spot.name(),
                ApiExportedSpot.SpotTypeEnum.valueOf(spot.type().name()),
                spot.stationId(),
                spot.measurementType(),
                spot.minValue(),
                spot.maxValue(),
                spot.isPublic(),
                userToSpot.position(),
                userToSpot.withNotification()
        ).notes(userToSpot.notes());
    }
}
