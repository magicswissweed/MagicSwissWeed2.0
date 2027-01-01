import './MswMenu.scss';
import React from "react";
import {IconType} from "react-icons";
import {PiArrowSquareOut, PiCaretRight} from "react-icons/pi";
import {Link} from "react-router-dom";
import {MswIcon} from "../icon/MswIcon";

interface MenuItemInformation {
    icon: IconType;
    label: string;
    description?: string;
    errorMessage?: string;
}

interface MenuItemContentProps extends MenuItemInformation {
    trailingIcon: IconType;
}

interface MswMenuButtonProps extends MenuItemInformation {
    onClick: () => void;
    isDisabled?: boolean;
    isDangerous?: boolean;
}

interface MswMenuExternalLinkProps extends MenuItemInformation {
    href: string;
}

interface MswMenuPageLinkProps extends MenuItemInformation {
    to: string;
    onClick: () => void;
}

export const MswMenuButton = ({onClick, isDisabled, isDangerous, ...content}: MswMenuButtonProps) => (
    <button type="button"
            className={`menu-item ${isDangerous ? 'dangerous' : ''}`}
            onClick={onClick}
            disabled={isDisabled}>
        <MenuItemContent {...content} trailingIcon={PiCaretRight}/>
    </button>
);

export const MswMenuExternalLink = ({href, ...content}: MswMenuExternalLinkProps) => (
    <a className="menu-item" href={href} target="_blank" rel="noreferrer">
        <MenuItemContent {...content} trailingIcon={PiArrowSquareOut}/>
    </a>
);

export const MswMenuPageLink = ({to, onClick, ...content}: MswMenuPageLinkProps) => (
    <Link className="menu-item" to={to} onClick={onClick}>
        <MenuItemContent {...content} trailingIcon={PiCaretRight}/>
    </Link>
);

export const MenuItemContent = ({icon, label, description, errorMessage, trailingIcon}: MenuItemContentProps) => (
    <>
        <span className="menu-item-icon"><MswIcon icon={icon}/></span>
        <span className="menu-item-text">
            <span className="menu-item-label">{label}</span>
            {description && <span className="menu-item-description">{description}</span>}
            {errorMessage && <span className="menu-item-error" role="alert">{errorMessage}</span>}
        </span>
        <span className="menu-item-trailing-icon"><MswIcon icon={trailingIcon}/></span>
    </>
);
