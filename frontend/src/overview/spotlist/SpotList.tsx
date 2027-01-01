import './SpotList.scss';
import React, {useCallback, useEffect} from 'react';
import {SpotsApi} from '../../gen/msw-api-ts';
import {authConfiguration} from '../../api/config/AuthConfiguration';
import {useUserAuth} from '../../user/UserAuthContext';
import {Spot} from "./spot/Spot";
import {SpotModel} from "../../model/SpotModel";
import {spotsService} from "../../service/SpotsService";
import curved_arrow from '../../assets/curved_arrow.svg';
import {useAuthModal} from '../../user/AuthModalContext';
import {DragDropContext, Draggable, Droppable} from "@hello-pangea/dnd";

interface SpotListProps {
    title: string,
    spots: Array<SpotModel>,
    areCountryFlagsShown: boolean,
    isSavingNewOrderAllowed: boolean
}

export const SpotList = (props: SpotListProps) => {
    const {spots} = props;
    const {setShowSignupModal} = useAuthModal();

    // @ts-ignore
    const {user, token} = useUserAuth();

    // FIXME: is the effect only dependent on the token for the initial order? If so: move to backend for more clarity
    const saveSpotsOrdering = useCallback(async (spots: Array<SpotModel>) => {
        if (props.isSavingNewOrderAllowed) {
            let config = await authConfiguration(token);
            await new SpotsApi(config).orderSpots(
                spots
                    .filter(loc => loc.id)
                    .map(loc => loc.id!));
        }
    }, [token, props.isSavingNewOrderAllowed]); // isSavingNewOrderAllowed needs to be in dependency list, otherwise it is always true (initial state)

    useEffect(() => {
        if (user) {
            // no await, because we don't want the frontend to be blocked
            saveSpotsOrdering(spots);
        }
    }, [spots])

    const handleDrop = async (result: any) => {
        if (!result.destination) return;
        const reorderedItems = Array.from(spots);
        const [removed] = reorderedItems.splice(result.source.index, 1);
        reorderedItems.splice(result.destination.index, 0, removed);

        spotsService.reorder(reorderedItems);
    };

    return <>
        <div className="spotsContainer">
            <h2>{props.title}</h2>
            <DragDropContext onDragEnd={handleDrop}>
                <Droppable droppableId="locations-wrapper">
                    {(droppableProvided: any) => {
                        let signUpLink = <span
                            onClick={() => setShowSignupModal(true)}
                            style={{cursor: 'pointer', textDecoration: 'underline'}}>
                            sign up
                        </span>;
                        return (
                            <div {...droppableProvided.droppableProps} ref={droppableProvided.innerRef}>
                                {spots.map((spot: SpotModel, index: number) => (
                                    <Draggable key={spot.id} draggableId={spot.id!} index={index}>
                                        {(draggableProvided: any) => (
                                            <div className="draggable-container"
                                                 ref={draggableProvided.innerRef} {...draggableProvided.draggableProps}>
                                                <Spot spot={spot}
                                                      isCountryFlagShown={props.areCountryFlagsShown}
                                                      dragHandleProps={draggableProvided.dragHandleProps}/>
                                            </div>
                                        )}
                                    </Draggable>
                                ))}
                                {!user && props.title === "Riversurf" &&
                                    <div className="draggable-container">
                                        <div className="guest-message">
                                            <div className="curved-arrow">
                                                <img src={curved_arrow} alt=""/>
                                            </div>
                                            <h3>
                                                <span className='announcement'>
                                                    Wanna add your own surf spots and receive notifications?
                                                </span> Simply {signUpLink}
                                            </h3>
                                        </div>
                                    </div>
                                }
                                {droppableProvided.placeholder}
                            </div>
                        );
                    }}
                </Droppable>
            </DragDropContext>
        </div>
    </>;
}
