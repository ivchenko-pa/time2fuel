import {useEffect, useState} from "react";
import axios from "axios";
import type {UserProfile} from "../type/UserProfile.ts";
import type {Station} from "../type/Station.ts";
import StationPreviewComponent from "./StationPreviewComponent.tsx";

type ProfilePageComponentProps={
    user:string,
}

export default function ProfilePageComponent(props: Readonly<ProfilePageComponentProps>) {

    const [loading, setLoading] = useState(true);
    const [userProfile, setUserProfile] = useState<UserProfile | undefined>(undefined);
    const [stations, setStations] = useState<Station[] | undefined>();

    useEffect(() => {
        axios.get("/api/user/profile")
            .then(r => {
                setUserProfile(r.data);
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
                    });
            })

            .finally(() => {
                console.log(userProfile)
                setLoading(false)
            })
    }, []);

    if (loading) return (<p>Loading...</p>);

    return (
        <section>

            <h3>Hello {userProfile?.name}!</h3>


            <p>
                <strong>Car:</strong>
                <span>{userProfile?.car}</span>
            </p>

            <p>
                <strong>Fuel consumption:</strong>
                <span>{userProfile?.consumption} L/100 km</span>
            </p>

            <strong>Your location:</strong>
            <p>Latitude: {userProfile?.latitude}</p>
            <p>Longitude: {userProfile?.longitude}</p>


            <p>
                Based on your location, we can show you nearby gas stations and help you find the best fuel prices.
            </p>
            {stations &&
                stations.map((station) => <StationPreviewComponent
                                                            key={station.id}
                                                            station={station}
                                                            user={props.user}/>)
            }

        </section>
    )
}