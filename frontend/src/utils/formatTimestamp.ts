export function formatTimestamp(timestamp: string): string {
    const formatted = new Intl.DateTimeFormat("de-CH", {
        day: "2-digit",
        month: "2-digit",
        hour: "2-digit",
        minute: "2-digit",
        hour12: false,
    }).format(new Date(timestamp));

    return formatted.replace(",", "");
}
