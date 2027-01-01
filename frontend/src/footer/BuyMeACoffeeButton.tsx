import React from 'react';
import {PiCoffee} from 'react-icons/pi';
import {MswIcon} from '../icon/MswIcon';

export const BUY_ME_A_COFFEE_URL = 'https://www.buymeacoffee.com/magicswissweed';

export const BuyMeACoffeeButton = () => (
    <a
        className="btn btn-msw-outline buy-me-a-coffee-button"
        target="_blank"
        rel="noreferrer"
        href={BUY_ME_A_COFFEE_URL}>
        <MswIcon icon={PiCoffee}/>
        Buy us a coffee
    </a>
);
