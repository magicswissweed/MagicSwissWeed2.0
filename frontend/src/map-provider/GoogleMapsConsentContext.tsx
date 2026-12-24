import React, {createContext, useContext, useState} from "react";

const CONSENT_DATE_STORAGE_KEY = "googleMapsConsentDate";

type GoogleMapsConsentContextType = {
    hasConsent: boolean;
    giveConsent: () => void;
    withdrawConsentAndReload: () => void;
};

const GoogleMapsConsentContext = createContext<GoogleMapsConsentContextType | undefined>(undefined);

export const GoogleMapsConsentProvider = ({children}: { children: React.ReactNode }) => {
    const [hasConsent, setHasConsent] = useState(() => localStorage.getItem(CONSENT_DATE_STORAGE_KEY) !== null);

    const giveConsent = () => {
        localStorage.setItem(CONSENT_DATE_STORAGE_KEY, new Date().toISOString());
        setHasConsent(true);
    };

    const withdrawConsentAndReload = () => {
        localStorage.removeItem(CONSENT_DATE_STORAGE_KEY);
        window.location.reload();
    };

    return (
        <GoogleMapsConsentContext.Provider value={{hasConsent, giveConsent, withdrawConsentAndReload}}>
            {children}
        </GoogleMapsConsentContext.Provider>
    );
};

export const useGoogleMapsConsent = () => {
    const ctx = useContext(GoogleMapsConsentContext);
    if (!ctx) {
        throw new Error("useGoogleMapsConsent must be used inside GoogleMapsConsentProvider");
    }
    return ctx;
};
