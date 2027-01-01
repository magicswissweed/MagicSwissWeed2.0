const GOOGLE_FONTS_URL = 'https://fonts.googleapis.com/';

let areGoogleFontsBlocked = false;

function isGoogleFontsLink(node: Node) {
    return node instanceof HTMLLinkElement && node.href.startsWith(GOOGLE_FONTS_URL);
}

export function blockGoogleFonts() {
    if (areGoogleFontsBlocked) {
        return;
    }
    areGoogleFontsBlocked = true;

    const head = document.head;
    const insertBefore = head.insertBefore.bind(head);
    const appendChild = head.appendChild.bind(head);

    head.insertBefore = <T extends Node>(node: T, referenceNode: Node | null) =>
        isGoogleFontsLink(node) ? node : insertBefore(node, referenceNode);
    head.appendChild = <T extends Node>(node: T) =>
        isGoogleFontsLink(node) ? node : appendChild(node);
}
