import React from "react";
import {Button} from "react-bootstrap";
import {PiPencilSimple, PiTrash} from "react-icons/pi";
import {MswIcon} from "../../icon/MswIcon";
import {useUserAuth} from "../../user/UserAuthContext";

interface MswSpotActionsProps {
    onEdit: () => void;
    onDelete: () => void;
}

export const MswSpotActions = ({onEdit, onDelete}: MswSpotActionsProps) => {
    // @ts-ignore
    const {user} = useUserAuth();

    if (!user) {
        return null;
    }
    return <>
        <Button variant="link" className="icon" onClick={onEdit} aria-label="Edit this private spot">
            <MswIcon icon={PiPencilSimple}/>
        </Button>
        <Button variant="link" className="icon" onClick={onDelete}
                aria-label="Delete this spot from your dashboard">
            <MswIcon icon={PiTrash}/>
        </Button>
    </>;
};
