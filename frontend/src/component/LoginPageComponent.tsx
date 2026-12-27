import {type SubmitEvent, useState} from "react";
import axios from "axios";
import {useNavigate} from "react-router-dom";

type LoginPageComponentProps = {
    setUser: (username: string) => void
}
export default function LoginPageComponent(props: Readonly<LoginPageComponentProps>) {

    const [email, setEmail] = useState<string>("")
    const [password, setPassword] = useState<string>("")
    const nav = useNavigate();

    function submitLogin(e: SubmitEvent<HTMLFormElement>) {
        e.preventDefault()
        axios.post("/api/user/login", undefined, {auth: {username: email, password}})
            .then(r => {
                props.setUser(r.data);
                setPassword("");
                nav("/");
            })
            .catch(() => {
                alert("Login error: Email or password is not correct, or user doesn't exist.");
            })
    }

    return (
        <main className="form-page">
            <h2>Login</h2>
            <form onSubmit={submitLogin}>
                <label htmlFor="email">
                    <strong>Email:</strong>
                    <input
                        id="email"
                        type="email"
                        placeholder="Please enter your email"
                        value={email}
                        onChange={e => setEmail(e.target.value)}
                        required
                    />
                </label>

                <label htmlFor="password">
                    <strong>Password:</strong>
                    <input
                        id="password"
                        type="password"
                        placeholder="Please enter your password"
                        value={password}
                        onChange={e => setPassword(e.target.value)}
                        required
                    />
                </label>

                <button type="submit">Login</button>
            </form>

            <p>
                I'm new here and would like to create an account.
                <button onClick={() => nav("/newUser")}>
                    Create account
                </button>
            </p>

        </main>
    )
}