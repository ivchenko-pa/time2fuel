import type {Station} from "../type/Station.ts";

type StationPreviewProps = {
    station: Station,
    user: string,
}

function formatAddress(station: Station): string {
    const streetLine = [station.street, station.houseNumber?.trim()].filter(value => value !== undefined && value !== null && value !== "").join(" ");
    const postCode = station.postCode ? String(station.postCode).padStart(5, "0") : "";
    const cityLine = [postCode, station.place].filter(value => value !== undefined && value !== null && value !== "").join(" ");
    return [streetLine, cityLine].filter(value => value !== "").join(", ");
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
                {props.user !== 'anonymousUser' &&
                    <>
                    {" - "}
                    <>Travel distance: {props.station.drivingDist/1000} km</>
                    {" - "}
                    <>Travel time: {props.station.drivingDuration/60} minutes</>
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
