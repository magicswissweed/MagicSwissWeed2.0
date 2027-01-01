import React, {useState} from 'react';
import './MswFooter.scss';
import {Link} from "react-router-dom";
import {BuyMeACoffeeButton} from './BuyMeACoffeeButton';
import {MswAboutModal} from "./MswAboutModal";

export const MswFooter = () => {
    const [showAboutModal, setShowAboutModal] = useState(false);

    return (
        <>
            <footer className="Footer">
                <div className="footer-content">
                    <div className="footer-links">
                        <button type="button" onClick={() => setShowAboutModal(true)}>About</button>
                        <Link to="/privacy">Privacy Policy</Link>
                    </div>
                    <BuyMeACoffeeButton/>
                </div>
            </footer>
            <MswAboutModal isOpen={showAboutModal} closeModal={() => setShowAboutModal(false)}/>
        </>
    );
};
