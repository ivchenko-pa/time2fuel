import SearchForGuestComponent from "./component/SearchForGuestComponent.tsx";
import {useState} from "react";
import type {Station} from "./type/Station.ts";
import StationPreviewComponent from "./component/StationPreviewComponent.tsx";

function App() {

    const [stations, setStations] = useState<Station[] | undefined>()

    return (
        <>
            <h1>Time2Fuel</h1>
            <main>
            <SearchForGuestComponent setStations={setStations}/>
            {!stations && <p>Please provide location</p>}
            {stations &&
                stations.map((station) => <StationPreviewComponent
                    key={station.id}
                    name={station.name}
                    brand={station.brand}
                    street={station.street}
                    place={station.place}/>)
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
