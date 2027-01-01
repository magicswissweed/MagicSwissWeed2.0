import React, {useState} from "react";
import {DateTime} from "luxon";
import {PiDownloadSimple} from "react-icons/pi";
import {MswMenuButton} from "../../menu/MswMenuItem";
import {useUserAuth} from "../UserAuthContext";

const MILLIS_UNTIL_BROWSER_HAS_READ_FILE = 60_000;

function saveAsJsonFile(content: object, fileName: string) {
    const url = URL.createObjectURL(new Blob([JSON.stringify(content, null, 2)], {type: "application/json"}));
    const link = document.createElement("a");
    link.href = url;
    link.download = fileName;
    document.body.appendChild(link);
    link.click();
    link.remove();
    setTimeout(() => URL.revokeObjectURL(url), MILLIS_UNTIL_BROWSER_HAS_READ_FILE);
}

export const MswDownloadUserData = () => {
    const [isDownloading, setIsDownloading] = useState(false);
    const [hasFailed, setHasFailed] = useState(false);

    // @ts-ignore
    const {exportUserData} = useUserAuth();

    const handleDownload = async () => {
        setIsDownloading(true);
        setHasFailed(false);
        try {
            saveAsJsonFile(await exportUserData(), `magicswissweed-data-${DateTime.now().toISODate()}.json`);
        } catch (error) {
            setHasFailed(true);
        } finally {
            setIsDownloading(false);
        }
    };

    return (
        <MswMenuButton icon={PiDownloadSimple}
                       label={isDownloading ? "Downloading..." : "Download my data"}
                       description="Everything we store about you, as a file"
                       errorMessage={hasFailed ? "Your data could not be downloaded. Please try again later." : undefined}
                       onClick={handleDownload}
                       isDisabled={isDownloading}/>
    );
};
