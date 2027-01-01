import type {FuelType} from "./FuelType.ts";

export type Car = {
    brand: string,
    model: string,
    yearOfProduction: string,
    engine: string,
    fuelType: FuelType | undefined,
    consumption: string,
    tankVolume: string
}