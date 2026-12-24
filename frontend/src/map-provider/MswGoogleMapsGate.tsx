import React from "react";
import {useLoadScript} from "@react-google-maps/api";

export const MswGoogleMapsGate = ({children}: { children: React.ReactNode }) => {
    const {isLoaded, loadError} = useLoadScript({
        googleMapsApiKey: process.env.REACT_APP_GOOGLE_MAPS_API_KEY!,
        preventGoogleFontsLoading: true,
    });

    if (loadError) return <p>Error loading maps</p>;
    if (!isLoaded) return <p>Loading maps...</p>;
    return <>{children}</>;
};
