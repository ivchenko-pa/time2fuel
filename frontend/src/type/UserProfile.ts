import type {Car} from "./Car.ts";

export type UserProfile = {
    name: string,
    email:string,
    latitude: string,
    longitude: string,
    car: Car | undefined,
}