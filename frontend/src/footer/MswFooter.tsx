import React, {useState} from 'react';
import './MswFooter.scss';
import Modal from "react-bootstrap/Modal";
import Button from "react-bootstrap/Button";
import {Link} from "react-router-dom";
import {BuyMeACoffeeButton} from './BuyMeACoffeeButton';

export const MswFooter = () => {
    const [showAboutModal, setShowAboutModal] = useState(false);

    return (
        <>
            <footer>
                <div className="Footer">
                    <ul className='Footer_list'>
                        <li>
                            <a
                                style={{width: "135px"}}
                                target="_blank"
                                href="https://github.com/magicswissweed/msw/issues">
                                Add your own Feature
                            </a>
                        </li>
                        <li>
                            <BuyMeACoffeeButton/>
                        </li>
                        <li>
                            <Button variant="link" onClick={() => setShowAboutModal(true)}>
                                About
                            </Button>
                        </li>
                        <li>
                            <Link to="/privacy">Privacy Policy</Link>
                        </li>
                    </ul>
                </div>
            </footer>

            <Modal show={showAboutModal} onHide={() => setShowAboutModal(false)}>
                <Modal.Header closeButton>
                    <Modal.Title>About</Modal.Title>
                </Modal.Header>
                <Modal.Body style={{textAlign: "center"}}>
                    <p>
                        This website is a passion project by Aaron Studer and Nicola Küng.
                    </p>
                    <p>
                        Nicola built a <a href={"https://nkueng.github.io/MagicSwissWeed1.0/"}>first version</a> of
                        MagicSwissWeed to learn JavaScript and bring public data to life.
                    </p>
                    <p>
                        When he met Aaron over a river surf session, they dreamed up grand ideas for an improved second
                        version.
                    </p>
                    <p>
                        Thanks to Aaron's programming skills, these dreams actually took shape in what you have before
                        you.
                    </p>
                    <p>
                        If you find this site useful, we would appreciate your support and feedback.
                    </p>

                    Sources:{" "}
                    <a target="_blank" href="https://api.existenz.ch">
                        Existenz API
                    </a>
                    {", "}
                    <a target="_blank" href="https://rivermap.org">
                        Rivermap
                    </a>
                </Modal.Body>
                <Modal.Footer style={{justifyContent: "center"}}>
                    <div style={{display: "flex", gap: "1rem"}}>
                        <Button variant="msw"
                                style={{width: "135px"}}
                                onClick={() => window.location.href = "https://github.com/magicswissweed/msw/issues"}>
                            Feedback
                        </Button>
                    </div>
                </Modal.Footer>
            </Modal>
        </>
    );
};
