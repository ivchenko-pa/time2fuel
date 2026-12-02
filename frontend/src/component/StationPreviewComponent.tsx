import React from 'react';

type StationPreviewProps = {
    name: string,
    brand: string,
    street: string,
    place: string,
}

export default function StationPreviewComponent(props: Readonly<StationPreviewProps>) {
    return (
        <div>
            <p>{props.brand}</p>
            <p>{props.name}</p>
            <p>{props.street}</p>
            <p>{props.place}</p>
        </div>
    );
}