export type OpenPlzSuggestion = {
    postalCode: string,
    name: string,
    federalState: FederalState,
}

type FederalState = {
    name: string,
}