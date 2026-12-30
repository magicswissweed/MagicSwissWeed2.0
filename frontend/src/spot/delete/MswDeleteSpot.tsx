import React, {useState} from "react";
import {Button} from "react-bootstrap";
import Modal from "react-bootstrap/Modal";
import {freshAuthConfiguration} from "../../api/config/AuthConfiguration";
import {SpotsApi} from "../../gen/msw-api-ts";
import {SpotModel} from "../../model/SpotModel";
import {spotsService} from "../../service/SpotsService";
import {useUserAuth} from "../../user/UserAuthContext";
import {useIsMounted} from "../../utils/useIsMounted";

interface MswDeleteSpotProps {
    spot: SpotModel;
    onCancel: () => void;
    onDeleted: () => void;
}

export const MswDeleteSpot = ({spot, onCancel, onDeleted}: MswDeleteSpotProps) => {
    // @ts-ignore
    const {user} = useUserAuth();
    const isMounted = useIsMounted();
    const [isDeleting, setIsDeleting] = useState(false);
    const [hasFailed, setHasFailed] = useState(false);

    const handleDelete = async () => {
        setIsDeleting(true);
        setHasFailed(false);
        try {
            const config = await freshAuthConfiguration(user);
            await new SpotsApi(config).deletePrivateSpot(spot.id);
        } catch (e) {
            console.error("Failed to delete spot", e);
            setHasFailed(true);
            setIsDeleting(false);
            return;
        }
        if (isMounted()) {
            onDeleted();
        }
        spotsService.deleteSpot(spot.id);
    };

    return <>
        <Modal.Header closeButton>
            <Modal.Title>Are you sure?</Modal.Title>
        </Modal.Header>
        <Modal.Body>
            You won't be able to retrieve this spot. If you need it again you will have to add a new one.
            {hasFailed && <div className="dialog-error mt-3" role="alert">
                Sorry, we couldn't delete this spot. Please try again.
            </div>}
        </Modal.Body>
        <Modal.Footer>
            <Button variant="outline-dark" onClick={onCancel}>
                Cancel
            </Button>
            <Button variant="danger" disabled={isDeleting} onClick={handleDelete}>
                Delete Spot
            </Button>
        </Modal.Footer>
    </>;
};
