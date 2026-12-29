import {IconType} from 'react-icons';

interface MswIconProps {
    icon: IconType
}

export const MswIcon = ({icon}: MswIconProps) => <>{icon({})}</>;
