import React from "react";
import {Button} from "react-bootstrap";
import {useGoogleMapsConsent} from "../map-provider/GoogleMapsConsentContext";

export const MswWithdrawGoogleMapsConsent = () => {
    const {hasConsent, withdrawConsentAndReload} = useGoogleMapsConsent();

    return (
        <div className="my-2">
            {hasConsent
                ? <Button variant="msw" size="sm" onClick={withdrawConsentAndReload}>Withdraw consent</Button>
                : <em>You have currently not agreed to load Google Maps in this browser.</em>}
        </div>
    );
};
