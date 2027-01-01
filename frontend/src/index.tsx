import "@fontsource/montserrat/400.css";
import "@fontsource/montserrat/500.css";
import "@fontsource/montserrat/600.css";
import "@fontsource/montserrat/700.css";
import "bootstrap/dist/css/bootstrap.min.css";
import "@firebase-oss/ui-styles/dist.min.css";
import "./index.scss";
import {FirebaseUIProvider} from "@firebase-oss/ui-react";
import {BrowserRouter, Navigate, Route, Routes} from "react-router-dom";
import ReactDOM from 'react-dom/client';
import {firebaseUI} from './firebase/FirebaseConfig';
import {UserAuthContextProvider} from './user/UserAuthContext';
import {MswOverviewPage} from './overview/MswOverviewPage';
import {MswPrivacyPage} from "./privacy/MswPrivacyPage";
import {ErrorNotFound} from "./error/404";
import {AuthModalProvider} from './user/AuthModalContext';
import {GoogleMapsConsentProvider} from "./map-provider/GoogleMapsConsentContext";
import {MswThemeProvider} from "./theme/MswThemeProvider";

const root = ReactDOM.createRoot(
    document.getElementById('root') as HTMLElement,
);

root.render(
    <UserAuthContextProvider>
        <FirebaseUIProvider ui={firebaseUI}>
            <AuthModalProvider>
                <GoogleMapsConsentProvider>
                    <MswThemeProvider>
                        <BrowserRouter>
                            <Routes>
                                <Route path="/" element={<Navigate replace to="/spots"/>}/>
                                <Route path="/spots" element={<MswOverviewPage/>}/>
                                <Route path="/privacy" element={<MswPrivacyPage/>}/>
                                <Route path="*" element={<ErrorNotFound/>}/>
                            </Routes>
                        </BrowserRouter>
                    </MswThemeProvider>
                </GoogleMapsConsentProvider>
            </AuthModalProvider>
        </FirebaseUIProvider>
    </UserAuthContextProvider>,
);
