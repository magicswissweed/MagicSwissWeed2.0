import './MswMeasurement.scss'
import {Component} from 'react';
import {ApiMeasurementType} from "../../../../gen/msw-api-ts";
import {SpotModel} from "../../../../model/SpotModel";
import {formatMeasurement, measurementUnit} from "../../../../helper/ApiMeasurementTypeHelper";

interface MeasurementsProps {
    spot: SpotModel
}

export class MswMeasurement extends Component<MeasurementsProps> {

    render() {
        if (!this.props.spot.currentSample) {
            return <>
                <div className="measurements pending">
                    <div className="pending-message">Data is being fetched...</div>
                </div>
            </>;
        }

        return <>
            <div className="measurements">
                <div className="measurement_row meas flow">
                    {this.getMeasurement(this.props.spot.currentSample.value)}
                </div>

                {this.props.spot.currentTemperature &&
                    <div className="measurement_row meas temp">
                        {this.getTemp(this.props.spot.currentTemperature.value)}
                    </div>
                }
            </div>
        </>;
    }

    private getMeasurement(value: number) {
        return <>
            <div className={this.props.spot.flowStatus}>{formatMeasurement(this.props.spot.measurementType, value)}</div>
            <div className="unit">
                {measurementUnit(this.props.spot.measurementType)}
            </div>
        </>;
    }

    private getTemp(temp: number) {
        return <>
            <div>{formatMeasurement(ApiMeasurementType.Temperature, temp)}</div>
            <div className="unit">{measurementUnit(ApiMeasurementType.Temperature)}</div>
        </>;
    }
}
