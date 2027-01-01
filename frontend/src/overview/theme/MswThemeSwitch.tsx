import {PiCircleHalf, PiMoon, PiSun} from "react-icons/pi";
import {MswSegmentedControl, SegmentedControlOption} from "../../segmented-control/MswSegmentedControl";
import {MswThemePreference, useTheme} from "../../theme/MswThemeContext";

const THEME_OPTIONS: SegmentedControlOption<MswThemePreference>[] = [
    {value: 'light', label: 'Light', icon: PiSun},
    {value: 'system', label: 'System', icon: PiCircleHalf},
    {value: 'dark', label: 'Dark', icon: PiMoon},
];

export const MswThemeSwitch = () => {
    const {preference, setPreference} = useTheme();

    return <MswSegmentedControl
        name="theme"
        label="Theme"
        options={THEME_OPTIONS}
        selectedValue={preference}
        onSelect={setPreference}
    />;
};
