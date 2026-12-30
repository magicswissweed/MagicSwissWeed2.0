import React from "react";
import {MswLoader} from "../../../../loader/MswLoader";
import {SpotModel} from "../../../../model/SpotModel";
import {fetchForecastIfAvailable, fetchLastFewDays} from "../../../../service/MeasurementsService";
import {getAcceptableRange} from "../../../../spot/getAcceptableRange";
import {useUserAuth} from "../../../../user/UserAuthContext";
import {useLoadable} from "../../../../utils/useLoadable";
import {MswForecastGraph} from "./forecast/MswForecastGraph";
import {MswLastMeasurementsGraph} from "./historical/MswLastMeasurementsGraph";

interface MswMiniGraphProps {
    spot: SpotModel;
}

export const MswMiniGraph = ({spot}: MswMiniGraphProps) => {
    // @ts-ignore
    const {user} = useUserAuth();
    const {country, externalId} = spot.stationId;

    const {status, data: forecast} = useLoadable(
        () => fetchForecastIfAvailable(user, spot.stationId, spot.measurementType),
        [country, externalId, spot.measurementType]
    );

    if (status === 'loading') {
        return <MswLoader/>;
    }
    return forecast
        ? <MswForecastGraph {...getMiniGraphProps(spot)} forecast={forecast}/>
        : <MswMiniLastMeasurementsGraph spot={spot}/>;
};

const MswMiniLastMeasurementsGraph = ({spot}: MswMiniGraphProps) => {
    // @ts-ignore
    const {user} = useUserAuth();

    const {status, data: lastFewDays} = useLoadable(
        () => fetchLastFewDays(user, spot.id, spot.measurementType),
        [spot.id, spot.measurementType, spot.currentSample?.timestamp]
    );

    if (status === 'loading') {
        return <MswLoader/>;
    }
    return <MswLastMeasurementsGraph {...getMiniGraphProps(spot)} lastFewDays={lastFewDays ?? []}/>;
};

function getMiniGraphProps(spot: SpotModel) {
    return {
        stationId: spot.stationId,
        measurementType: spot.measurementType,
        acceptableRange: getAcceptableRange(spot, spot.measurementType),
        currentSample: spot.currentSample,
        isMini: true
    };
}
