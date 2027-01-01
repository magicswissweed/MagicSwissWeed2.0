import './MswSpotDialog.scss';
import React, {createContext, ReactNode, useCallback, useContext, useEffect, useRef} from "react";
import {Button} from "react-bootstrap";
import Modal from "react-bootstrap/Modal";
import {PiX} from "react-icons/pi";
import {MswIcon} from "../../icon/MswIcon";
import {SpotModel} from "../../model/SpotModel";
import {useUserAuth} from "../../user/UserAuthContext";
import {MswDeleteSpot} from "../delete/MswDeleteSpot";
import {MswSpotActions} from "../detail/MswSpotActions";
import {MswSpotDetail} from "../detail/MswSpotDetail";
import {MswEditSpot} from "../edit/MswEditSpot";
import {SpotDialogView, useSpotDialogHistory} from "./useSpotDialogHistory";

type OpenSpotDetail = (spotId: string) => void;

const SpotDialogContext = createContext<OpenSpotDetail | undefined>(undefined);

export function useOpenSpotDetail(): OpenSpotDetail {
    const openSpotDetail = useContext(SpotDialogContext);
    if (openSpotDetail === undefined) {
        throw new Error('useOpenSpotDetail must be used within a MswSpotDialogProvider');
    }
    return openSpotDetail;
}

const dialogClassNames: Record<SpotDialogView, string> = {
    detail: 'spot-detail-modal',
    edit: 'add-or-edit-modal',
    delete: ''
};

interface MswSpotDialogProviderProps {
    spots: Array<SpotModel>;
    children: ReactNode;
}

export const MswSpotDialogProvider = ({spots, children}: MswSpotDialogProviderProps) => {
    // @ts-ignore
    const {user} = useUserAuth();
    const {entry, open, closeView, returnToOverview} = useSpotDialogHistory();
    const wasOpenedWithKeyboard = useRef(false);
    const openSpotDetail = useCallback((spotId: string) => {
        wasOpenedWithKeyboard.current = document.activeElement?.matches(':focus-visible') ?? false;
        open(spotId, 'detail');
    }, [open]);

    const spot = spots.find(s => s.id === entry?.spotId);
    const openDialog = spot && entry && {spot, view: user ? entry.view : 'detail'};
    const shownDialog = useKeepWhileFadingOut(openDialog);

    const hasShownSpotVanished = entry !== undefined && spot === undefined && shownDialog?.spot.id === entry.spotId;
    useEffect(() => {
        if (hasShownSpotVanished) {
            returnToOverview();
        }
    }, [hasShownSpotVanished, entry, returnToOverview]);

    const modalRef = useRef<any>(null);
    const view = openDialog?.view;
    useEffect(() => {
        const dialogElement: HTMLElement | undefined = modalRef.current?.dialog;
        if (view && !dialogElement?.contains(document.activeElement)) {
            dialogElement?.focus();
        }
    }, [view]);

    const restoreFocusOptions = {preventScroll: true, focusVisible: wasOpenedWithKeyboard.current};

    return (
        <SpotDialogContext.Provider value={openSpotDetail}>
            {children}
            <Modal ref={modalRef}
                   show={openDialog !== undefined}
                   onHide={closeView}
                   dialogClassName={shownDialog && dialogClassNames[shownDialog.view]}
                   restoreFocusOptions={restoreFocusOptions}
                   aria-label={shownDialog?.spot.name}
                   scrollable>
                {shownDialog && getContent(shownDialog.spot, shownDialog.view)}
            </Modal>
        </SpotDialogContext.Provider>
    );

    function getContent(spot: SpotModel, view: SpotDialogView) {
        switch (view) {
            case 'edit':
                return <MswEditSpot key={spot.id} spot={spot} onCancel={closeView} onSaved={returnToOverview}/>;
            case 'delete':
                return <MswDeleteSpot key={spot.id} spot={spot} onCancel={closeView} onDeleted={returnToOverview}/>;
            case 'detail':
                return <>
                    <Modal.Header className="spot-detail-header">
                        <Modal.Title as="h2">{spot.name}</Modal.Title>
                        <MswSpotActions onEdit={() => open(spot.id, 'edit')}
                                        onDelete={() => open(spot.id, 'delete')}/>
                        <Button variant="link" className="icon" onClick={closeView} aria-label="Close">
                            <MswIcon icon={PiX}/>
                        </Button>
                    </Modal.Header>
                    <Modal.Body>
                        <MswSpotDetail key={spot.id} spot={spot}/>
                    </Modal.Body>
                </>;
        }
    }
};

function useKeepWhileFadingOut<T>(value: T | undefined): T | undefined {
    const lastDefined = useRef(value);
    if (value !== undefined) {
        lastDefined.current = value;
    }
    return lastDefined.current;
}
