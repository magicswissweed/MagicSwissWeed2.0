import './MswProfileModal.scss';
import React, {useState} from "react";
import {Button} from "react-bootstrap";
import Modal from "react-bootstrap/Modal";
import {PiSignOut, PiTrash, PiUser} from "react-icons/pi";
import {useUserAuth} from "../UserAuthContext";
import {MswIcon} from "../../icon/MswIcon";
import {MswMenuButton} from "../../menu/MswMenuItem";
import {MswMenuSection} from "../../menu/MswMenuSection";
import {MswDeleteAccountModal} from "./MswDeleteAccountModal";
import {MswDownloadUserData} from "./MswDownloadUserData";
import {MswThemeSwitch} from "../../overview/theme/MswThemeSwitch";

export const MswProfileModal = () => {

    const [showProfileModal, setShowProfileModal] = useState(false);
    const handleShowProfileModal = () => setShowProfileModal(true);
    const handleCloseProfileModal = () => setShowProfileModal(false);

    const [showDeleteAccountModal, setShowDeleteAccountModal] = useState(false);
    const handleReturnToProfileModal = () => {
        setShowDeleteAccountModal(false);
        handleShowProfileModal();
    };
    const handleSwitchToDeleteAccountModal = () => {
        handleCloseProfileModal();
        setShowDeleteAccountModal(true);
    };

    // @ts-ignore
    const {user, logOut} = useUserAuth();

    return (
        <>
            <Button
                variant="link"
                className='icon'
                onClick={() => handleShowProfileModal()}
                aria-label="Show user information"
                title="Show user information."
            >
                <MswIcon icon={PiUser}/>
            </Button>
            <Modal show={showProfileModal} onHide={handleCloseProfileModal}>
                <Modal.Header closeButton>
                    <Modal.Title>User Profile</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    {user?.email &&
                        <div className="profile-account">
                            <span className="profile-avatar"><MswIcon icon={PiUser}/></span>
                            <div className="profile-email">
                                <div className="profile-email-label">Logged in as</div>
                                {user.email}
                            </div>
                        </div>
                    }
                    <MswMenuSection title="Appearance">
                        <MswThemeSwitch/>
                    </MswMenuSection>
                    <MswMenuSection title="Account">
                        <div className="menu-list">
                            <MswDownloadUserData/>
                            <MswMenuButton icon={PiTrash}
                                           label="Delete account"
                                           onClick={handleSwitchToDeleteAccountModal}
                                           isDangerous/>
                        </div>
                    </MswMenuSection>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="msw-neutral" className="logout-button" onClick={logOut}>
                        <MswIcon icon={PiSignOut}/>
                        Log Out
                    </Button>
                </Modal.Footer>
            </Modal>
            <MswDeleteAccountModal isOpen={showDeleteAccountModal} closeModal={handleReturnToProfileModal}/>
        </>
    );
};
