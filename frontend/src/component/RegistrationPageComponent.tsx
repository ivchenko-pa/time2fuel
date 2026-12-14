import {type ChangeEvent, type SubmitEvent, useState} from "react";
import axios from "axios";
import {useNavigate} from "react-router-dom";
import type {Credentials} from "../type/Credentials.ts";

type RegistrationPageComponentProps = {
    setCredentials:(credentials:Credentials)=>void,
}

export default function RegistrationPageComponent(props:Readonly<RegistrationPageComponentProps>) {
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const nav = useNavigate();

    function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
        event.preventDefault();
        props.setCredentials({username:email, password})
        axios.post("/api/user/createNew", {email, password})
            .then(r => {
                nav("/completeProfile")
            })
            .catch(error => {
                alert("Registration error: " + error.response?.data?.message);})
    }

    return (
        <main>
            <h2>Registration</h2>

            <form onSubmit={handleSubmit}>
                <label htmlFor="email">
                    <strong>Email:</strong>
                    <input
                        type="email"
                        id="email"
                        placeholder="Email"
                        value={email}
                        onChange={(e) => setEmail(e.target.value)}
                    />
                </label>

                <label htmlFor="password">
                    <strong>Password:</strong>
                    <input
                        type="password"
                        id="password"
                        placeholder="Your password"
                        value={password}
                        onChange={(e) => setPassword(e.target.value)}
                    />
                </label>

                <button type="submit">Register me!</button>
            </form>
        </main>
    );

}