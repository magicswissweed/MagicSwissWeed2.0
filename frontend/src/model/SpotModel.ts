import {
    ApiFlowStatusEnum,
    ApiHistoricalYears,
    ApiMeasurementType,
    ApiSample,
    ApiSpotInformationSpotTypeEnum,
    ApiStation,
    ApiStationId
} from "../gen/msw-api-ts";

export class SpotModel {
    id: string;
    name: string;
    stationId: ApiStationId;
    spotType: ApiSpotInformationSpotTypeEnum;
    isPublic: boolean;
    measurementType: ApiMeasurementType;
    minValue: number;
    maxValue: number;
    station: ApiStation;
    currentSample: ApiSample | undefined;
    currentTemperature: ApiSample | undefined;
    currentSamples: Array<ApiSample>;
    flowStatus: FlowColorEnum;
    historical: ApiHistoricalYears | undefined;
    withNotification: boolean;
    dataPending: boolean;
    notes: string | null;

    constructor(
        id: string,
        name: string,
        stationId: ApiStationId,
        spotType: ApiSpotInformationSpotTypeEnum,
        isPublic: boolean,
        measurementType: ApiMeasurementType,
        minValue: number,
        maxValue: number,
        station: ApiStation,
        currentSample: ApiSample | undefined,
        currentTemperature: ApiSample | undefined,
        currentSamples: Array<ApiSample>,
        flowStatus: FlowColorEnum,
        historical: ApiHistoricalYears | undefined,
        withNotification: boolean,
        dataPending: boolean,
        notes: string | null) {
        this.id = id;
        this.name = name;
        this.stationId = stationId;
        this.spotType = spotType;
        this.isPublic = isPublic;
        this.measurementType = measurementType;
        this.minValue = minValue;
        this.maxValue = maxValue;
        this.station = station;
        this.currentSample = currentSample;
        this.currentTemperature = currentTemperature;
        this.currentSamples = currentSamples;
        this.flowStatus = flowStatus
        this.historical = historical;
        this.withNotification = withNotification;
        this.dataPending = dataPending;
        this.notes = notes;
    }
}

export enum FlowColorEnum {
    GREEN = "green", ORANGE = "orange", RED = "red"
}

export function getFlowColorEnumFromFlowStatus(apiFlowStatus: ApiFlowStatusEnum): FlowColorEnum {
    switch (apiFlowStatus) {
        case "GOOD":
            return FlowColorEnum.GREEN
        case "TENDENCY_TO_BECOME_GOOD":
            return FlowColorEnum.ORANGE
        case "BAD":
            return FlowColorEnum.RED
    }
}
