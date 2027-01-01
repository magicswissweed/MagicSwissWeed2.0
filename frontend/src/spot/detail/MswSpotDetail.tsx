import './MswSpotDetail.scss';
import React, {useState} from "react";
import {PiArrowSquareOut} from "react-icons/pi";
import {ApiMeasurementType, ApiSample} from "../../gen/msw-api-ts";
import {MswCountryFlag} from "../../country/MswCountryFlag";
import {MswIcon} from "../../icon/MswIcon";
import {SpotModel} from "../../model/SpotModel";
import {useUserAuth} from "../../user/UserAuthContext";
import {MswCurrentMeasurements} from "./MswCurrentMeasurements";
import {MswRecentGraph} from "./MswRecentGraph";
import {MswYearGraph} from "./MswYearGraph";
import {MswSpotNotes} from "./MswSpotNotes";

interface MswSpotDetailProps {
    spot: SpotModel;
}

export const MswSpotDetail = ({spot}: MswSpotDetailProps) => {
    // @ts-ignore
    const {user} = useUserAuth();
    const [selectedType, setSelectedType] = useState<ApiMeasurementType>(spot.measurementType);

    const samples = putMainMeasurementFirst(spot.currentSamples, spot.measurementType);
    const selectedSample = samples.find(s => s.measurementType === selectedType) ?? samples[0];

    return (
        <div className="spot-detail">
            <p className="station-name">
                <MswCountryFlag countryCode={spot.stationId.country}/>{" "}
                {spot.station.sourceLink
                    ? <a href={spot.station.sourceLink} target="_blank" rel="noreferrer">
                        {spot.station.label}
                        <MswIcon icon={PiArrowSquareOut}/>
                    </a>
                    : spot.station.label
                }
            </p>
            {selectedSample
                ? <>
                    <MswCurrentMeasurements spot={spot}
                                            samples={samples}
                                            selectedType={selectedSample.measurementType}
                                            onSelect={setSelectedType}/>
                    <MswRecentGraph key={selectedSample.measurementType} spot={spot} currentSample={selectedSample}/>
                </>
                : <p className="graph-message">
                    There are no measurements for this new spot yet. They will show up here soon.
                </p>
            }
            {spot.historical && <MswYearGraph spot={spot} historical={spot.historical}/>}
            {user && <MswSpotNotes key={user.uid} spot={spot} user={user}/>}
        </div>
    );
};

function putMainMeasurementFirst(samples: Array<ApiSample>, mainType: ApiMeasurementType): Array<ApiSample> {
    return [
        ...samples.filter(s => s.measurementType === mainType),
        ...samples.filter(s => s.measurementType !== mainType)
    ];
}
