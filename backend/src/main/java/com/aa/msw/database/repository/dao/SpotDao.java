package com.aa.msw.database.repository.dao;

import com.aa.msw.database.helpers.id.SpotId;
import com.aa.msw.database.helpers.id.UserId;
import com.aa.msw.gen.api.ApiStationId;
import com.aa.msw.model.Spot;

import java.util.List;
import java.util.Set;

public interface SpotDao extends Dao<SpotId, Spot> {
    boolean isPublicSpot(SpotId spotId);

    List<Spot> getPublicSpots();

    void deletePrivateSpotsOfUser(UserId userId);

    Set<Spot> getSpotsWithStationId(ApiStationId stationId);

    /**
     * @return the ids of all stations that are referenced by at least one spot
     */
    Set<ApiStationId> getReferencedStationIds();
}
