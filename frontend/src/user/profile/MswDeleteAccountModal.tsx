import React, {useState} from "react";
import {Alert, Button} from "react-bootstrap";
import Modal from "react-bootstrap/Modal";
import {useUserAuth} from "../UserAuthContext";

interface MswDeleteAccountModalProps {
    isOpen: boolean,
    closeModal: () => void
}

export const MswDeleteAccountModal = (props: MswDeleteAccountModalProps) => {
    const [isDeleting, setIsDeleting] = useState(false);
    const [hasFailed, setHasFailed] = useState(false);

    // @ts-ignore
    const {deleteAccount} = useUserAuth();

    const handleClose = () => {
        if (!isDeleting) {
            setHasFailed(false);
            props.closeModal();
        }
    };

    const handleDelete = async () => {
        setIsDeleting(true);
        setHasFailed(false);
        try {
            await deleteAccount();
        } catch (error) {
            setHasFailed(true);
            setIsDeleting(false);
        }
    };

    return (
        <Modal show={props.isOpen} onHide={handleClose}>
            <Modal.Header closeButton>
                <Modal.Title>Delete account?</Modal.Title>
            </Modal.Header>
            <Modal.Body>
                {hasFailed &&
                    <Alert variant="danger">
                        Your account could not be deleted. Please try again later.
                    </Alert>
                }
                <p>
                    This permanently deletes your account with all your private spots, the order of your spots and your
                    notification settings.
                </p>
                <p className="mb-0">This cannot be undone.</p>
            </Modal.Body>
            <Modal.Footer>
                <Button variant="outline-dark" onClick={handleClose} disabled={isDeleting}>
                    Cancel
                </Button>
                <Button variant="danger" onClick={handleDelete} disabled={isDeleting}>
                    {isDeleting ? "Deleting..." : "Delete account"}
                </Button>
            </Modal.Footer>
        </Modal>
    );
};
