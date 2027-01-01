import React from "react";
import Modal from "react-bootstrap/Modal";
import {PiCoffee, PiLightbulb, PiShieldCheck, PiWaves} from "react-icons/pi";
import {MswMenuExternalLink, MswMenuPageLink} from "../menu/MswMenuItem";
import {MswMenuSection} from "../menu/MswMenuSection";
import {BUY_ME_A_COFFEE_URL} from "./BuyMeACoffeeButton";

interface MswAboutModalProps {
    isOpen: boolean;
    closeModal: () => void;
}

export const MswAboutModal = ({isOpen, closeModal}: MswAboutModalProps) => (
    <Modal show={isOpen} onHide={closeModal}>
        <Modal.Header closeButton>
            <Modal.Title>About</Modal.Title>
        </Modal.Header>
        <Modal.Body>
            <p className="mb-0">
                MagicSwissWeed is a passion project by Aaron Studer and Nicola Küng. Nicola built
                the <a href="https://nkueng.github.io/MagicSwissWeed1.0/">first version</a> to learn JavaScript and
                bring public data to life. When Nicola met Aaron over a river surf session, they teamed up to build what
                you see today.
            </p>
            <MswMenuSection title="Support us">
                <div className="menu-list">
                    <MswMenuExternalLink icon={PiLightbulb}
                                         label="Suggest a feature"
                                         description="Or report a problem on GitHub"
                                         href="https://github.com/magicswissweed/msw/issues"/>
                    <MswMenuExternalLink icon={PiCoffee} label="Buy us a coffee" href={BUY_ME_A_COFFEE_URL}/>
                </div>
            </MswMenuSection>
            <MswMenuSection title="Data sources">
                <div className="menu-list">
                    <MswMenuExternalLink icon={PiWaves} label="Existenz API" href="https://api.existenz.ch"/>
                    <MswMenuExternalLink icon={PiWaves} label="Rivermap" href="https://rivermap.org"/>
                    <MswMenuExternalLink icon={PiWaves}
                                         label="HVZ Baden-Württemberg"
                                         href="https://www.hvz.baden-wuerttemberg.de"/>
                </div>
            </MswMenuSection>
            <MswMenuSection title="Legal">
                <div className="menu-list">
                    <MswMenuPageLink icon={PiShieldCheck} label="Privacy Policy" to="/privacy" onClick={closeModal}/>
                </div>
            </MswMenuSection>
        </Modal.Body>
    </Modal>
);
