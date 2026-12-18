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

function formatDrivingDistance(meters: number): string {
    const roundedMeters = Math.round(meters);
    if (roundedMeters < 1000) {
        return `${roundedMeters} m`;
    }
    const km = meters / 1000;
    return meters < 2000
        ? `${km.toFixed(2)} km`
        : `${km.toFixed(1)} km`;
}

function formatDrivingDuration(seconds: number): string {
    const totalSeconds = Math.round(seconds);
    if (totalSeconds < 60) {
        return `${totalSeconds} sec`;
    }
    if (totalSeconds < 300) {
        const minutes = Math.floor(totalSeconds / 60);
        const restSeconds = totalSeconds % 60;
        return `${minutes} min ${restSeconds} sec`;
    }
    if (totalSeconds <= 3600) {
        return `${Math.ceil(seconds / 60)} min`;
    }
    const totalMinutes = Math.ceil(seconds / 60);
    const hours = Math.floor(totalMinutes / 60);
    const restMinutes = totalMinutes % 60;
    return `${hours} h ${restMinutes} min`;
}

export default function StationPreviewComponent(props: Readonly<StationPreviewProps>) {
    return (
        <div className="station-preview">
            <p>
                <strong>{props.station.brand ? props.station.brand : "NoName Station"}</strong>
                {" - "}
                {props.station.dist} km
                {" - "}
                <strong className={props.station.isOpen ? "open" : "closed"}>{props.station.isOpen ? "Open" : "Closed"}</strong>
                {props.station.drivingDist != null && props.station.drivingDuration != null &&
                    <>
                    {" - "}
                    <>Travel distance: {formatDrivingDistance(props.station.drivingDist)}</>
                    {" - "}
                    <>Travel time: {formatDrivingDuration(props.station.drivingDuration)}</>
                    </>
                }
            </p>
            <ul>
                <li>Super E5: {props.station.e5}</li>
                <li>Super E10: {props.station.e10}</li>
                <li>Diesel: {props.station.diesel}</li>
            </ul>
            <p>{formatAddress(props.station)}</p>
        </div>
    );
}
