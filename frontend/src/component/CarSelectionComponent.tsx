import {useEffect, useRef, useState} from "react";
import type {CarBrandModelEntity} from "../type/CarBrandModelEntity.ts";
import axios from "axios";
import type {Car} from "../type/Car.ts";
import type {TechSpec} from "../type/TechSpec.ts";
import type {FuelType} from "../type/FuelType.ts";

type CarSelectionComponentProps = {
    setCar: React.Dispatch<React.SetStateAction<Car>>;
    car: Car
}

export default function CarSelectionComponent(props: Readonly<CarSelectionComponentProps>) {

    const [brands, setBrands] = useState<CarBrandModelEntity[]>([]);
    const [brandsloading, setBrandsLoading] = useState(true);
    const [brandsLoadingError, setBrandsLoadingError] = useState(false);
    const [models, setModels] = useState<CarBrandModelEntity[]>([]);
    const [modelsLoading, setModelsLoading] = useState(true);
    const [modelsLoadingError, setModelsLoadingError] = useState(false);
    const [enginesLoading, setEnginesLoading] = useState(true);
    const yearsOfProduction: number[] = [];
    const [techSpecs, setTechSpecs] = useState<TechSpec[]>([]);
    const firstRender = useRef(true);
    const [isGeminiError, setIsGeminiError] = useState(false);
    const [isGeminiUnavailable, setIsGeminiUnavailable] = useState(false);
    const [geminiErrorMessage, setGeminiErrorMessage] = useState("");
    const isOtherCar = props.car.brand === "ANDERE" || props.car.model === "ANDERE";
    const [manualSetupMode, setManualSetupMode] = useState(false);

    for (let i = new Date().getFullYear(), k = 0; i > 1886; i--, k++) {
        yearsOfProduction[k] = i;
    }

    function fetchEngines() {
        if (
            !isOtherCar &&
            props.car.brand &&
            props.car.model &&
            props.car.yearOfProduction
        ) {
            setEnginesLoading(true)
            setIsGeminiError(false)
            setIsGeminiUnavailable(false)
            setGeminiErrorMessage("")
            axios.post("/api/car/techSpecs", props.car)
                .then((r) => {
                    setTechSpecs(r.data);
                })
                .catch((e) => {
                    if (e.response?.status !== 400) {
                        setIsGeminiUnavailable(true);
                        setGeminiErrorMessage(e.response?.data?.message);
                    } else {
                        setIsGeminiError(true)
                        setGeminiErrorMessage(e.response?.data?.message)
                    }
                })
                .finally(() => {
                    setEnginesLoading(false);
                })
        }
    }

    useEffect(() => {
        fetchEngines();
    }, [props.car.yearOfProduction])

    useEffect(() => {
        if (firstRender.current) {
            firstRender.current = false;
            axios.get("/api/car/brands")
                .then((r) => {
                    setBrands(r.data);
                })
                .catch(() => {
                    setBrandsLoadingError(true);
                })
                .finally(() => setBrandsLoading(false));
        } else if (props.car.brand && !isOtherCar && !brandsLoadingError) {
            setModelsLoading(true)
            setModels([]);
            axios.get("/api/car/models", {
                params: {
                    q: props.car.brand
                }
            })
                .then((r) => {
                    setModels(r.data);
                })
                .catch(() => {
                    setModelsLoadingError(true);
                })
                .finally(() => setModelsLoading(false));
        }
    }, [props.car.brand]);

    function setBrand(brand: string) {
        setIsGeminiError(false);
        setIsGeminiUnavailable(false);
        setModelsLoadingError(false);
        brand === "ANDERE" ? setManualSetupMode(true) : setManualSetupMode(false);
        props.setCar((prev: Car) => ({
            ...prev,
            brand: brand,
            model: "",
            yearOfProduction: "",
            engine: "",
            fuelType: undefined,
            tankVolume: "",
            consumption: ""
        }));
    }

    function setModel(model: string) {
        setIsGeminiError(false);
        setIsGeminiUnavailable(false);
        model === "ANDERE" ? setManualSetupMode(true) : setManualSetupMode(false);
        props.setCar((prev: Car) => ({
            ...prev,
            model: model,
            yearOfProduction: "",
            engine: "",
            fuelType: undefined,
            tankVolume: "",
            consumption: ""
        }));
    }

    return <>
        <label htmlFor="brand">
            <strong>Car brand:</strong>
            {brandsLoadingError ?
                <input type="text" value={props.car.brand} onChange={(e) => {
                    setBrand(e.target.value);
                }} required/>
                :
                <select
                    id="brand"
                    value={props.car.brand}
                    onChange={(e) => {
                        setBrand(e.target.value);
                    }
                    }
                    disabled={brandsloading}
                    required
                >
                    <option value="">
                        {brandsloading ? 'Loading...' : 'Select car brand'}
                    </option>

                    {
                        brands.map((brand) => (
                            <option key={brand.name} value={brand.name}>
                                {brand.description}
                            </option>
                        ))
                    }
                </select>
            }
        </label>

        {props.car.brand !== "" && props.car.brand !== "ANDERE" &&
            <label htmlFor="model">
                <strong>Model:</strong>
                {(brandsLoadingError || modelsLoadingError) ?
                    <input type="text" value={props.car.model} onChange={(e) => {
                        setModel(e.target.value);
                    }} required/>
                    :
                    <select
                        id="model"
                        value={props.car.model}
                        onChange={(e) => {
                            setModel(e.target.value);
                        }
                        }
                        disabled={modelsLoading}
                        required
                    >
                        <option value="">
                            {modelsLoading ? 'Loading...' : 'Select car model'}
                        </option>

                        {
                            models.map((model) => (
                                <option key={model.name} value={model.name === "ANDERE" ? model.name : model.description}>
                                    {model.description}
                                </option>
                            ))
                        }
                    </select>
                }
            </label>
        }

        {(props.car.model !== "" || isOtherCar) &&
            <label htmlFor="yearOfProduction">
                <strong>Year of production:</strong>
                <select
                    id="yearOfProduction"
                    value={props.car.yearOfProduction}
                    onChange={(e) => {
                        setIsGeminiError(false);
                        setIsGeminiUnavailable(false);
                        setManualSetupMode(isOtherCar);
                        props.setCar((prev: Car) => isOtherCar
                            ? {...prev, yearOfProduction: e.target.value}
                            : {
                                ...prev,
                                yearOfProduction: e.target.value,
                                engine: "",
                                fuelType: undefined,
                                tankVolume: "",
                                consumption: ""
                            });
                    }
                    }
                    required
                >
                    <option value="">
                        Select year
                    </option>

                    {
                        yearsOfProduction.map((year) => (
                            <option key={year} value={year}>
                                {year}
                            </option>
                        ))
                    }
                </select>
            </label>
        }

        {(isGeminiError || isGeminiUnavailable) &&
            <div>
                <p>AI hint: {geminiErrorMessage}</p>
                {!manualSetupMode &&
                    <div>
                        {isGeminiError &&
                            <p>You can adjust input above or proceed with setting manually if you believe
                                everything is
                                properly set.</p>
                        }
                        {isGeminiUnavailable &&

                            <div>
                                <p>You can let AI assistant to try again or proceed with setting manually</p>
                                <input type="button" value="Let AI Assistant to try again!" onClick={() => {
                                    fetchEngines();
                                }}/>
                            </div>
                        }

                        <input type="button" value="Proceed with setting manually" onClick={() => {
                            setIsGeminiUnavailable(false);
                            setManualSetupMode(true)
                        }}/>
                    </div>
                }
                {manualSetupMode &&
                    <strong>Set Fuel type, Consumption and Tank volume:</strong>
                }
            </div>
        }

        {props.car.yearOfProduction !== "" && !isGeminiError && !isGeminiUnavailable && !manualSetupMode &&
            <label htmlFor="engine">
                <strong>Engine:</strong>
                <select
                    id="engine"
                    value={props.car.engine}
                    onChange={(e) => {
                        const techSpec = techSpecs.filter((techSpec) => {
                            return techSpec.engine === e.target.value
                        })[0]
                        props.setCar((prev: Car) => ({
                            ...prev,
                            engine: e.target.value === "" ? "" : techSpec.engine,
                            fuelType: e.target.value === "" ? undefined : techSpec.fuelType === "BENZIN" ? "E5" : "DIESEL",
                            consumption: e.target.value === "" ? "" : techSpec.consumption,
                            tankVolume: e.target.value === "" ? "" : techSpec.tankVolume
                        }));
                    }
                    }

                    disabled={enginesLoading}
                    required
                >
                    <option value="">
                        {enginesLoading ? 'Loading...' : 'Select engine'}
                    </option>

                    {
                        techSpecs.map((techSpec) => (
                            <option key={techSpec.engine} value={techSpec.engine}>
                                {techSpec.engine}
                            </option>
                        ))
                    }
                </select>
            </label>
        }

        {(props.car.fuelType === "E5" || props.car.fuelType === "E10") && !manualSetupMode &&
            <label>
                <strong>Benzin type:</strong>
                <label>
                    <input
                        type="radio"
                        name="fuelType"
                        value="E10"
                        checked={props.car.fuelType === "E10"}
                        onChange={() => {
                            props.setCar((prev: Car) => ({
                                ...prev,
                                fuelType: "E10",
                            }));
                        }}
                    />
                    Super E10
                </label>

                <label>
                    <input
                        type="radio"
                        name="fuelType"
                        value="E5"
                        checked={props.car.fuelType === "E5"}
                        onChange={() => {
                            props.setCar((prev: Car) => ({
                                ...prev,
                                fuelType: "E5",
                            }));
                        }}
                    />
                    Super E5
                </label>
            </label>
        }

        {manualSetupMode &&
            <label htmlFor="fuelType">
                <strong>Fuel type:</strong>
                <select
                    id="fuelType"
                    value={props.car.fuelType}
                    onChange={(e) => {

                        props.setCar((prev: Car) => ({
                            ...prev,
                            fuelType: e.target.value === "" ? undefined : e.target.value as FuelType,
                        }));
                    }
                    }
                    required
                >
                    <option value="">
                        Select fuel type
                    </option>
                    <option value="DIESEL">
                        Diesel
                    </option>
                    <option value="E5">
                        Benzin Super E5
                    </option>
                    <option value="E10">
                        Benzin Super E10
                    </option>

                </select>
            </label>
        }

        {(props.car.engine !== "" || manualSetupMode) &&
            <label htmlFor="consumption">
                <strong>Fuel consumption (L/100 km):</strong>
                <input
                    type="number"
                    id="consumption"
                    value={props.car.consumption}
                    placeholder="e.g. 6.5"
                    onChange={e => {
                        props.setCar((prev: Car) => ({
                            ...prev,
                            consumption: e.target.value
                        }));
                    }
                    }
                    min="0"
                    step="0.1"
                    required
                />
            </label>
        }

        {(props.car.engine !== "" || manualSetupMode) &&
            <label htmlFor="tankVolume">
                <strong>Tank volume (Liters):</strong>
                <input
                    type="number"
                    id="tankVolume"
                    value={props.car.tankVolume}
                    placeholder="e.g. 40"
                    onChange={e => {
                        props.setCar((prev: Car) => ({
                            ...prev,
                            tankVolume: e.target.value
                        }));
                    }
                    }
                    min="0"
                    step="1"
                    required
                />
            </label>
        }
    </>
}