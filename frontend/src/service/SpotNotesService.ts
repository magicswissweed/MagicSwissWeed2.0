import {User} from "firebase/auth";
import {SpotsApi} from "../gen/msw-api-ts";
import {freshAuthConfiguration} from "../api/config/AuthConfiguration";
import {spotsService} from "./SpotsService";

export interface NotesChange {
    notes: string;
    status: 'saving' | 'saved' | 'failed';
}

type SubscriberCallback = () => void;

const SAVED_MESSAGE_DURATION_MS = 3_000;

// Holds the notes that are not yet part of the spots of the SpotsService, so that they survive closing the spot
class SpotNotesService {
    private changes = new Map<string, NotesChange>();
    private runningSaves = new Map<string, Promise<void>>();
    private subscribers: Array<SubscriberCallback> = [];

    getChange(user: User, spotId: string): NotesChange | undefined {
        return this.changes.get(this.key(user, spotId));
    }

    save(user: User, spotId: string, notes: string): void {
        const key = this.key(user, spotId);
        const change: NotesChange = {notes, status: 'saving'};
        this.setChange(key, change);

        const previousSave = this.runningSaves.get(key) ?? Promise.resolve();
        this.runningSaves.set(key, previousSave.then(() => this.send(user, spotId, change)));
    }

    async saveUnsavedNotes(user: User, spotId: string): Promise<void> {
        const key = this.key(user, spotId);
        const unsavedChange = this.changes.get(key);
        if (unsavedChange?.status === 'failed') {
            this.save(user, spotId, unsavedChange.notes);
        }
        await this.runningSaves.get(key);
        if (this.changes.get(key)?.status === 'failed') {
            throw new Error("The notes could not be saved");
        }
    }

    subscribe = (callback: SubscriberCallback) => {
        this.subscribers.push(callback);
        return () => {
            this.subscribers = this.subscribers.filter((sub) => sub !== callback);
        };
    }

    private async send(user: User, spotId: string, change: NotesChange): Promise<void> {
        const key = this.key(user, spotId);
        try {
            const config = await freshAuthConfiguration(user);
            await new SpotsApi(config).updateSpotNotes(spotId, {notes: change.notes});
            spotsService.updateNotes(spotId, change.notes);
            this.replaceIfLatest(key, change, {...change, status: 'saved'});
        } catch (e) {
            console.error("Failed to save spot notes", e);
            this.replaceIfLatest(key, change, {...change, status: 'failed'});
        }
    }

    private replaceIfLatest(key: string, change: NotesChange, replacement: NotesChange) {
        if (this.changes.get(key) !== change) {
            return;
        }
        this.setChange(key, replacement);
        if (replacement.status === 'saved') {
            setTimeout(() => this.removeIfLatest(key, replacement), SAVED_MESSAGE_DURATION_MS);
        }
    }

    private removeIfLatest(key: string, change: NotesChange) {
        if (this.changes.get(key) === change) {
            this.changes.delete(key);
            this.notifySubscribers();
        }
    }

    private setChange(key: string, change: NotesChange) {
        this.changes.set(key, change);
        this.notifySubscribers();
    }

    private notifySubscribers() {
        this.subscribers.forEach((callback) => callback());
    }

    private key(user: User, spotId: string) {
        return `${user.uid}/${spotId}`;
    }
}

export const spotNotesService = new SpotNotesService();
