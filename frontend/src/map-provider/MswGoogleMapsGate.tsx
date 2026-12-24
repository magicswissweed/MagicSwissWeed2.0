import React from "react";
import {useLoadScript} from "@react-google-maps/api";
import {useGoogleMapsConsent} from "./GoogleMapsConsentContext";
import {MswGoogleMapsConsentPlaceholder} from "./MswGoogleMapsConsentPlaceholder";

export const MswGoogleMapsGate = ({children}: { children: React.ReactNode }) => {
    const {hasConsent, giveConsent} = useGoogleMapsConsent();

    if (!hasConsent) {
        return <MswGoogleMapsConsentPlaceholder onAccept={giveConsent}/>;
    }

    return <GoogleMapsScriptLoader>{children}</GoogleMapsScriptLoader>;
};

const GoogleMapsScriptLoader = ({children}: { children: React.ReactNode }) => {
    const {isLoaded, loadError} = useLoadScript({
        googleMapsApiKey: process.env.REACT_APP_GOOGLE_MAPS_API_KEY!,
        preventGoogleFontsLoading: true,
    });

    if (loadError) return <p>Error loading maps</p>;
    if (!isLoaded) return <p>Loading maps...</p>;
    return <>{children}</>;
};
