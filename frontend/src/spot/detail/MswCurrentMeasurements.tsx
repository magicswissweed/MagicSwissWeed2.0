import React from "react";
import {PiRuler, PiThermometerSimple, PiWaves} from "react-icons/pi";
import {ApiMeasurementType, ApiSample} from "../../gen/msw-api-ts";
import {formatMeasurement, measurementLabel, measurementUnit} from "../../helper/ApiMeasurementTypeHelper";
import {MswIcon} from "../../icon/MswIcon";
import {FlowColorEnum, SpotModel} from "../../model/SpotModel";

const icons = {
    [ApiMeasurementType.Flow]: PiWaves,
    [ApiMeasurementType.Height]: PiRuler,
    [ApiMeasurementType.Temperature]: PiThermometerSimple
};

const flowStatusDescriptions = {
    [FlowColorEnum.GREEN]: 'Good',
    [FlowColorEnum.ORANGE]: 'Good forecast',
    [FlowColorEnum.RED]: 'Bad'
};

interface MswCurrentMeasurementsProps {
    spot: SpotModel;
    samples: Array<ApiSample>;
    selectedType: ApiMeasurementType;
    onSelect: (measurementType: ApiMeasurementType) => void;
}

export const MswCurrentMeasurements = ({spot, samples, selectedType, onSelect}: MswCurrentMeasurementsProps) => {
    if (samples.length === 1) {
        return <div className="current-measurements">
            <div className="current-measurement">{getMeasurement(samples[0])}</div>
        </div>;
    }

    return <div className="current-measurements selectable" role="group" aria-label="Measurement shown in the graph">
        {samples.map(sample =>
            <button key={sample.measurementType}
                    type="button"
                    className="current-measurement"
                    aria-pressed={sample.measurementType === selectedType}
                    onClick={() => onSelect(sample.measurementType)}>
                {getMeasurement(sample)}
            </button>
        )}
    </div>;

    function getMeasurement({measurementType, value}: ApiSample) {
        const isMainMeasurement = measurementType === spot.measurementType;
        return <>
            <span className="measurement-label">
                <MswIcon icon={icons[measurementType]}/>
                {measurementLabel(measurementType)}
            </span>
            <span className="measurement-value">
                <span className={isMainMeasurement ? spot.flowStatus : undefined}>
                    {formatMeasurement(measurementType, value)}
                </span>
                <span className="measurement-unit">{measurementUnit(measurementType)}</span>
            </span>
            {isMainMeasurement &&
                <span className="visually-hidden">{flowStatusDescriptions[spot.flowStatus]}</span>
            }
        </>;
    }
};
