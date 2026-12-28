import "./MswGoogleMapsConsentPlaceholder.scss";
import React from "react";
import {Button} from "react-bootstrap";
import {Link} from "react-router-dom";

export const MswGoogleMapsConsentPlaceholder = ({onAccept}: { onAccept: () => void }) => (
    <div className="google-maps-consent-placeholder">
        <p className="fw-bold">Show map with Google Maps?</p>
        <p>
            Loading the map sends your IP address to Google, possibly also to the USA. Google may store data in your
            browser. We remember your choice in this browser. You can withdraw it at any time in our{" "}
            <Link to="/privacy" target="_blank">Privacy Policy</Link>.
        </p>
        <Button variant="msw" onClick={onAccept}>Show map</Button>
    </div>
);
