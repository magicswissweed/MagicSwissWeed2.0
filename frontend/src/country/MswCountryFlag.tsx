import React from "react";

interface MswCountryFlagProps {
    countryCode: string;
}

const countryNames = new Intl.DisplayNames(['en'], {type: 'region'});

export const MswCountryFlag = ({countryCode}: MswCountryFlagProps) => {
    const isIsoCountryCode = /^[A-Z]{2}$/.test(countryCode);
    const countryName = isIsoCountryCode ? countryNames.of(countryCode) : 'Unknown country';

    return (
        <span role="img" aria-label={countryName} title={countryName}>
            {isIsoCountryCode ? toFlagEmoji(countryCode) : '🌍'}
        </span>
    );
};

function toFlagEmoji(isoCountryCode: string): string {
    return String.fromCodePoint(...[...isoCountryCode].map(toRegionalIndicatorSymbol));
}

function toRegionalIndicatorSymbol(letter: string): number {
    const regionalIndicatorSymbolA = 0x1F1E6;
    return regionalIndicatorSymbolA + letter.charCodeAt(0) - 'A'.charCodeAt(0);
}
