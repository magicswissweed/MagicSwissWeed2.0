import '../base-graph/MswGraph.scss'
import {
    createTrace,
    getCommonPlotlyLayout,
    getPlotlyConfig,
    getTicksAt,
    getTimestamps,
    getUiRevision,
    getYAxisRange,
    MswGraphProps,
    ONE_WEEK,
    plotColors,
    useTimeAxisClamp
} from "../base-graph/MswGraph";
import Plot from 'react-plotly.js';
import {useTheme} from "../../../../../theme/MswThemeContext";
import {useMemo} from "react";
import {ApiSample} from "../../../../../gen/msw-api-ts";

interface MswLastMeasurementsGraphProps extends MswGraphProps {
    currentSample: ApiSample | undefined;
    lastFewDays: Array<ApiSample>;
}

export const MswLastMeasurementsGraph = (props: MswLastMeasurementsGraphProps) => {
    const {theme} = useTheme();
    const {currentSample, acceptableRange, lastFewDays} = props;

    const latestTimestamp = lastFewDays[lastFewDays.length - 1]?.timestamp;
    const isCurrentSampleNewer = currentSample && (!latestTimestamp || currentSample.timestamp > latestTimestamp);
    const lineData = isCurrentSampleNewer ? [...lastFewDays, currentSample] : lastFewDays;

    // All available data (30 days) is kept so the user can pan back, but the
    // default view shows the most recent 7 days.
    const sortedTimestamps = getTimestamps(lineData);
    const lastMs = sortedTimestamps.length
        ? Date.parse(sortedTimestamps[sortedTimestamps.length - 1])
        : undefined;
    const defaultXRange: [number, number] | undefined = lastMs !== undefined ? [lastMs - ONE_WEEK, lastMs] : undefined;

    let midDayTicks = getTicksAt(12, sortedTimestamps);
    let startOfDayTicks = getTicksAt(0, sortedTimestamps);

    const uirevision = getUiRevision(props);
    const clampHandlers = useTimeAxisClamp(
        sortedTimestamps.length ? Date.parse(sortedTimestamps[0]) : undefined,
        lastMs,
        !props.isMini);
    const layout = useMemo(() => {
        const baseLayout = getCommonPlotlyLayout(
            props.isMini,
            sortedTimestamps,
            acceptableRange,
            false,
            theme,
            uirevision);
        return {
            ...baseLayout,
            xaxis: {
                ...baseLayout.xaxis,
                // Default view: most recent 7 days (older data reachable by panning).
                range: defaultXRange ?? baseLayout.xaxis?.range,
                // Only show labels at noon
                tickvals: midDayTicks,
                // Format labels as weekday names
                ticktext: midDayTicks
                    .map(timestamp => {
                        const date = new Date(timestamp);
                        const weekdays = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];
                        return weekdays[date.getDay()];
                    }),
            },
            yaxis: {
                ...baseLayout.yaxis,
                range: getYAxisRange(lineData, acceptableRange),
            },
            shapes: [
                ...(baseLayout.shapes || []),
                // Vertical lines at midnight (darker than noon grid)
                ...(sortedTimestamps.length > 0 ?
                        startOfDayTicks
                            .map(timestamp => ({
                                type: 'line' as const,
                                x0: timestamp,
                                x1: timestamp,
                                y0: 0,
                                y1: 1,
                                yref: 'paper' as const,
                                line: {
                                    color: 'rgba(169, 169, 169, 0.8)',  // Dark gray for midnight lines
                                    width: 1
                                },
                                layer: 'below' as const
                            }))
                        : []
                ),
            ]
        };
    }, [
        props.isMini,
        acceptableRange?.min,
        acceptableRange?.max,
        lineData,
        theme,
        uirevision
    ]);

    if (lineData.length === 0) {
        return <div>Detailed Graph not possible at the moment...</div>
    }

    return (
        <Plot
            data={[
                createTrace(lineData, !props.isMini, props.isMini, plotColors.measured, 'Measured', props.measurementType)
            ]}
            layout={layout}
            style={{width: '100%', height: '100%'}}
            useResizeHandler={true}
            config={getPlotlyConfig(props.isMini)}
            onInitialized={clampHandlers.onInitialized}
            onRelayout={clampHandlers.onRelayout}
        />
    );
};
