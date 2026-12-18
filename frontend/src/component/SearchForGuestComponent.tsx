import {type ChangeEvent, type SubmitEvent, type UIEvent, useState} from 'react';
import type {Station} from "../type/Station.ts";
import axios from "axios";
import type {OpenPlzSuggestion} from "../type/OpenPlzSuggestion.ts";

type SearchForGuestProps = {
    setStations: (stations: Station[] | undefined) => void;
    serviceAvailable: boolean;
    setServiceAvailable: (isAvailable: boolean) => void;
    setStationsLoading: (isLoading: boolean) => void;
}

export default function SearchForGuestComponent(props: Readonly<SearchForGuestProps>) {
    const [coordinates, setCoordinates] = useState<number[]>([]);
    const [location, setLocation] = useState("");
    const [openPlzSuggestions, setOpenPlzSuggestions] = useState<OpenPlzSuggestion[]>([]);
    const [page, setPage] = useState(1);
    const [loading, setLoading] = useState(false);
    const [hasMore, setHasMore] = useState(true);


    function handleChange(e: ChangeEvent<HTMLInputElement>) {
        const value = e.target.value;
        setLocation(value);
        setCoordinates([]);
        setHasMore(true);

        if (value.length < 2) {
            setOpenPlzSuggestions([]);
            return;
        }

        setPage(1);
        setOpenPlzSuggestions([]);

        const isPostcode = "0123456789".includes(value.trim()[0]);
        const fieldName = isPostcode ? "postalCode" : "name";
        setLoading(true);
        axios.get("https://openplzapi.org/de/Localities", {
            params: {
                pageSize: 20,
                [fieldName]: "^" + value
            }
        })
            .then(response => {
                setHasMore(response.data.length === 20);
                setOpenPlzSuggestions(response.data);
            })
            .catch(error => {
                console.error(error);
            })
            .finally(() => {
                setLoading(false);
            });
    }


    function handleScroll(e: UIEvent<HTMLDivElement>) {

        const element = e.currentTarget;

        if (
            element.scrollTop + element.clientHeight >= element.scrollHeight - 10
            && !loading && hasMore
        ) {
            const nextPage = page + 1;
            const isPostcode = "0123456789".includes(location.trim()[0]);
            const fieldName = isPostcode ? "postalCode" : "name";

            setLoading(true);
            axios.get("https://openplzapi.org/de/Localities", {
                params: {
                    pageSize: 20,
                    page: nextPage,
                    [fieldName]: "^" + location
                }
            })
                .then(response => {

                    if (response.data.length === 0) {
                        return;
                    }
                    setHasMore(response.data.length === 20);
                    setOpenPlzSuggestions(prev => [...prev, ...response.data]);
                    setPage(nextPage);

                })
                .catch(error => {
                    console.error(error);
                })
                .finally(() => {
                    setLoading(false);
                });
        }
    }

    function handleSelect(item: any) {

        axios.get("https://photon.komoot.io/api/", {
            params: {
                q: item.postalCode,
                countrycode: "DE"
            }
        })
            .then(response => {
                setCoordinates([
                    response.data.features[0].geometry.coordinates[0],
                    response.data.features[0].geometry.coordinates[1]
                ]);
                setLocation(item.postalCode + ", " + item.name);
                setOpenPlzSuggestions([]);
            })
            .catch(error => {
                console.error(error);
            });
    }

    function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
        event.preventDefault()
        if (coordinates.length !== 2) {
            return;
        }
        props.setStationsLoading(true);
        props.setStations(undefined);
        axios.get("/api/stations", {
            params: {
                longitude: coordinates[0],
                latitude: coordinates[1]
            }
        })
            .then((response) => {
                props.setStations(response.data)
            })
            .catch((error) => {
                props.setServiceAvailable(false);
                alert("Could not get stations: " + error.response?.data?.message);
            })
            .finally(() => props.setStationsLoading(false));
    }

    return (
        <main>
            <strong>
                Hello, Guest! Please log in to enjoy personalized services.
            </strong>

            <form onSubmit={handleSubmit} className="location-search">
                <label htmlFor="location">
                    <input
                        type="text"
                        id="location"
                        placeholder="PLZ or Stadt"
                        value={location}
                        disabled={!props.serviceAvailable}
                        onChange={handleChange}/>
                </label>
                <button type="submit" disabled={!props.serviceAvailable || coordinates.length !== 2}>Search</button>
                {openPlzSuggestions.length > 0 &&
                    <div className="suggestions" onScroll={handleScroll}>
                        {openPlzSuggestions.map((item) => (
                            <div
                                key={item.postalCode + item.name}
                                className="suggestion-item"
                                onClick={() => handleSelect(item)}
                            >
                                <p>{item.postalCode}, {item.name}, {item.federalState.name}</p>
                            </div>
                        ))}
                    </div>
                }
            </form>
        </main>
    );
}

