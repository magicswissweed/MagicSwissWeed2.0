import './MswEditSpot.scss';
import 'react-bootstrap-typeahead/css/Typeahead.css';
import React, {useEffect, useRef, useState} from "react";
import {
    ApiMeasurementType,
    ApiSpot,
    ApiSpotSpotTypeEnum,
    ApiStation,
    ApiStationId,
    EditPrivateSpotRequest,
    SpotsApi
} from '../../gen/msw-api-ts';
import {useUserAuth} from '../../user/UserAuthContext';
import {AxiosResponse} from "axios";
import {freshAuthConfiguration, getFreshToken} from "../../api/config/AuthConfiguration";
import {spotNotesService} from "../../service/SpotNotesService";
import {spotsService} from "../../service/SpotsService";
import {MswAddOrEditSpotForm} from "../MswAddOrEditUtil";
import {stationsService} from "../../service/StationsService";
import {SpotModel} from "../../model/SpotModel";
import {useIsMounted} from "../../utils/useIsMounted";

// specify the properties (inputs) for the MswEditSpot component
interface MswEditSpotProps {
    spot: SpotModel;
    onCancel: () => void;
    onSaved: () => void;
}

export const MswEditSpot: React.FC<MswEditSpotProps> = ({spot, onCancel, onSaved}) => {
    const handleEditSpot = (e: { preventDefault: any; }) => {
        e.preventDefault();
        editSpot();
    }

    // define form states and use the current spot data as initial values
    const [spotName, setSpotName] = useState(spot.name || "");
    const [type, setType] = useState<ApiSpotSpotTypeEnum>(spot.spotType || ApiSpotSpotTypeEnum.RiverSurf);
    const [stationId, setStationId] = useState<ApiStationId | undefined>(spot.stationId);
    const [measurementType, setMeasurementType] = useState<ApiMeasurementType>(spot.measurementType);
    const [minValue, setMinValue] = useState<number | undefined>(spot.minValue);
    const [maxValue, setMaxValue] = useState<number | undefined>(spot.maxValue);
    const [withNotification, setWithNotification] = useState(spot.withNotification);
    const [stations, setStations] = useState<ApiStation[]>([])
    const [isSubmitButtonDisabled, setIsSubmitButtonDisabled] = useState(false);
    const [stationSelectionError, setStationSelectionError] = useState('');
    const [errorMessage, setErrorMessage] = useState('');

    useEffect(() => {
        setStations(stationsService.getStations());
        stationsService.subscribe(setStations);
        return () => stationsService.unsubscribe(setStations);
    }, []);

    // @ts-ignore
    const {user} = useUserAuth();
    const isMounted = useIsMounted();

    const formRef = useRef<HTMLFormElement | null>(null);

    async function editSpot() {
        // set potential error message if no station is selected
        if (!stationId) {
            setStationSelectionError('Please select a valid option.');
            return;
        } else {
            setStationSelectionError('');
        }

        setIsSubmitButtonDisabled(true);
        setErrorMessage('');

        // create new spot object with the updated values
        const apiSpot: ApiSpot = {
            id: spot.id,
            name: spotName,
            stationId: stationId,
            spotType: type,
            isPublic: false,
            measurementType: measurementType,
            minValue: minValue!,
            maxValue: maxValue!,
            station: stations.filter(s => s.id.country === stationId.country && s.id.externalId === stationId.externalId).pop()!,
            withNotification: withNotification
        };

        // wrap spot object in request object and send to API
        const editPrivateSpotRequest: EditPrivateSpotRequest = {
            spot: apiSpot
        };
        try {
            const willBeReplacedByPrivateCopy = spot.isPublic;
            if (willBeReplacedByPrivateCopy) {
                await spotNotesService.saveUnsavedNotes(user, spot.id);
            }
            const config = await freshAuthConfiguration(user);
            const response: AxiosResponse<void, any> = await new SpotsApi(config).editPrivateSpot(spot.id, editPrivateSpotRequest);
            if (response.status !== 200) {
                showError("Sorry, it looks like we can't update that spot. Maybe the flow is not measured at this station?");
                return;
            }
        } catch (e) {
            console.error("Failed to edit spot", e);
            showError("Sorry, we couldn't save your changes. Please try again.");
            return;
        }

        try {
            await spotsService.fetchData(await getFreshToken(user));
        } catch (e) {
            console.error("Failed to refetch the spots", e);
        }
        if (isMounted()) {
            onSaved();
        }
    }

    function showError(message: string) {
        setErrorMessage(message);
        setIsSubmitButtonDisabled(false);
    }

    let isEditMode = true;
    return MswAddOrEditSpotForm(
        onCancel,
        formRef,
        handleEditSpot,
        spotName,
        setSpotName,
        type,
        setType,
        setStationId,
        setStationSelectionError,
        stations,
        stationId,
        stationSelectionError,
        measurementType,
        setMeasurementType,
        minValue,
        setMinValue,
        maxValue,
        setMaxValue,
        withNotification,
        setWithNotification,
        isSubmitButtonDisabled,
        setIsSubmitButtonDisabled,
        isEditMode,
        errorMessage);
}
