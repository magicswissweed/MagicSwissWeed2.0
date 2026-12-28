import React from "react";
import {Link} from "react-router-dom";

export const MswPrivacyHint = (props: { action: string }) => (
    <p className="mt-3 mb-0 text-center">
        <small>By {props.action} you acknowledge our <Link to="/privacy">Privacy Policy</Link>.</small>
    </p>
);
