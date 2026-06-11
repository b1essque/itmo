import './App.css';
import Enter from "./components/Middle/Main/Enter/Enter";
import Register from "./components/Middle/Main/Register/Register";
import Index from "./components/Middle/Main/Index/Index";
import Users from "./components/Middle/Main/Users/Users";
import NotFound from "./components/Middle/Main/NotFound/NotFound";
import WritePost from "./components/Middle/Main/WritePost/WritePost";
import Post from "./components/Middle/Main/Post/Post";
import React, {useEffect, useState} from "react";
import {BrowserRouter, Route, Routes, Navigate} from "react-router-dom";
import Application from "./Application";

function App() {

    const [login, setLogin] = useState(null)
    useEffect(() => {
        const savedLogin = localStorage.getItem("login");
        if (savedLogin) {
            setLogin(savedLogin);
        }
    }, []);

    return (
        <div className="App">
            <BrowserRouter>
                <Routes>
                    <Route
                        index={true}
                        element={<Application setLogin={setLogin} login={login} page={<Index/>}/>}
                    />
                    <Route
                        exact path={'/enter'}
                        element={<Application setLogin={setLogin} login={login} page={<Enter setLogin={setLogin}/>}/>}
                    />
                    <Route
                        path="/register"
                        element={<Application setLogin={setLogin} login={login} page={<Register setLogin={setLogin}/>}/>}
                    />
                    <Route
                        path="/users"
                        element={
                            login
                                ? <Application setLogin={setLogin} login={login} page={<Users />} />
                                : <Navigate to="/enter" replace />
                        }
                    />
                    <Route
                        path="/404"
                        element={<Application setLogin={setLogin} login={login} page={<NotFound />} />}
                    />
                    <Route
                        path="/write"
                        element={
                            login
                                ? <Application setLogin={setLogin} login={login} page={<WritePost />} />
                                : <Navigate to="/enter" replace />
                        }
                    />
                    <Route
                        path="/posts/:id"
                        element={<Application setLogin={setLogin} login={login} page={<Post />} />}
                    />
                    <Route path="*" element={<Navigate to="/404" replace />} />

                </Routes>
            </BrowserRouter>
        </div>
    );
}

export default App;
