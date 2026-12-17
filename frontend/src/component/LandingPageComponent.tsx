import {useState} from "react";
import type {Station} from "../type/Station.ts";
import SearchForGuestComponent from "./SearchForGuestComponent.tsx";
import StationPreviewComponent from "./StationPreviewComponent.tsx";

type LandingPageComponentProps={
    user:string,
}

export default function LandingPageComponent(props: Readonly<LandingPageComponentProps>) {

    const [stations, setStations] = useState<Station[] | undefined>()
    const [serviceAvailable, setServiceAvailable] = useState(true);

    return (<main>
        <SearchForGuestComponent setStations={setStations} setServiceAvailable={setServiceAvailable}
                                 serviceAvailable={serviceAvailable}/>
        {!stations && serviceAvailable && <p>Please provide location</p>}
        {!serviceAvailable && <p>Service is down currently. Please report to admin. (TBD in future)</p>}
        {stations &&
            stations.map((station) => <StationPreviewComponent
                key={station.id}
                station={station}
                user={props.user}/>)
        }
    </main>);
}