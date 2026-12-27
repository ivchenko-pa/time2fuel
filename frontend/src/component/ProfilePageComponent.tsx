import {useEffect, useState} from "react";
import axios from "axios";
import type {UserProfile} from "../type/UserProfile.ts";
import type {Station} from "../type/Station.ts";
import StationPreviewComponent from "./StationPreviewComponent.tsx";

export default function ProfilePageComponent() {

    const [loading, setLoading] = useState(true);
    const [userProfile, setUserProfile] = useState<UserProfile | undefined>(undefined);
    const [stations, setStations] = useState<Station[] | undefined>();
    const [stationsLoading, setStationsLoading] = useState(false);

    useEffect(() => {
        axios.get("/api/user/profile")
            .then(r => {
                setUserProfile(r.data);
                setStationsLoading(true);
                axios.get("/api/stations", {
                        params: {
                            longitude: r.data.longitude,
                            latitude: r.data.latitude
                        }
                    }
                )
                    .then((response) => {
                        setStations(response.data)
                    })
                    .catch((error) => {
                        alert("Could not get stations: " + error.response?.data?.message);
                    })
                    .finally(() => setStationsLoading(false));
            })

            .finally(() => {
                setLoading(false)
            })
    }, []);

    if (loading) return (<p>Loading...</p>);

    return (
        <section>

            <h3>Hello {userProfile?.name}!</h3>


            <p>
                <strong>Car:</strong>
                <span>{userProfile?.car?.brand} {userProfile?.car?.model}</span>
            </p>
            <p>
                <strong>Fuel:</strong>
                <span>{userProfile?.car?.fuelType?.startsWith("E")
                    ?
                    "Benzin Super " + userProfile.car.fuelType
                    :
                    "Diesel"
                }
                </span>
            </p>
            <p>
                <strong>Tank volume:</strong>
                <span>{userProfile?.car?.tankVolume}</span>
            </p>
            <p>
                <strong>Fuel consumption:</strong>
                <span>{userProfile?.car?.consumption} L/100 km</span>
            </p>

            <strong>Your location:</strong>
            <p>Latitude: {userProfile?.latitude}</p>
            <p>Longitude: {userProfile?.longitude}</p>


            <p>
                Based on your location, we can show you nearby gas stations and help you find the best fuel prices.
            </p>
            {stationsLoading && <p>Loading...</p>}
            {stations &&
                stations.map((station) => <StationPreviewComponent
                    key={station.id}
                    station={station}
                />)
            }

        </section>
    )
}