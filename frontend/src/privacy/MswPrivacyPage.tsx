import "./MswPrivacyPage.scss";
import React, {useEffect} from "react";
import {Link} from "react-router-dom";
import {MswFooter} from "../footer/MswFooter";
import {MswWithdrawGoogleMapsConsent} from "./MswWithdrawGoogleMapsConsent";

export const MswPrivacyPage = () => {
    useEffect(() => {
        window.scrollTo(0, 0);
    }, []);

    return <>
        <main className="privacy-page">
            <Link to="/spots">← Back to overview</Link>

            <h1>Privacy Policy</h1>
            <p>Last updated: 28 December 2026</p>

            <h2>Who is responsible</h2>
            <p>
                MagicSwissWeed is a private project by Aaron Studer and Nicola Küng. For all questions about your data,
                write to <a href="mailto:magicswissweed@gmail.com">magicswissweed@gmail.com</a>.
            </p>

            <h2>Using the site without an account</h2>
            <p>
                You can use MagicSwissWeed without an account. We do not use analytics or advertising, and our server
                does not keep access logs.
            </p>

            <h2>Data we store if you have an account</h2>
            <ul>
                <li>
                    <strong>Account:</strong> your email address and the user ID assigned by Firebase. We need them to
                    log you in and to assign your spots to you.
                </li>
                <li>
                    <strong>Spots:</strong> the spots you add, the order of your spots, your private notes on spots and
                    for which spots you want notifications. We need them to show you your personal overview.
                </li>
                <li>
                    <strong>Push tokens:</strong> if you allow notifications in the installed app, an identifier of your
                    device or browser. We need it to send you notifications.
                </li>
            </ul>
            <p>
                The legal basis for your account and your spots is the performance of our agreement with you (Art. 6(1)(b)
                GDPR). For notifications it is your consent (Art. 6(1)(a) GDPR), which you can withdraw at any time.
            </p>
            <p>
                We keep this data until you delete it or your account. A private spot is deleted as soon as you remove
                it. We also delete push tokens when we notice that they are no longer valid.
            </p>

            <h2>Notifications</h2>
            <p>
                Notifications continue after you log out. To stop them, turn them off for the individual spots, block
                them in the settings of your browser or device, or delete your account.
            </p>

            <h2>Data stored in your browser</h2>
            <p>
                Your browser stores your login state, your theme setting (light or dark), data needed for notifications
                if you allow them, whether you dismissed the prompt to install the app, and when you agreed to load
                Google Maps. We do not use this data to track you.
            </p>

            <h2>Google services</h2>
            <p>
                We use the following services of Google. Google may process data outside of Switzerland and the EU, for
                example in the USA. See the <a target="_blank" rel="noreferrer"
                                               href="https://policies.google.com/privacy">privacy policy of Google</a>.
            </p>
            <ul>
                <li>
                    <strong>Firebase Authentication</strong> manages your login. It stores your email address and
                    password (not in plain text). If you log in with Google, it receives the basic profile information
                    of your Google account, such as your name, email address and profile picture.
                </li>
                <li>
                    <strong>Firebase Cloud Messaging</strong> delivers the notifications to your device.
                </li>
                <li>
                    <strong>Google Maps</strong> shows the maps. It is only loaded after you agreed to it. It then
                    transmits your IP address to Google, and Google may store data in your browser. The legal basis is
                    your consent (Art. 6(1)(a) GDPR). We remember it in your browser until you withdraw it here or
                    delete the data of this site in your browser. The{" "}
                    <a target="_blank" rel="noreferrer" href="https://www.google.com/help/terms_maps/">terms of Google
                        Maps</a> apply.
                    <MswWithdrawGoogleMapsConsent/>
                </li>
            </ul>

            <h2>Links to other sites</h2>
            <p>
                We link to external sites such as Buy Me a Coffee and GitHub. They only receive data from you when you
                open the link, and their own privacy policies apply.
            </p>

            <h2>Hosting and backups</h2>
            <p>
                MagicSwissWeed runs on a privately operated server in Switzerland. We keep backups of the database for at
                most 30 days. Deleted data can remain in these backups until then.
            </p>

            <h2>Your rights</h2>
            <p>
                You can request information about your data, a copy of it, its correction or its deletion, and you can
                object to its processing. Write to{" "}
                <a href="mailto:magicswissweed@gmail.com">magicswissweed@gmail.com</a>. You can also download a copy of
                your data or delete your account yourself at any time in your user profile. The deletion removes your
                account and all data listed above from our database and from Firebase Authentication.
            </p>
            <p>
                You can also lodge a complaint with a data protection authority: in Switzerland with the Federal Data
                Protection and Information Commissioner (FDPIC), in the EU with the authority of your country.
            </p>
        </main>
        <MswFooter/>
    </>;
};
