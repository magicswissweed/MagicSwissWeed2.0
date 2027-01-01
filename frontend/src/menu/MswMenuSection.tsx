import './MswMenu.scss';
import React, {ReactNode} from "react";

interface MswMenuSectionProps {
    title: string;
    children: ReactNode;
}

export const MswMenuSection = ({title, children}: MswMenuSectionProps) => (
    <section className="menu-section">
        <h3>{title}</h3>
        {children}
    </section>
);
