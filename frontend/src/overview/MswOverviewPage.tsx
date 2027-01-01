import "./MswOverviewPage.scss";
import "./MswPullToRefresh.scss";
import React, {useEffect, useMemo, useState} from "react";
import {MswHeader} from '../header/MswHeader';
import {MswFooter} from '../footer/MswFooter';
import {SpotList} from './spotlist/SpotList'
import {MswLoader} from '../loader/MswLoader';
import {useUserAuth} from '../user/UserAuthContext';
import {spotsService} from "../service/SpotsService";
import {Toast, ToastContainer} from "react-bootstrap";
import {MswSpotMap} from "./map/spot-map/MswSpotMap";
import {FlowColorEnum, SpotModel} from "../model/SpotModel";
import {stationsService} from "../service/StationsService";
import {FlowStatusFilterChips} from "./filter/FlowStatusFilterChips";
import {MswAddSpot} from "../spot/add/MswAddSpot";
import {MswSpotDialogProvider} from "../spot/dialog/MswSpotDialogProvider";
import PullToRefresh from "pulltorefreshjs";
import {isIosPwa} from "../utils/deviceDetection";

const stylesAreInMswPullToRefreshScss = () => '';

function isNotEmpty(array: Array<any> | undefined) {
    return array && array.length > 0;
}

function isDragHandle(target: EventTarget) {
    return target instanceof Element && target.closest('[data-rfd-drag-handle-draggable-id]') !== null;
}

function keepIndicatorUntilPageIsReplaced() {
    const maxReloadDurationMs = 10_000;
    return new Promise<void>(resolve => setTimeout(resolve, maxReloadDurationMs));
}

export const MswOverviewPage = () => {
    const [spots, setSpots] = useState<Array<SpotModel>>([]);
    const [selectedFlowStatuses, setSelectedFlowStatuses] = useState([FlowColorEnum.GREEN, FlowColorEnum.ORANGE, FlowColorEnum.RED]);
    const [isLoading, setIsLoading] = useState(true);
    const [showOfflineMessage, setShowOfflineMessage] = useState(false);

    const filteredSpots = useMemo(
        () =>
            spots.filter(spot =>
                selectedFlowStatuses.includes(spot.flowStatus)
            ),
        [spots, selectedFlowStatuses]
    );

    const areAllFlowStatusEnumsSelected = useMemo(
        () => selectedFlowStatuses.length === 3,
        [selectedFlowStatuses]
    );

    const hasSpotsInSeveralCountries = useMemo(
        () => new Set(spots.map(spot => spot.stationId.country)).size > 1,
        [spots]
    );

    // @ts-ignore
    const {user, token} = useUserAuth();

    useEffect(() => {
        // Wait until Firebase has resolved the auth state (user is either null or non-null)
        const authResolved = user !== undefined;

        // Only fetch once when auth state is known
        if (authResolved) {
            spotsService.fetchData(token);
        }
    }, [user, token]);

    useEffect(() => {
        const updateSpots = (newSpots: SpotModel[]) => {
            setSpots(newSpots);
            setIsLoading(false);
        };
        spotsService.subscribe(updateSpots);

        return () => spotsService.unsubscribe(updateSpots);
    }, []);

    // initial loading
    useEffect(() => {
        stationsService.fetchData();
    }, []);

    // Initialize pull-to-refresh for iOS PWA
    useEffect(() => {
        if (isIosPwa()) {
            let hasTouchStartedOnDragHandle = false;
            const rememberTouchStart = (event: TouchEvent) => {
                const firstFinger = event.touches[0];
                hasTouchStartedOnDragHandle = isDragHandle(firstFinger.target);
            };
            const beforePullToRefresh = {capture: true};
            window.addEventListener('touchstart', rememberTouchStart, beforePullToRefresh);

            const isPullAllowed = () => window.scrollY <= 0 && !hasTouchStartedOnDragHandle;

            const appWithoutModals = '.App';
            const ptr = PullToRefresh.init({
                mainElement: '.App',
                triggerElement: appWithoutModals,
                shouldPullToRefresh: isPullAllowed,
                getStyles: stylesAreInMswPullToRefreshScss,
                onRefresh() {
                    if (!isPullAllowed()) {
                        return;
                    }
                    if (!navigator.onLine) {
                        setShowOfflineMessage(true);
                        return;
                    }
                    window.location.reload();
                    return keepIndicatorUntilPageIsReplaced();
                },
                instructionsPullToRefresh: 'Pull down to refresh',
                instructionsReleaseToRefresh: 'Release to refresh',
                instructionsRefreshing: 'Refreshing...',
                distThreshold: 60,
                distMax: 80,
                distReload: 50,
                // resistance: 2.5
            });

            return () => {
                ptr.destroy();
                window.removeEventListener('touchstart', rememberTouchStart, beforePullToRefresh);
            };
        }
    }, []);

    return <>
        <MswSpotDialogProvider spots={spots}>
            <div className="App">
                <MswHeader/>
                {isLoading ? (
                    <MswLoader />
                ) : spots.length > 0 ? (
                    getContent()
                ) : (
                    <div className="no-spots-message-container">
                        <div>No spots saved.</div>
                        <div className="add-spot-link">Add a new spot <MswAddSpot/></div>
                    </div>
                )}
                <MswFooter/>
            </div>
        </MswSpotDialogProvider>
        <ToastContainer position="top-center" containerPosition="fixed" className="p-3">
            <Toast show={showOfflineMessage} onClose={() => setShowOfflineMessage(false)} delay={3000} autohide
                   bg="dark">
                <Toast.Body className="text-white text-center">You are offline.</Toast.Body>
            </Toast>
        </ToastContainer>
    </>;

    function getContent() {
        let riverSurfSpots = filteredSpots.filter(l => l.spotType === "RIVER_SURF");
        let bungeeSurfSpots = filteredSpots.filter(l => l.spotType === "BUNGEE_SURF");
        return <>
            <FlowStatusFilterChips
                initialSelected={selectedFlowStatuses}
                onChange={statuses => {
                    setSelectedFlowStatuses(statuses);
                }}
            />
            <div className="spots-and-map">
                <div className="surfspots">
                    {filteredSpots.length === 0 &&
                        <p className="no-matching-spots-message" role="status">
                            No spots match the selected filter.
                        </p>}
                    {isNotEmpty(riverSurfSpots) &&
                        <SpotList title="Riversurf" spots={riverSurfSpots}
                                  areCountryFlagsShown={hasSpotsInSeveralCountries}
                                  isSavingNewOrderAllowed={areAllFlowStatusEnumsSelected}/>}
                    {isNotEmpty(bungeeSurfSpots) &&
                        <SpotList title="Bungeesurf" spots={bungeeSurfSpots}
                                  areCountryFlagsShown={hasSpotsInSeveralCountries}
                                  isSavingNewOrderAllowed={areAllFlowStatusEnumsSelected}/>}
                </div>
                <MswSpotMap riverSurfSpots={riverSurfSpots} bungeeSurfSpots={bungeeSurfSpots}/>
            </div>
        </>;
    }
}
