import {type SubmitEvent, useState} from "react";
import axios from "axios";
import {useNavigate} from "react-router-dom";
import type {Car} from "../type/Car.ts";
import CarSelectionComponent from "./CarSelectionComponent.tsx";


export default function UpdateProfilePageComponent() {

    const [name, setName] = useState("");
    const [car, setCar] = useState<Car>({
        brand: "",
        model: "",
        yearOfProduction: "",
        engine: "",
        fuelType: undefined,
        consumption: "",
        tankVolume: ""
    });
    const [latitude, setLatitude] = useState("");
    const [longitude, setLongitude] = useState("");

    const nav = useNavigate();


    function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
        event.preventDefault();
        if (!car.fuelType || !car.consumption || !car.tankVolume) {
            alert("Please complete your car details first.");
            return;
        }
        axios.post("/api/user/profile", {
            name: name,
            car: car,
            latitude: latitude,
            longitude: longitude
        })
            .then(() => nav("/"))
            .catch(() => alert("Could not save your profile. Please try again."));
    }

    return (
        <main className="form-page">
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

                <CarSelectionComponent car={car} setCar={setCar}/>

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