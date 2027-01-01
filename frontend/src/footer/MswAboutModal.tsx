import React from "react";
import Modal from "react-bootstrap/Modal";
import {PiCoffee, PiDatabase, PiLightbulb, PiShieldCheck, PiWaves} from "react-icons/pi";
import {MswExpandableMenu} from "../menu/MswExpandableMenu";
import {MswMenuExternalLink, MswMenuPageLink} from "../menu/MswMenuItem";
import {MswMenuSection} from "../menu/MswMenuSection";
import {BUY_ME_A_COFFEE_URL} from "./BuyMeACoffeeButton";

const DATA_SOURCES = [
    {label: 'Existenz API', href: 'https://api.existenz.ch'},
    {label: 'Hydrodaten', href: 'https://www.hydrodaten.admin.ch'},
    {label: 'HVZ Baden-Württemberg', href: 'https://www.hvz.baden-wuerttemberg.de'},
    {label: 'Vigicrues', href: 'https://www.vigicrues.gouv.fr'},
    {label: 'Rivermap', href: 'https://rivermap.org'},
];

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
            <p>
                This website is a passion project by Aaron Studer and Nicola Küng.
            </p>
            <p>
                Nicola built a <a href="https://nkueng.github.io/MagicSwissWeed1.0/">first version</a> of
                MagicSwissWeed to learn JavaScript and bring public data to life.
            </p>
            <p>
                When he met Aaron over a river surf session, they dreamed up grand ideas for an improved second version.
            </p>
            <p>
                Thanks to Aaron's programming skills, these dreams actually took shape in what you have before you.
            </p>
            <p>
                If you find this site useful, we would appreciate your support and feedback.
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
            <MswMenuSection title="Legal">
                <div className="menu-list">
                    <MswMenuPageLink icon={PiShieldCheck} label="Privacy Policy" to="/privacy" onClick={closeModal}/>
                </div>
            </MswMenuSection>
            <MswExpandableMenu icon={PiDatabase} label="Data sources">
                {DATA_SOURCES.map(({label, href}) =>
                    <MswMenuExternalLink key={href} icon={PiWaves} label={label} href={href}/>
                )}
            </MswExpandableMenu>
        </Modal.Body>
    </Modal>
);
