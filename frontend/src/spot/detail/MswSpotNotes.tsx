import React, {useEffect, useRef, useState, useSyncExternalStore} from "react";
import {Button} from "react-bootstrap";
import {User} from "firebase/auth";
import {SpotModel} from "../../model/SpotModel";
import {spotNotesService} from "../../service/SpotNotesService";

const MAX_LENGTH = 1000;

interface MswSpotNotesProps {
    spot: SpotModel;
    user: User;
}

export const MswSpotNotes = ({spot, user}: MswSpotNotesProps) => {
    const change = useSyncExternalStore(spotNotesService.subscribe, () => spotNotesService.getChange(user, spot.id));
    const [draft, setDraft] = useState<string | undefined>(undefined);

    const saveIfChanged = () => {
        const lastSubmittedNotes = spotNotesService.getChange(user, spot.id)?.notes ?? spot.notes ?? '';
        if (draft !== undefined && draft !== lastSubmittedNotes) {
            spotNotesService.save(user, spot.id, draft);
        }
    };

    const saveIfChangedRef = useRef(saveIfChanged);
    saveIfChangedRef.current = saveIfChanged;
    useEffect(() => () => saveIfChangedRef.current(), []);

    const notes = draft ?? change?.notes ?? spot.notes ?? '';

    return (
        <section>
            <div className="notes-header">
                <h3 id="spot-notes-title">Notes</h3>
                {change?.status === 'saved' && <span role="status">Saved</span>}
            </div>
            <textarea
                value={notes}
                placeholder="Add a private note about this spot — conditions, parking, tips..."
                maxLength={MAX_LENGTH}
                aria-labelledby="spot-notes-title"
                onChange={(e) => setDraft(e.target.value)}
                onBlur={saveIfChanged}
            />
            {change?.status === 'failed' &&
                <div className="notes-error" role="alert">
                    Couldn't save
                    <Button variant="msw" size="sm" onClick={() => spotNotesService.save(user, spot.id, notes)}>
                        Try again
                    </Button>
                </div>
            }
        </section>
    );
};
