import {isAxiosError} from "axios";
import {User} from "firebase/auth";
import {ApiForecast, ApiMeasurementType, ApiSample, ApiStationId, ForecastApi, SampleApi} from "../gen/msw-api-ts";
import {freshAuthConfiguration} from "../api/config/AuthConfiguration";
import {DateTimeConverter} from "./DateTimeConverter";

export async function fetchForecastIfAvailable(user: User | null, stationId: ApiStationId, measurementType: ApiMeasurementType): Promise<ApiForecast | undefined> {
    const config = await freshAuthConfiguration(user);
    try {
        const response = await new ForecastApi(config).getForecast(stationId, measurementType);
        return DateTimeConverter.utcForecastToLocalTime(response.data);
    } catch (e) {
        const hasNoForecast = isAxiosError(e) && e.response?.status === 404;
        if (hasNoForecast) {
            return undefined;
        }
        throw e;
    }
}

export async function fetchLastFewDays(user: User | null, spotId: string, measurementType: ApiMeasurementType): Promise<Array<ApiSample>> {
    const config = await freshAuthConfiguration(user);
    const response = await new SampleApi(config).getLastFewDaysSamples(spotId, measurementType);
    return DateTimeConverter.utcApiSamplesToLocalTime(response.data);
}
