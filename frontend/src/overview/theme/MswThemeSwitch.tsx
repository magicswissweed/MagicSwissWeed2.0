import './MswThemeSwitch.scss'
import {IconType} from "react-icons";
import {PiCircleHalf, PiMoon, PiSun} from "react-icons/pi";
import {MswIcon} from "../../icon/MswIcon";
import {MswThemePreference, useTheme} from "../../theme/MswThemeContext";

interface ThemeOption {
    preference: MswThemePreference,
    label: string,
    icon: IconType
}

const THEME_OPTIONS: ThemeOption[] = [
    {preference: 'light', label: 'Light', icon: PiSun},
    {preference: 'system', label: 'System', icon: PiCircleHalf},
    {preference: 'dark', label: 'Dark', icon: PiMoon},
];

export const MswThemeSwitch = () => {
    const {preference, setPreference} = useTheme();

    return (
        <div className={`theme-switch pref-${preference}`} role="radiogroup" aria-label="Theme">
            <span className="selected-marker"/>
            {THEME_OPTIONS.map(option =>
                <label key={option.preference} className="theme-option">
                    <input
                        type="radio"
                        className="visually-hidden"
                        name="theme"
                        value={option.preference}
                        checked={preference === option.preference}
                        onChange={() => setPreference(option.preference)}
                    />
                    <span className="theme-option-content">
                        <MswIcon icon={option.icon}/>
                        {option.label}
                    </span>
                </label>
            )}
        </div>
    );
};
