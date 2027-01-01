import {ApiMeasurementType} from "../gen/msw-api-ts";
import {formatValue} from "../utils/formatValue";

export function measurementLabel(measurementType?: ApiMeasurementType): string {
    switch (measurementType) {
        case ApiMeasurementType.Height:
            return 'Height';
        case ApiMeasurementType.Temperature:
            return 'Temperature';
        default:
            return 'Flow';
    }
}

export function measurementUnit(measurementType: ApiMeasurementType): string {
    switch (measurementType) {
        case ApiMeasurementType.Height:
            return 'cm';
        case ApiMeasurementType.Temperature:
            return '°C';
        default:
            return 'm³/s';
    }
}

export function formatMeasurement(measurementType: ApiMeasurementType, value: number): string {
    return measurementType === ApiMeasurementType.Temperature ? value.toFixed(1) : formatValue(value);
}
