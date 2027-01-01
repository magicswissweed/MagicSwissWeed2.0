import React from 'react';
import {PiCoffee} from 'react-icons/pi';
import {MswIcon} from '../icon/MswIcon';

export const BuyMeACoffeeButton = () => (
    <a
        className="btn buy-me-a-coffee-button"
        target="_blank"
        href="https://www.buymeacoffee.com/magicswissweed">
        <MswIcon icon={PiCoffee}/>
        Buy us a coffee
    </a>
);
