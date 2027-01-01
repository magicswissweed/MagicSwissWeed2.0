import './MswSpotMap.scss';
import React, {useState} from "react";
import {ApiSpotSpotTypeEnum} from "../../../gen/msw-api-ts";
import {MswSpotMapPerCategory} from "./per-category/MswSpotMapPerCategory";
import {SpotModel} from "../../../model/SpotModel";
import {MswGoogleMapsGate} from "../../../map-provider/MswGoogleMapsGate";
import {MswSegmentedControl} from "../../../segmented-control/MswSegmentedControl";
import {SPOT_TYPE_OPTIONS} from "../../../spot/spotTypeOptions";

interface MswSpotMapProps {
    riverSurfSpots: Array<SpotModel>,
    bungeeSurfSpots: Array<SpotModel>
}

export const MswSpotMap: React.FC<MswSpotMapProps> = ({riverSurfSpots, bungeeSurfSpots}: MswSpotMapProps) => {
    const [selectedCategory, setSelectedCategory] = useState<ApiSpotSpotTypeEnum>(ApiSpotSpotTypeEnum.RiverSurf);
    const [isMapLoaded, setIsMapLoaded] = useState(false);

    const hasBothCategories = riverSurfSpots.length > 0 && bungeeSurfSpots.length > 0;
    const onlyAvailableCategory = bungeeSurfSpots.length > 0 ?
        ApiSpotSpotTypeEnum.BungeeSurf : ApiSpotSpotTypeEnum.RiverSurf;
    const shownCategory = hasBothCategories ? selectedCategory : onlyAvailableCategory;

    return (
        <div className='map-including-switch-container'>
            <div className="map-container">
                <MswGoogleMapsGate>
                    <MswSpotMapPerCategory
                        spots={shownCategory === ApiSpotSpotTypeEnum.RiverSurf ? riverSurfSpots : bungeeSurfSpots}
                        onMapLoaded={() => setIsMapLoaded(true)}
                    />
                </MswGoogleMapsGate>
            </div>

            {isMapLoaded && hasBothCategories &&
                <div className="spot-category-switch">
                    <MswSegmentedControl
                        name="spot-category"
                        label="Spots shown on the map"
                        options={SPOT_TYPE_OPTIONS}
                        selectedValue={selectedCategory}
                        onSelect={setSelectedCategory}
                    />
                </div>
            }
        </div>
    );
};
