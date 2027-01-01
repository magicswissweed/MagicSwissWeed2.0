import './MswInstallHint.scss';
import React from "react";
import {Button} from "react-bootstrap";
import {PiBellRinging} from "react-icons/pi";
import {MswIcon} from "../icon/MswIcon";

export const MswInstallHint = ({onInstall}: { onInstall: () => void }) => (
    <div className="install-hint">
        <span className="install-hint-icon"><MswIcon icon={PiBellRinging}/></span>
        <div className="install-hint-text">
            <div className="install-hint-title">Get notifications</div>
            Install this site as an app on your mobile device.
        </div>
        <Button variant="msw" size="sm" onClick={onInstall}>Install</Button>
    </div>
);
