import type {Station} from "../type/Station.ts";

type StationPreviewProps = {
    station: Station,
}

function formatAddress(station: Station): string {
    const streetLine = [station.street, station.houseNumber?.trim()].filter(value => value !== undefined && value !== null && value !== "").join(" ");
    const postCode = station.postCode ? String(station.postCode).padStart(5, "0") : "";
    const cityLine = [postCode, station.place].filter(value => value !== undefined && value !== null && value !== "").join(" ");
    return [streetLine, cityLine].filter(value => value !== "").join(", ");
}

export default function StationPreviewComponent({station}: Readonly<StationPreviewProps>) {
    return (
        <div className="station-preview">
            <p>
                <strong>{station.brand ? station.brand : "NoName Station"}</strong>
                {" - "}
                {station.dist} km
                {" - "}
                <strong className={station.isOpen ? "open" : "closed"}>{station.isOpen ? "Open" : "Closed"}</strong>
            </p>
            <ul>
                <li>Super E5: {station.e5}</li>
                <li>Super E10: {station.e10}</li>
                <li>Diesel: {station.diesel}</li>
            </ul>
            <p>{formatAddress(station)}</p>
        </div>
    );
}
