import './MswAddSpot.scss';
import 'react-bootstrap-typeahead/css/Typeahead.css';
import React, {useEffect, useRef, useState} from "react";
import {Button} from 'react-bootstrap';
import Modal from "react-bootstrap/Modal";
import {PiPlus} from 'react-icons/pi';
import {ApiMeasurementType, ApiSpot, ApiSpotSpotTypeEnum, ApiStation, ApiStationId, SpotsApi} from '../../gen/msw-api-ts';
import {useUserAuth} from '../../user/UserAuthContext';
import {AxiosResponse} from "axios";
import {v4 as uuid} from 'uuid';
import {authConfiguration} from "../../api/config/AuthConfiguration";
import {spotsService} from "../../service/SpotsService";
import {MswAddOrEditSpotForm} from "../MswAddOrEditUtil";
import {stationsService} from "../../service/StationsService";
import {MswIcon} from "../../icon/MswIcon";

export const MswAddSpot = () => {

    const [showAddSpotModal, setShowAddSpotModal] = useState(false);
    const handleShowAddSpotModal = () => setShowAddSpotModal(true);

    function resetValuesToDefault() {
        setSpotName("");
        setType(ApiSpotSpotTypeEnum.RiverSurf);
        setStationId(undefined);
        setMeasurementType(ApiMeasurementType.Flow);
        setMinValue(undefined);
        setMaxValue(undefined);
    }

    const handleAddSpotAndCloseModal = (e: { preventDefault: any; }) => {
        e.preventDefault();
        addSpot().then(() => {
            setIsSubmitButtonDisabled(false);
            resetValuesToDefault();
        });
    }
    const handleCancelAddSpotModal = () => {
        setShowAddSpotModal(false);
        resetValuesToDefault();
    }

    const [spotName, setSpotName] = useState("");
    const [type, setType] = useState<ApiSpotSpotTypeEnum>(ApiSpotSpotTypeEnum.RiverSurf);
    const [stationId, setStationId] = useState<ApiStationId | undefined>(undefined);
    const [measurementType, setMeasurementType] = useState<ApiMeasurementType>(ApiMeasurementType.Flow);
    const [minValue, setMinValue] = useState<number | undefined>(undefined);
    const [maxValue, setMaxValue] = useState<number | undefined>(undefined);
    const [withNotification, setWithNotification] = useState(false);
    const [stations, setStations] = useState<ApiStation[]>([])
    const [isSubmitButtonDisabled, setIsSubmitButtonDisabled] = useState(false);
    const [stationSelectionError, setStationSelectionError] = useState('');

    useEffect(() => {
        setStations(stationsService.getStations());
        stationsService.subscribe(setStations);
        return () => stationsService.unsubscribe(setStations);
    }, []);


    // @ts-ignore
    const {token} = useUserAuth();

    const formRef = useRef<HTMLFormElement | null>(null);

    async function addSpot() {
        if (!stationId) {
            setStationSelectionError('Please select a valid option.');
            return;
        } else {
            setStationSelectionError('');
        }

        setIsSubmitButtonDisabled(true);
        let config = await authConfiguration(token);
        const apiSpot: ApiSpot = {
            id: uuid(),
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
        let response: AxiosResponse<void, any> = await new SpotsApi(config).addPrivateSpot({spot: apiSpot, position: 0})
        if (response.status === 200) {
            handleCancelAddSpotModal();
            spotsService.fetchData(token);
        } else {
            alert("Sorry, it looks like we can't add that spot. Maybe the flow is not measured at this station?");
        }
    }

    let isEditMode = false;
    return <>
        <Button
            variant="link"
            className='icon'
            onClick={() => handleShowAddSpotModal()}
            aria-label="Add a new spot to your dashboard"
            title="Add a new spot to your dashboard."
        >
            <MswIcon icon={PiPlus}/>
        </Button>
        <Modal dialogClassName="add-or-edit-modal" show={showAddSpotModal} onHide={handleCancelAddSpotModal}
               scrollable={true}>
            {MswAddOrEditSpotForm(handleCancelAddSpotModal, formRef, handleAddSpotAndCloseModal, spotName, setSpotName, type, setType, setStationId, setStationSelectionError, stations, stationId, stationSelectionError, measurementType, setMeasurementType, minValue, setMinValue, maxValue, setMaxValue, withNotification, setWithNotification, isSubmitButtonDisabled, setIsSubmitButtonDisabled, isEditMode)}
        </Modal>
    </>;
}
