import {useState} from "react";
import type {Station} from "../type/Station.ts";
import SearchForGuestComponent from "./SearchForGuestComponent.tsx";
import StationPreviewComponent from "./StationPreviewComponent.tsx";

export default function LandingPageComponent() {

    const [stations, setStations] = useState<Station[] | undefined>()
    const [serviceAvailable, setServiceAvailable] = useState(true);
    const [stationsLoading, setStationsLoading] = useState(false);

    return (<main>
        <SearchForGuestComponent setStations={setStations} setServiceAvailable={setServiceAvailable}
                                 serviceAvailable={serviceAvailable}
                                 setStationsLoading={setStationsLoading}/>
        {stationsLoading && <p>Loading...</p>}
        {!stations && !stationsLoading && serviceAvailable && <p>Please provide location</p>}
        {!serviceAvailable && <p>Service is down currently. Please report to admin. (TBD in future)</p>}
        {stations &&
            stations.map((station) => <StationPreviewComponent
                                                            key={station.id}
                                                            station={station}
                                                        />)
        }
    </main>);
}