import React, { useState } from 'react';

export const BuyMeACoffeeButton = () => {
    const [isHovered, setIsHovered] = useState(false);

    return (
        <a 
            className="bmc-button" 
            target="_blank" 
            href="https://www.buymeacoffee.com/magicswissweed"
            onMouseEnter={() => setIsHovered(true)}
            onMouseLeave={() => setIsHovered(false)}
            style={{
                display: 'inline-flex',
                alignItems: 'center',
                height: '38px',
                padding: '0 12px',
                backgroundColor: '#FFDD00',
                color: '#000000',
                border: '1px solid',
                borderColor: isHovered ? '#000000' : '#FFDD00',
                borderRadius: '5px',
                textDecoration: 'none',
                cursor: 'pointer',
                transition: 'all 0.2s ease-in-out'
            }}
        >
            <span style={{ marginRight: '8px', fontSize: '20px' }}>☕️</span>
            <span>Buy us a coffee</span>
        </a>
    );
};