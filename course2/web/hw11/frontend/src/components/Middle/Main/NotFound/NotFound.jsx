import React from "react";
import {useNavigate} from "react-router-dom";

const NotFound = () => {
    const router = useNavigate();

    return (
        <div>
            <h2>404</h2>
            <p>Page not found</p>
            <a href="#" onClick={(e) => {
                e.preventDefault();
                router("/");
            }}>Home</a>
        </div>
    );
};

export default NotFound;