import '../base-graph/MswGraph.scss'
import {
    AcceptableRange,
    createAreaTrace,
    createTrace,
    getCommonPlotlyLayout,
    getPlotlyConfig,
    getTimestamps,
    getUiRevision,
    MswGraphProps,
    plotColors,
    useTimeAxisClamp
} from "../base-graph/MswGraph";
import Plot from 'react-plotly.js';
import {useMemo} from "react";
import {useTheme} from "../../../../../theme/MswThemeContext";
import {ApiHistoricalYears} from "../../../../../gen/msw-api-ts";

interface MswHistoricalYearsGraphProps extends MswGraphProps {
    historical: ApiHistoricalYears | undefined;
}

export const MswHistoricalYearsGraph = (props: MswHistoricalYearsGraphProps) => {
    const {theme} = useTheme();

    const maxY = useMemo(() => {
        return calculateMaxY(props.historical, props.acceptableRange);
    }, [props.historical, props.acceptableRange?.max]);

    const uirevision = getUiRevision(props);
    const medianTimestamps = getTimestamps(props.historical?.median || []);
    const clampHandlers = useTimeAxisClamp(
        medianTimestamps.length ? Date.parse(medianTimestamps[0]) : undefined,
        medianTimestamps.length ? Date.parse(medianTimestamps[medianTimestamps.length - 1]) : undefined,
        !props.isMini);
    const layout = useMemo(() => {
        const invertedRgb = getComputedStyle(document.documentElement)
            .getPropertyValue('--bg-inverted-rgb')
            .trim();

        let baseLayout = getCommonPlotlyLayout(
            props.isMini,
            getTimestamps(props.historical?.median || []),
            props.acceptableRange,
            true,
            theme,
            uirevision);
        return {
            ...baseLayout,
            xaxis: {
                ...baseLayout.xaxis,
                // Show month labels in the middle of each month
                tickvals: Array.from({length: 12}, (_, i) => {
                    const date = new Date();
                    date.setMonth(i);
                    date.setDate(15); // Middle of month
                    date.setHours(12, 0, 0, 0);
                    return date.getTime();
                }),
                // Format labels as month abbreviations
                ticktext: ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'],

            },
            yaxis: {
                ...baseLayout.yaxis,
                range: [0, maxY] as [number, number],
            },
            shapes: [
                ...(baseLayout.shapes || []),
                // Vertical lines at month boundaries (1st of each month)
                ...Array.from({length: 11}, (_, i) => {
                    const date = new Date();
                    date.setMonth(i + 1);
                    date.setDate(1);
                    date.setHours(0, 0, 0, 0);
                    return date.getTime();
                }).map(timestamp => ({
                    type: 'line' as const,
                    x0: timestamp,
                    x1: timestamp,
                    y0: 0,
                    y1: 1,
                    yref: 'paper' as const,
                    line: {
                        color: `rgba(${invertedRgb}, 0.3)`,
                        width: 1
                    },
                    layer: 'below' as const
                }))
            ]
        }
    }, [
        props.isMini,
        getTimestamps(props.historical?.median || []),
        props.acceptableRange?.min,
        props.acceptableRange?.max,
        theme,
        maxY,
        uirevision
    ]);

    if (!props.historical) {
        return (
            <div>Detailed Graph not possible at the moment...</div>
        );
    }

    return (
        <Plot
            data={[
                // Bottom layer: Min-max range
                ...createAreaTrace(
                    props.historical?.max!,
                    props.historical?.min!,
                    'Min-Max',
                    plotColors.minMaxRange.fill,
                    props.isMini),

                // Middle layer: 25-75 percentile range
                ...createAreaTrace(
                    props.historical?.seventyFivePercentile!,
                    props.historical?.twentyFivePercentile!,
                    '25-75%',
                    plotColors.percentileRange.fill,
                    props.isMini),

                // Top layers: Historical median and measured data
                createTrace(
                    props.historical?.median!,
                    !props.isMini,
                    props.isMini,
                    plotColors.median,
                    'Median',
                    props.measurementType,
                ),
                createTrace(
                    props.historical?.currentYear!,
                    !props.isMini,
                    props.isMini,
                    plotColors.measured,
                    'Measured',
                    props.measurementType)
            ]}
            layout={layout}
            style={{
                width: '100%',
                height: '100%'
            }}
            useResizeHandler={true}
            config={getPlotlyConfig(props.isMini)}
            onInitialized={clampHandlers.onInitialized}
            onRelayout={clampHandlers.onRelayout}
        />
    );
};

function calculateMaxY(historical: ApiHistoricalYears | undefined, acceptableRange: AcceptableRange | undefined): number {
    const paddingPercent = 10;
    const maxAllowedFlow = acceptableRange?.max || 0;

    // FIXME: looks like min and max got confused on fetching the data. We simply 'fix' it in the frontend by using min instead of max here
    let maxOfHistoricalMax = Math.max(...(historical?.min || []).map(m => m.value));
    let maxOfCurrentYearMax = Math.max(...(historical?.currentYear || []).map(m => m.value));
    const max = Math.max(
        maxOfCurrentYearMax,
        maxOfHistoricalMax,
        maxAllowedFlow
    )

    return max * (1 + paddingPercent / 100);
}

