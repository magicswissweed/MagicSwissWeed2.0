import './Spot.scss'
import React, {useEffect, useState} from 'react';
import {ApiForecast, ApiSample, ForecastApi, SampleApi, SpotsApi} from '../../../gen/msw-api-ts';
import {useAutoFontSize} from './useAutoFontSize';
import {MswEditSpot} from "../../../spot/edit/MswEditSpot";
import {MswMeasurement} from './measurement/MswMeasurement';
import {PiArrowSquareOut, PiCaretDown, PiDotsSixVertical, PiTrash} from 'react-icons/pi';
import {MswIcon} from '../../../icon/MswIcon';
import {authConfiguration} from '../../../api/config/AuthConfiguration';
import {useUserAuth} from '../../../user/UserAuthContext';
import Modal from 'react-bootstrap/Modal';
import {Button} from "react-bootstrap";
import {spotsService} from "../../../service/SpotsService";
import {MswHistoricalYearsGraph} from "./graph/historical/MswHistoricalYearsGraph";
import {MswForecastGraph} from "./graph/forecast/MswForecastGraph";
import {MswLastMeasurementsGraph} from "./graph/historical/MswLastMeasurementsGraph";
import {GraphTypeEnum} from "../../MswOverviewPage";
import {SpotModel} from "../../../model/SpotModel";
import {MswLoader} from "../../../loader/MswLoader";
import {DateTimeConverter} from "../../../service/DateTimeConverter";

interface SpotProps {
    spot: SpotModel,
    dragHandleProps: any,
    showGraphOfType: GraphTypeEnum
}

export const Spot = (props: SpotProps) => {
    // @ts-ignore
    const {token, user} = useUserAuth();

    const [showConfirmationModal, setShowConfirmationModal] = useState(false);
    const [isSpotOpen, setIsSpotOpen] = useState(false);
    const spotTitleRef = useAutoFontSize<HTMLDivElement>();

    const [forecast, setForecast] = useState<ApiForecast | undefined>(undefined);
    const [forecastLoaded, setForecastLoaded] = useState(false);

    const [lastFewDays, setLastFewDays] = useState<Array<ApiSample> | undefined>(undefined);
    const [lastFewDaysLoaded, setLastFewDaysLoaded] = useState(false);

    const [notesDraft, setNotesDraft] = useState(props.spot.notes ?? '');
    useEffect(() => {
        setNotesDraft(props.spot.notes ?? '');
    }, [props.spot.notes]);

    const shouldLoadForecast = props.showGraphOfType === GraphTypeEnum.Forecast;

    useEffect(() => {
        if (!shouldLoadForecast) return;
        let cancelled = false;
        setForecastLoaded(false);
        setForecast(undefined);
        (async () => {
            const config = await authConfiguration(token);
            try {
                const res = await new ForecastApi(config).getForecast(props.spot.stationId, props.spot.measurementType);
                if (cancelled) return;
                setForecast(DateTimeConverter.utcForecastToLocalTime(res.data));
            } catch (e: any) {
                if (cancelled) return;
                if (e?.response?.status !== 404) {
                    // no forecast for spot
                    setForecast(undefined);
                }
            } finally {
                if (!cancelled) setForecastLoaded(true);
            }
        })();
        return () => {
            cancelled = true;
        };
    }, [shouldLoadForecast, props.spot.stationId, props.spot.measurementType, token]);

    useEffect(() => {
        if (!shouldLoadForecast) return;
        let cancelled = false;
        setLastFewDays(undefined);
        // Logged-out users can't fetch a spot's recent measurements; mark it as
        // "loaded" with no data so the forecast graph just shows the forecast (as
        // before), without panning back into history.
        if (!user) {
            setLastFewDaysLoaded(true);
            return;
        }
        setLastFewDaysLoaded(false);
        (async () => {
            const config = await authConfiguration(token);
            try {
                const res = await new SampleApi(config).getLastFewDaysSamples(props.spot.id);
                if (cancelled) return;
                setLastFewDays(DateTimeConverter.utcLastFewDaysToLocalTime(res.data));
            } finally {
                if (!cancelled) setLastFewDaysLoaded(true);
            }
        })();
        return () => {
            cancelled = true;
        };
    }, [shouldLoadForecast, props.spot.id, props.spot.currentSample, token, user]);

    const handleDeleteSpotAndCloseModal = (spot: SpotModel) => deleteSpot(spot).then(handleCancelConfirmationModal);
    const handleCancelConfirmationModal = () => setShowConfirmationModal(false);
    const handleShowConfirmationModal = () => setShowConfirmationModal(true);

    return <>
        <div key={props.spot.name} className={"spot " + (isSpotOpen ? "open" : "")}>
            <div className="spot-summary">
                {getSpotSummaryContent(props.spot)}
            </div>
            {isSpotOpen &&
                <div className="collapsibleContent">
                    <div className="timestamps">
                        {props.spot.currentSample?.timestamp &&
                            <div className="forecast-timestamp">Sample
                                from: {formatTimestamp(props.spot.currentSample?.timestamp)}</div>}
                        {forecast?.timestamp &&
                            <div className="sample-timestamp">Forecast
                                from: {formatTimestamp(forecast?.timestamp)}</div>}
                    </div>
                    {getGraph(props.spot, false)}
                </div>
            }
            {isSpotOpen && user &&
                <textarea
                    className="spot-notes"
                    value={notesDraft}
                    placeholder="Add a private note about this spot — conditions, parking, tips..."
                    maxLength={1000}
                    aria-label={`Private notes for ${props.spot.name}`}
                    onChange={(e) => setNotesDraft(e.target.value)}
                    onBlur={(e) => handleSaveNotes(e.target.value)}
                />
            }
        </div>
    </>;

    function formatTimestamp(timestamp: string): string {
        const formatted = new Intl.DateTimeFormat("de-CH", {
            day: "2-digit",
            month: "2-digit",
            hour: "2-digit",
            minute: "2-digit",
            hour12: false,
        }).format(new Date(timestamp));

        return formatted.replace(",", "");
    }

    function getSpotSummaryContent(spot: SpotModel) {
        // the link to the page of the data source is provided by the backend (may be missing for some stations)
        const stationLinkUrl = spot.station.sourceLink;

        return <>
            <div className='icons-container'>
                {user &&
                    <Button
                        variant="link"
                        className={'icon drag-drop-icon'}
                        {...props.dragHandleProps}
                        aria-label="Sort the spots on your dashboard"
                    >
                        <MswIcon icon={PiDotsSixVertical}/>
                    </Button>
                }
            </div>
            <div className="spotContainer" onClick={() => setIsSpotOpen(!isSpotOpen)}>
                <div className="spot-title" ref={spotTitleRef}>
                    {spot.name}
                </div>
                <MswMeasurement spot={spot}/>
                {!isSpotOpen &&
                    <div className={"miniGraph"} style={{width: '100%', height: '100%'}}>
                        {getGraph(props.spot, true)}
                    </div>
                }
            </div>
            <div className="icons-container">
                {stationLinkUrl &&
                    <Button
                        variant="link"
                        className="icon"
                        href={stationLinkUrl}
                        target="_blank"
                        rel="noreferrer"
                        aria-label="Link to the station"
                    >
                        <MswIcon icon={PiArrowSquareOut}/>
                    </Button>
                }
                {user &&
                    <MswEditSpot spot={spot}/>
                }
                {user &&
                    <Button
                        variant="link"
                        className="icon"
                        onClick={() => handleShowConfirmationModal()}
                        aria-label="Delete this spot from your dashboard"
                    >
                        <MswIcon icon={PiTrash}/>
                    </Button>
                }
                <Modal show={showConfirmationModal} onHide={handleCancelConfirmationModal}>
                    <Modal.Header closeButton>
                        <Modal.Title>Are you sure?</Modal.Title>
                    </Modal.Header>
                    <Modal.Body>You won't be able to retrieve this spot. If you need it again you will have to add a new
                        one.</Modal.Body>
                    <Modal.Footer>
                        <Button variant="outline-dark" onClick={handleCancelConfirmationModal}>
                            Cancel
                        </Button>
                        <Button variant="danger" onClick={() => handleDeleteSpotAndCloseModal(spot)}>
                            Delete Spot
                        </Button>
                    </Modal.Footer>
                </Modal>
                <Button
                    variant="link"
                    className="collapsible-icon icon"
                    onClick={() => setIsSpotOpen(!isSpotOpen)}
                    aria-label="Toggle forecast details"
                >
                    <MswIcon icon={PiCaretDown}/>
                </Button>
            </div>
        </>
    }

    function getGraph(spot: SpotModel, isMini: boolean) {
        const graphProps = {
            stationId: spot.stationId,
            measurementType: spot.measurementType,
            acceptableRange: {min: spot.minValue, max: spot.maxValue},
            isMini
        };

        let forecastContent = <>
            <MswForecastGraph {...graphProps} currentSample={spot.currentSample} forecast={forecast} loaded={forecastLoaded}
                              lastFewDays={lastFewDays} lastFewDaysLoaded={lastFewDaysLoaded}/>
        </>;

        let lastMeasurementsContent = <>
            <MswLastMeasurementsGraph {...graphProps} currentSample={spot.currentSample} lastFewDays={lastFewDays}
                                      loaded={lastFewDaysLoaded}/>
        </>;

        let historicalYearsContent = <>
            <MswHistoricalYearsGraph {...graphProps} historical={spot.historical}/>
        </>;

        if (props.showGraphOfType === GraphTypeEnum.Forecast) {
            if (forecastLoaded) {
                return forecast ? forecastContent : lastMeasurementsContent
            } else {
                return <><MswLoader/></>;
            }
        } else {
            return <>{historicalYearsContent}</>;
        }
    }

    async function deleteSpot(spot: SpotModel) {
        let config = await authConfiguration(token);
        new SpotsApi(config).deletePrivateSpot(spot.id!); // no await to not be blocking
        spotsService.deleteSpot(spot.id!);
    }

    async function handleSaveNotes(notes: string) {
        const config = await authConfiguration(token);
        // no await to not be blocking; failures are logged only, the UI keeps the user's typed value
        new SpotsApi(config).updateSpotNotes(props.spot.id, {notes}).catch((e) => {
            console.error("Failed to save spot notes", e);
        });
        spotsService.updateNotes(props.spot.id, notes);
    }

}
