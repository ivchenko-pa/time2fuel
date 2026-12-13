import {Route, Routes, useLocation, useNavigate} from "react-router-dom";
import LandingPageComponent from "./component/LandingPageComponent.tsx";
import RegistrationPageComponent from "./component/RegistrationPageComponent.tsx";
import {useEffect, useState} from "react";
import axios from "axios";
import LoginPageComponent from "./component/LoginPageComponent.tsx";
import ProfilePageComponent from "./component/ProfilePageComponent.tsx";
import type {Credentials} from "./type/Credentials.ts";
import UpdateProfilePageComponent from "./component/UpdateProfilePageComponent.tsx";

function App() {

    const [user, setUser] = useState<string>("anonymousUser")
    const [credentials, setCredentials] = useState<Credentials>({username: "", password: ""});
    const [loading, setLoading] = useState(true);
    const routLocation = useLocation().pathname;
    const nav = useNavigate();

    useEffect(() => {
        axios.get("/api/user")
            .then((r) => {
                console.log(r.data);
                setUser(r.data);
            })
            .finally(()=>setLoading(false));
    }, [])

    function logout() {
        axios.get("/api/user/logout")
            .then(() => setUser("anonymousUser"))
            .then(() => nav("/"));
    }

    if (loading) return (<p>Loading...</p>);

    return (
        <>
            <header>
                <h1>Time2Fuel</h1>
                <nav>
                    {user === 'anonymousUser' && routLocation === "/" &&
                        <button onClick={() => nav("/login")}>Log in to my Garage!</button>
                    }
                    {user != 'anonymousUser' && <label>{user}<button onClick={logout}>Logout</button></label>}
                </nav>
            </header>
            <Routes>
                <Route path={"/"} element={
                                      user === 'anonymousUser'
                                          ? <LandingPageComponent/>
                                          : <ProfilePageComponent/>
                                  }/>
                <Route path={"/newUser"} element={<RegistrationPageComponent setCredentials={setCredentials}/>}/>
                <Route path={"/completeProfile"} element={<UpdateProfilePageComponent
                    setUser={setUser}
                    credentials={credentials}
                    setCredentials={setCredentials}
                />
                }/>
                <Route path={"/login"} element={<LoginPageComponent setUser={setUser}/>}/>
            </Routes>
            <footer>
                <p>Pavlo Ivchenko</p>
                <p>Capstone Project, Java Full-Stack Development Bootcamp, 2026</p>
                <p>Creative-Commons-Lizenz “CC BY 4.0”, www.tankerkoenig.de</p>
            </footer>
        </>
    )
}

export default App
