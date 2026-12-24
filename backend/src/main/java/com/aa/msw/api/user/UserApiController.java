package com.aa.msw.api.user;

import com.aa.msw.auth.FirebaseAccountException;
import com.aa.msw.auth.threadlocal.UserContext;
import com.aa.msw.gen.api.ApiUserDataExport;
import com.aa.msw.gen.api.UserApi;
import com.aa.msw.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserApiController implements UserApi {
    private static final Logger LOG = LoggerFactory.getLogger(UserApiController.class);

    private final UserApiService userApiService;
    private final UserDataExportApiService userDataExportApiService;

    public UserApiController(UserApiService userApiService, UserDataExportApiService userDataExportApiService) {
        this.userApiService = userApiService;
        this.userDataExportApiService = userDataExportApiService;
    }

    @Override
    public ResponseEntity<Void> registerUser() {
        // User should already be registered by Interceptor. So here we only need to check if this worked.
        User domainUser = UserContext.getCurrentUser();
        boolean isUserPresent = userApiService.isUserPresent(domainUser);
        return isUserPresent ?
                new ResponseEntity<>(HttpStatus.OK) :
                new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<Void> deleteUser() {
        try {
            userApiService.deleteUser(UserContext.getCurrentUser());
        } catch (FirebaseAccountException e) {
            LOG.error("Could not delete the Firebase account of a user", e);
            return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
        }
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ApiUserDataExport> exportUserData() {
        try {
            return ResponseEntity.ok()
                    .cacheControl(CacheControl.noStore())
                    .body(userDataExportApiService.exportDataOfCurrentUser());
        } catch (FirebaseAccountException e) {
            LOG.error("Could not load the Firebase account of a user for the data export", e);
            return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }
}
