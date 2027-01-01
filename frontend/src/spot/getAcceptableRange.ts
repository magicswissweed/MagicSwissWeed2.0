import {ApiMeasurementType} from "../gen/msw-api-ts";
import {SpotModel} from "../model/SpotModel";
import {AcceptableRange} from "../overview/spotlist/spot/graph/base-graph/MswGraph";

export function getAcceptableRange(spot: SpotModel, measurementType: ApiMeasurementType): AcceptableRange | undefined {
    const isMainMeasurement = measurementType === spot.measurementType;
    return isMainMeasurement ? {min: spot.minValue, max: spot.maxValue} : undefined;
}
