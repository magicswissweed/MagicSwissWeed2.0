import {useCallback, useEffect, useRef} from "react";
import {useLocation, useNavigate} from "react-router-dom";

export type SpotDialogView = 'detail' | 'edit' | 'delete';

interface SpotDialogEntry {
    spotId: string;
    view: SpotDialogView;
}

// Every view of the dialog is an entry in the browser history with an unchanged address.
// Closing a view means going back, so that the back button does the same as the buttons of the dialog.
export function useSpotDialogHistory() {
    const location = useLocation();
    const navigate = useNavigate();
    const entry: SpotDialogEntry | undefined = location.state?.spotDialog;

    const isGoingBack = useRef(false);
    useEffect(() => {
        isGoingBack.current = false;
    }, [location.key]);

    const open = useCallback((spotId: string, view: SpotDialogView) => {
        const currentEntry = getCurrentEntry();
        const isAlreadyOpen = currentEntry?.spotId === spotId && currentEntry.view === view;
        if (isAlreadyOpen) {
            return;
        }
        const {search, hash} = window.location;
        navigate({search, hash}, {state: {spotDialog: {spotId, view}}});
    }, [navigate]);

    const goBack = useCallback((numberOfEntries: number) => {
        const isModalFadingOut = getCurrentEntry() === undefined;
        if (isModalFadingOut || isGoingBack.current) {
            return;
        }
        isGoingBack.current = true;
        navigate(-numberOfEntries);
    }, [navigate]);

    const closeView = useCallback(() => goBack(1), [goBack]);
    const returnToOverview = useCallback(() => goBack(getCurrentEntry()?.view === 'detail' ? 1 : 2), [goBack]);

    return {entry, open, closeView, returnToOverview};
}

function getCurrentEntry(): SpotDialogEntry | undefined {
    return window.history.state?.usr?.spotDialog;
}
