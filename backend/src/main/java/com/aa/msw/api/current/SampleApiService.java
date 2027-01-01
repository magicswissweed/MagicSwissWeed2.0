package com.aa.msw.api.current;

import com.aa.msw.auth.threadlocal.UserContext;
import com.aa.msw.database.helpers.id.SpotId;
import com.aa.msw.database.repository.dao.SampleDao;
import com.aa.msw.database.repository.dao.SpotDao;
import com.aa.msw.database.repository.dao.UserToSpotDao;
import com.aa.msw.gen.api.ApiMeasurementType;
import com.aa.msw.gen.api.ApiSample;
import com.aa.msw.gen.api.ApiStationId;
import com.aa.msw.model.Sample;
import com.aa.msw.model.Spot;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class SampleApiService {

    private static final int LAST_FEW_DAYS_WINDOW = 30;

    private final SampleDao sampleDao;
    private final SpotDao spotDao;
    private final UserToSpotDao userToSpotDao;

    SampleApiService(final SampleDao sampleDao, final SpotDao spotDao, final UserToSpotDao userToSpotDao) {
        this.sampleDao = sampleDao;
        this.spotDao = spotDao;
        this.userToSpotDao = userToSpotDao;
    }

    private static ApiSample mapSample(Sample sample) {
        return new ApiSample()
                .timestamp(sample.getTimestamp())
                .value(sample.value())
                .measurementType(sample.getMeasurementType());
    }

    public Map<ApiStationId, Map<ApiMeasurementType, ApiSample>> getLatestSamplePerStationAndType(Set<ApiStationId> stationIds) {
        Map<ApiStationId, Map<ApiMeasurementType, Sample>> raw = sampleDao.getLatestSamplePerStationAndType(stationIds);
        Map<ApiStationId, Map<ApiMeasurementType, ApiSample>> mapped = new HashMap<>(raw.size());
        raw.forEach((stationId, byType) -> {
            Map<ApiMeasurementType, ApiSample> inner = new HashMap<>(byType.size());
            byType.forEach((type, sample) -> inner.put(type, mapSample(sample)));
            mapped.put(stationId, inner);
        });
        return mapped;
    }

    public Optional<List<ApiSample>> getLastFewDaysSamples(SpotId spotId, Optional<ApiMeasurementType> requestedMeasurementType) {
        return spotDao.find(spotId)
                .filter(this::isVisibleForCurrentUser)
                .map(spot -> getLastFewDaysSamples(spot.stationId(), requestedMeasurementType.orElse(spot.measurementType())));
    }

    private boolean isVisibleForCurrentUser(Spot spot) {
        return spot.isPublic() || isSpotOfCurrentUser(spot);
    }

    private boolean isSpotOfCurrentUser(Spot spot) {
        boolean isLoggedIn = UserContext.getCurrentUser() != null;
        return isLoggedIn && userToSpotDao.userHasSpot(spot.spotId());
    }

    private List<ApiSample> getLastFewDaysSamples(ApiStationId stationId, ApiMeasurementType measurementType) {
        return sampleDao.getSamplesOfLastNDays(stationId, measurementType, LAST_FEW_DAYS_WINDOW)
                .stream()
                .map(SampleApiService::mapSample)
                .toList();
    }
}
