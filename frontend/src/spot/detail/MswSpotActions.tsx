import React from "react";
import {Button} from "react-bootstrap";
import {PiArrowSquareOut, PiPencilSimple, PiTrash} from "react-icons/pi";
import {MswIcon} from "../../icon/MswIcon";
import {SpotModel} from "../../model/SpotModel";
import {useUserAuth} from "../../user/UserAuthContext";

interface MswSpotActionsProps {
    spot: SpotModel;
    onEdit: () => void;
    onDelete: () => void;
}

export const MswSpotActions = ({spot, onEdit, onDelete}: MswSpotActionsProps) => {
    // @ts-ignore
    const {user} = useUserAuth();
    const stationLinkUrl = spot.station.sourceLink;

    return <>
        {stationLinkUrl &&
            <Button variant="link" className="icon" href={stationLinkUrl} target="_blank" rel="noreferrer"
                    aria-label="Link to the station">
                <MswIcon icon={PiArrowSquareOut}/>
            </Button>
        }
        {user && <>
            <Button variant="link" className="icon" onClick={onEdit} aria-label="Edit this private spot">
                <MswIcon icon={PiPencilSimple}/>
            </Button>
            <Button variant="link" className="icon" onClick={onDelete}
                    aria-label="Delete this spot from your dashboard">
                <MswIcon icon={PiTrash}/>
            </Button>
        </>}
    </>;
};
