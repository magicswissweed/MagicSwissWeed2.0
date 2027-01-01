import './MswSwitch.scss'
import React from "react";

interface MswSwitchProps {
    label: string,
    isOn: boolean,
    onToggle: (isOn: boolean) => void
}

export const MswSwitch = ({label, isOn, onToggle}: MswSwitchProps) => (
    <label className="msw-switch">
        {label}
        <input
            type="checkbox"
            role="switch"
            className="visually-hidden"
            checked={isOn}
            onChange={event => onToggle(event.target.checked)}
        />
        <span className="switch-track"/>
    </label>
);
