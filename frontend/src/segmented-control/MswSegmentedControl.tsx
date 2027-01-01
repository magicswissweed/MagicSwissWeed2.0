import './MswSegmentedControl.scss'
import React from "react";
import {IconType} from "react-icons";
import {MswIcon} from "../icon/MswIcon";

export interface SegmentedControlOption<T extends string> {
    value: T,
    label: string,
    icon?: IconType
}

interface MswSegmentedControlProps<T extends string> {
    name: string,
    label: string,
    options: SegmentedControlOption<T>[],
    selectedValue: T,
    onSelect: (value: T) => void
}

export const MswSegmentedControl = <T extends string>(props: MswSegmentedControlProps<T>) => {
    const markerPosition = {
        '--option-count': props.options.length,
        '--selected-index': props.options.findIndex(option => option.value === props.selectedValue)
    } as React.CSSProperties;

    return (
        <div className="segmented-control" style={markerPosition} role="radiogroup" aria-label={props.label}>
            <span className="selected-marker"/>
            {props.options.map(option =>
                <label key={option.value} className="segmented-control-option">
                    <input
                        type="radio"
                        className="visually-hidden"
                        name={props.name}
                        value={option.value}
                        checked={props.selectedValue === option.value}
                        onChange={() => props.onSelect(option.value)}
                    />
                    <span className="segmented-control-option-content">
                        {option.icon && <MswIcon icon={option.icon}/>}
                        {option.label}
                    </span>
                </label>
            )}
        </div>
    );
};
