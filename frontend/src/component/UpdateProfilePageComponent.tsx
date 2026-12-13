import {type ChangeEvent, type SubmitEvent, useState} from "react";
import axios from "axios";
import {useNavigate} from "react-router-dom";
import type {Credentials} from "../type/Credentials.ts";

type UpdateProfilePageComponentProps = {
    credentials: Credentials,
    setCredentials: (credentials: Credentials) => void,
    setUser:(username:string) => void
}

export default function UpdateProfilePageComponent(props: Readonly<UpdateProfilePageComponentProps>) {

    const [name, setName] = useState("");
    const [car, setCar] = useState("");
    const [consumption, setConsumption] = useState("");
    const [latitude, setLatitude] = useState("");
    const [longitude, setLongitude] = useState("");
    const nav = useNavigate();

    function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
        event.preventDefault();
        console.log(props.credentials);
        axios.post("/api/user/login", undefined, {auth: props.credentials})
            .then(r => {
                props.setUser(r.data);
                props.setCredentials({username: "", password: ""});
            }).then(()=>{
            axios.post("/api/user/profile", {name: name, car: car, consumption: consumption, latitude:latitude, longitude:longitude})
                .then(r => {
                    console.log(r.data);
                    nav("/")
                })
                .catch(e => console.log(e));}
        );
    }

    return (
        <main>
            <section>
                Welcome aboard! Please complete your profile
                to receive personalized recommendations.
            </section>

            <form onSubmit={handleSubmit}>
                <label htmlFor="name">
                    <strong>Name:</strong>
                    <input
                        type="text"
                        id="name"
                        placeholder="Your name"
                        value={name}
                        onChange={e => setName(e.target.value)}
                        required
                    />
                </label>

                <label htmlFor="car">
                    <strong>Car:</strong>
                    <input
                        type="text"
                        id="car"
                        placeholder="e.g. Volkswagen Golf"
                        value={car}
                        onChange={e => setCar(e.target.value)}
                        required
                    />
                </label>

                <label htmlFor="consumption">
                    <strong>Fuel consumption (L/100 km):</strong>
                    <input
                        type="number"
                        id="consumption"
                        placeholder="e.g. 6.5"
                        value={consumption}
                        onChange={e => setConsumption(e.target.value)}
                        min="0"
                        step="0.1"
                        required
                    />
                </label>

                <label htmlFor="latitude">
                    <strong>Latitude:</strong>
                    <input
                        type="number"
                        id="latitude"
                        placeholder="e.g. 48.5200"
                        value={latitude}
                        onChange={e => setLatitude(e.target.value)}
                        min="-90"
                        max="90"
                        step="any"
                        required
                    />
                </label>

                <label htmlFor="longitude">
                    <strong>Longitude:</strong>
                    <input
                        type="number"
                        id="longitude"
                        placeholder="e.g. 9.0400"
                        value={longitude}
                        onChange={e => setLongitude(e.target.value)}
                        min="-180"
                        max="180"
                        step="any"
                        required
                    />
                </label>

                <button type="submit">Complete profile!</button>
            </form>
        </main>
    );

}