import './MswMenu.scss';
import React, {ReactNode} from "react";
import {IconType} from "react-icons";
import {PiCaretDown} from "react-icons/pi";
import {MenuItemContent} from "./MswMenuItem";

interface MswExpandableMenuProps {
    icon: IconType;
    label: string;
    children: ReactNode;
}

export const MswExpandableMenu = ({icon, label, children}: MswExpandableMenuProps) => (
    <details className="menu-list expandable-menu">
        <summary className="menu-item">
            <MenuItemContent icon={icon} label={label} trailingIcon={PiCaretDown}/>
        </summary>
        {children}
    </details>
);
