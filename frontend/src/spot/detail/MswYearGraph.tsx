import React from "react";
import {ApiHistoricalYears, ApiMeasurementType} from "../../gen/msw-api-ts";
import {measurementLabel, measurementUnit} from "../../helper/ApiMeasurementTypeHelper";
import {SpotModel} from "../../model/SpotModel";
import {MswHistoricalYearsGraph} from "../../overview/spotlist/spot/graph/historical/MswHistoricalYearsGraph";
import {getAcceptableRange} from "../getAcceptableRange";

interface MswYearGraphProps {
    spot: SpotModel;
    historical: ApiHistoricalYears;
}

const HISTORICAL_TYPE = ApiMeasurementType.Flow;

export const MswYearGraph = ({spot, historical}: MswYearGraphProps) => (
    <section>
        <div className="graph-header">
            <h3>This year compared</h3>
            <p>{measurementLabel(HISTORICAL_TYPE)} in {measurementUnit(HISTORICAL_TYPE)}</p>
        </div>
        <div className="graph year">
            <MswHistoricalYearsGraph stationId={spot.stationId}
                                     measurementType={HISTORICAL_TYPE}
                                     acceptableRange={getAcceptableRange(spot, HISTORICAL_TYPE)}
                                     historical={historical}/>
        </div>
    </section>
);
