import SearchForGuestComponent from "./component/SearchForGuestComponent.tsx";
import {useState} from "react";
import type {Station} from "./type/Station.ts";
import StationPreviewComponent from "./component/StationPreviewComponent.tsx";

function App() {

    const [stations, setStations] = useState<Station[] | undefined>()
    const [serviceAvailable, setServiceAvailable] = useState(true);

    return (
        <>
            <h1>Time2Fuel</h1>
            <main>
            <SearchForGuestComponent setStations={setStations} setServiceAvailable={setServiceAvailable} serviceAvailable={serviceAvailable}/>
            {!stations && serviceAvailable && <p>Please provide location</p>}
            {!serviceAvailable && <p>Service is down currently. Please report to admin. (TBD in future)</p>}
            {stations &&
                stations.map((station) => <StationPreviewComponent
                    key={station.id}
                    station={station}/>)
            }
            </main>
            <footer>
                <p>Pavlo Ivchenko</p>
                <p>Capstone Project, Java Full-Stack Development Bootcamp, 2026</p>
                <p>Creative-Commons-Lizenz “CC BY 4.0”, www.tankerkoenig.de</p>
            </footer>
        </>
    )
}

export default App
