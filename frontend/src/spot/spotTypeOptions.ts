import {ApiSpotSpotTypeEnum} from "../gen/msw-api-ts";
import {SegmentedControlOption} from "../segmented-control/MswSegmentedControl";

export const SPOT_TYPE_OPTIONS: SegmentedControlOption<ApiSpotSpotTypeEnum>[] = [
    {value: ApiSpotSpotTypeEnum.RiverSurf, label: 'Riversurf'},
    {value: ApiSpotSpotTypeEnum.BungeeSurf, label: 'Bungeesurf'},
];
