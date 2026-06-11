import React, {useCallback, useRef, useState} from 'react';
import axios from "axios";
import {useNavigate} from "react-router-dom";

const WritePost = ({login, reloadPosts}) => {
    const titleInputRef = useRef(null);
    const textInputRef = useRef(null);
    const [error, setError] = useState(null);

    const router = useNavigate();

    const handleSubmit = useCallback((event) => {
        event.preventDefault();

        const title = titleInputRef.current.value;
        const text = textInputRef.current.value;

        if (!login) {
            setError("Not authorized");
            return;
        }

        if (title.trim().length === 0 || text.trim().length === 0) {
            setError("Title or text can not be empty");
            return;
        }

        axios.post("/api/posts",
            { title, text },
            { headers: { "Authorization": login } }
        ).then(() => {
            if (typeof reloadPosts === "function") {
                reloadPosts();
            }
            router("/");
        }).catch((error) => {
            const data = error?.response?.data;
            const message =
                (typeof data === "string" && data) ||
                data?.message ||
                error?.message ||
                "Request failed";
            setError(message);
        });
    }, [login, reloadPosts, router]);

    return (
        <div className="form">
            <div className="header">Write Post</div>
            <div className="body">
                <form onSubmit={handleSubmit}>
                    <div className="field">
                        <div className="name">
                            <label htmlFor="title">Title</label>
                        </div>
                        <div className="value">
                            <input
                                autoFocus
                                id="title"
                                name="title"
                                ref={titleInputRef}
                                onChange={() => setError(null)}
                            />
                        </div>
                    </div>

                    <div className="field">
                        <div className="name">
                            <label htmlFor="text">Text</label>
                        </div>
                        <div className="value">
                            <textarea
                                id="text"
                                name="text"
                                ref={textInputRef}
                                onChange={() => setError(null)}
                            />
                        </div>
                    </div>

                    <div className="button-field">
                        <input type="submit" value="Write"/>
                    </div>

                    {error ? <div className={'error'}>{error}</div> : null}
                </form>
            </div>
        </div>
    );
};

export default WritePost;