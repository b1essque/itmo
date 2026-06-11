import React, {useCallback, useRef, useState} from 'react';
import axios from "axios";
import {useNavigate} from "react-router-dom";

const MIN_LOGIN_LENGTH = 2;
const MAX_LOGIN_LENGTH = 20;
const MIN_PASSWORD_LENGTH = 4;
const MAX_PASSWORD_LENGTH = 25;
const LOGIN_PATTERN = /^[a-z]+$/;

const Register = ({setLogin}) => {
    const loginInputRef = useRef(null);
    const passwordInputRef = useRef(null);
    const [error, setError] = useState(null);

    const router = useNavigate();

    const onRegister = useCallback(() => {
        const login = loginInputRef.current.value;
        const password = passwordInputRef.current.value;

        if (login.trim().length === 0 || password.length === 0) {
            setError("Password or login could not be empty");
            return;
        }
        if (login.length < MIN_LOGIN_LENGTH || login.length > MAX_LOGIN_LENGTH) {
            setError(`Login length must be between ${MIN_LOGIN_LENGTH} and ${MAX_LOGIN_LENGTH}`);
            return;
        }
        if (!LOGIN_PATTERN.test(login)) {
            setError("Login can contain only lowercase Latin letters");
            return;
        }
        if (password.length < MIN_PASSWORD_LENGTH || password.length > MAX_PASSWORD_LENGTH) {
            setError(`Password length must be between ${MIN_PASSWORD_LENGTH} and ${MAX_PASSWORD_LENGTH}`);
            return;
        }

        axios.post("/api/users", { login, password })
            .then(() => {
                localStorage.setItem("login", login);
                setLogin(login);
                router("/");
            })
            .catch((error) => {
                const data = error?.response?.data;
                const message =
                    (typeof data === "string" && data) ||
                    data?.message ||
                    error?.message ||
                    "Request failed";
                setError(message);
            });
    }, [router, setLogin]);

    return (
        <div className="enter form-box">
            <div className="header">Register</div>
            <div className="body">
                <form onSubmit={event => {
                    event.preventDefault();
                    onRegister();
                }}>
                    <div className="field">
                        <div className="name">
                            <label htmlFor="login">Login</label>
                        </div>
                        <div className="value">
                            <input
                                autoFocus
                                name="login"
                                ref={loginInputRef}
                                onChange={() => setError(null)}
                            />
                        </div>
                    </div>
                    <div className="field">
                        <div className="name">
                            <label htmlFor="password">Password</label>
                        </div>
                        <div className="value">
                            <input
                                name="password"
                                type="password"
                                ref={passwordInputRef}
                                onChange={() => setError(null)}
                            />
                        </div>
                    </div>

                    {error ? <div className={'error'}>{error}</div> : null}

                    <div className="button-field">
                        <input type="submit" value="Register"/>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default Register;