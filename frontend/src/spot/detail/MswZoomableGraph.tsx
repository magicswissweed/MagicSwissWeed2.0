import React, {ReactNode, useEffect, useRef, useState} from "react";
import {isMac} from "../../utils/deviceDetection";

const HINT_DURATION_MS = 1_200;

const preventZoomingPage = (e: WheelEvent) => e.preventDefault();
const hideFromPlotly = (e: WheelEvent) => e.stopPropagation();

interface MswZoomableGraphProps {
    className: string;
    children: ReactNode;
}

export const MswZoomableGraph = ({className, children}: MswZoomableGraphProps) => {
    const containerRef = useRef<HTMLDivElement>(null);
    const [isHintVisible, setIsHintVisible] = useState(false);

    useEffect(() => {
        const container = containerRef.current!;
        let hideHintTimer: ReturnType<typeof setTimeout>;

        const zoomOnlyWithModifierKey = (e: WheelEvent) => {
            const isOverPlot = e.target instanceof Element && e.target.closest('.js-plotly-plot') !== null;
            if (!isOverPlot) {
                return;
            }
            clearTimeout(hideHintTimer);
            const isZooming = e.ctrlKey || e.metaKey;
            setIsHintVisible(!isZooming);
            if (isZooming) {
                preventZoomingPage(e);
                return;
            }
            hideFromPlotly(e);
            hideHintTimer = setTimeout(() => setIsHintVisible(false), HINT_DURATION_MS);
        };

        const beforePlotly = {capture: true, passive: false};
        container.addEventListener('wheel', zoomOnlyWithModifierKey, beforePlotly);
        return () => {
            clearTimeout(hideHintTimer);
            container.removeEventListener('wheel', zoomOnlyWithModifierKey, beforePlotly);
        };
    }, []);

    return (
        <div ref={containerRef} className={`graph ${className}`}>
            {children}
            <div className={`zoom-hint ${isHintVisible ? 'visible' : ''}`} aria-hidden="true">
                {isMac() ? '⌘' : 'Ctrl'} + scroll to zoom
            </div>
        </div>
    );
};
