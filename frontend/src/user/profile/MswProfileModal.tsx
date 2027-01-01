import './MswProfileModal.scss';
import React, {useState} from "react";
import {Button} from "react-bootstrap";
import Modal from "react-bootstrap/Modal";
import {PiUser} from "react-icons/pi";
import {useUserAuth} from "../UserAuthContext";
import {MswIcon} from "../../icon/MswIcon";
import {MswDeleteAccountModal} from "./MswDeleteAccountModal";
import {MswDownloadUserData} from "./MswDownloadUserData";
import {MswThemeSwitch} from "../../overview/theme/MswThemeSwitch";

export const MswProfileModal = () => {

    const [showProfileModal, setShowProfileModal] = useState(false);
    const handleShowProfileModal = () => setShowProfileModal(true);
    const handleCloseProfileModal = () => setShowProfileModal(false);

    const [showDeleteAccountModal, setShowDeleteAccountModal] = useState(false);
    const handleCloseDeleteAccountModal = () => setShowDeleteAccountModal(false);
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
                    <div className='text-center profileModalActions'>
                        {user?.email && (
                            <div style={{marginBottom: '16px'}}>
                                <p style={{margin: '0 0 8px 0', color: 'var(--bs-secondary-color)'}}>Email</p>
                                <p style={{margin: '0', fontWeight: 'bold'}}>{user.email}</p>
                            </div>
                        )}
                        <MswThemeSwitch/>
                        <Button className='logoutButton' variant='danger' onClick={logOut}>Log Out</Button>
                        <MswDownloadUserData/>
                        <div className='deleteAccountButton'>
                            <Button variant='link' size='sm' onClick={handleSwitchToDeleteAccountModal}>
                                Delete account
                            </Button>
                        </div>
                    </div>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="msw-neutral" onClick={handleCloseProfileModal}>
                        Close
                    </Button>
                </Modal.Footer>
            </Modal>
            <MswDeleteAccountModal isOpen={showDeleteAccountModal} closeModal={handleCloseDeleteAccountModal}/>
        </>
    );
};
