import React from "react";
import {Button} from "react-bootstrap";
import {ApiSample} from "../../gen/msw-api-ts";
import {MswLoader} from "../../loader/MswLoader";
import {SpotModel} from "../../model/SpotModel";
import {MswForecastGraph} from "../../overview/spotlist/spot/graph/forecast/MswForecastGraph";
import {MswLastMeasurementsGraph} from "../../overview/spotlist/spot/graph/historical/MswLastMeasurementsGraph";
import {fetchForecastIfAvailable, fetchLastFewDays} from "../../service/MeasurementsService";
import {useUserAuth} from "../../user/UserAuthContext";
import {formatTimestamp} from "../../utils/formatTimestamp";
import {useLoadable} from "../../utils/useLoadable";
import {getAcceptableRange} from "../getAcceptableRange";
import {MswZoomableGraph} from "./MswZoomableGraph";

interface MswRecentGraphProps {
    spot: SpotModel;
    currentSample: ApiSample;
}

export const MswRecentGraph = ({spot, currentSample}: MswRecentGraphProps) => {
    // @ts-ignore
    const {user} = useUserAuth();
    const {measurementType, timestamp} = currentSample;
    const {country, externalId} = spot.stationId;

    const {data: measurements, status, retry} = useLoadable(async () => {
        const [forecast, lastFewDays] = await Promise.all([
            fetchForecastIfAvailable(user, spot.stationId, measurementType),
            fetchLastFewDays(user, spot.id, measurementType)
        ]);
        return {forecast, lastFewDays};
    }, [spot.id, country, externalId, measurementType, timestamp]);

    const forecast = measurements?.forecast;

    return (
        <section>
            <div className="graph-header">
                <h3>{forecast ? 'Measured and forecast' : 'Recent measurements'}</h3>
                <p>
                    Measured {formatTimestamp(timestamp)}
                    {forecast && `, forecast ${formatTimestamp(forecast.timestamp)}`}
                </p>
            </div>
            <MswZoomableGraph className="recent">{getGraph()}</MswZoomableGraph>
        </section>
    );

    function getGraph() {
        if (status === 'loading') {
            return <MswLoader/>;
        }
        if (!measurements) {
            return <div className="graph-message" role="alert">
                <p>Couldn't load the measurements.</p>
                <Button variant="msw" onClick={retry}>Try again</Button>
            </div>;
        }

        const graphProps = {
            stationId: spot.stationId,
            measurementType,
            acceptableRange: getAcceptableRange(spot, measurementType),
            isMini: false,
            currentSample,
            lastFewDays: measurements.lastFewDays
        };
        if (measurements.forecast) {
            return <MswForecastGraph {...graphProps} forecast={measurements.forecast}/>;
        }
        if (measurements.lastFewDays.length === 0) {
            return <p className="graph-message">There are no measurements from the last 30 days.</p>;
        }
        return <MswLastMeasurementsGraph {...graphProps}/>;
    }
};
