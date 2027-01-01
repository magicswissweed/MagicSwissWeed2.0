import './Spot.scss'
import React from 'react';
import {useAutoFontSize} from './useAutoFontSize';
import {MswMeasurement} from './measurement/MswMeasurement';
import {MswMiniGraph} from "./graph/MswMiniGraph";
import {PiDotsSixVertical} from 'react-icons/pi';
import {MswIcon} from '../../../icon/MswIcon';
import {MswCountryFlag} from '../../../country/MswCountryFlag';
import {useUserAuth} from '../../../user/UserAuthContext';
import {Button} from "react-bootstrap";
import {SpotModel} from "../../../model/SpotModel";
import {useOpenSpotDetail} from "../../../spot/dialog/MswSpotDialogProvider";

interface SpotProps {
    spot: SpotModel,
    isCountryFlagShown: boolean,
    dragHandleProps: any
}

export const Spot = ({spot, isCountryFlagShown, dragHandleProps}: SpotProps) => {
    // @ts-ignore
    const {user} = useUserAuth();
    const openSpotDetail = useOpenSpotDetail();
    const spotTitleRef = useAutoFontSize<HTMLDivElement>();

    const openDetail = () => openSpotDetail(spot.id);
    const openDetailWithKeyboard = (e: React.KeyboardEvent) => {
        if (e.key === 'Enter' || e.key === ' ') {
            e.preventDefault();
            openDetail();
        }
    };

    return (
        <div className="spot">
            {user &&
                <div className="icons-container">
                    <Button
                        variant="link"
                        className="icon drag-drop-icon"
                        {...dragHandleProps}
                        aria-label="Sort the spots on your dashboard"
                    >
                        <MswIcon icon={PiDotsSixVertical}/>
                    </Button>
                </div>
            }
            <div className="spotContainer"
                 role="button"
                 tabIndex={0}
                 aria-haspopup="dialog"
                 onClick={openDetail}
                 onKeyDown={openDetailWithKeyboard}>
                <div className="spot-title" ref={spotTitleRef}>
                    {isCountryFlagShown &&
                        <span className="spot-country"><MswCountryFlag countryCode={spot.stationId.country}/>{" "}</span>
                    }
                    {spot.name}
                </div>
                <MswMeasurement spot={spot}/>
                <div className="miniGraph" style={{width: '100%', height: '100%'}}>
                    <MswMiniGraph spot={spot}/>
                </div>
            </div>
        </div>
    );
}
