import {type SubmitEvent, useState} from "react";
import axios from "axios";
import {useNavigate} from "react-router-dom";

type RegistrationPageComponentProps = {
    setUser: (username: string) => void
}

export default function RegistrationPageComponent(props:Readonly<RegistrationPageComponentProps>) {
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const nav = useNavigate();

    function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
        event.preventDefault();
        axios.post("/api/user/createNew", {email, password})
            .then(()=> {
                return axios.post("/api/user/login", undefined, {auth: {username:email, password}})
                    .then(r => {
                        props.setUser(r.data);
                        setEmail("");
                        setPassword("");
                    })
                    .then(()=>nav("/completeProfile"))
                })
            .catch(error => {
                alert("Registration error: " + error.response?.data?.message);
            })

    }

    return (
        <main className="form-page">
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