import React, {useEffect, useState} from 'react';
import axios from "axios";
import {useNavigate, useParams} from "react-router-dom";

const Post = () => {
    const {id} = useParams();
    const router = useNavigate();

    const [post, setPost] = useState(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        setLoading(true);
        axios.get(`/api/posts/${id}`)
            .then((response) => {
                setPost(response.data);
                setLoading(false);
            })
            .catch((error) => {
                setLoading(false);
                if (error?.response?.status === 404) {
                    router("/404", { replace: true });
                    return;
                }
                console.log(error);
            });
    }, [id, router]);

    if (loading) {
        return <main><p>Loading...</p></main>;
    }

    if (!post) {
        return (
            <main>
                <p>Post not found</p>
                <p>
                    <a href="#" onClick={(e) => { e.preventDefault(); router("/"); }}>
                        Back
                    </a>
                </p>
            </main>
        );
    }

    return (
        <main>
            <article>
                <div className="title">
                    <a href="#" onClick={(e) => e.preventDefault()}>{post.title}</a>
                </div>

                <div className="information">
                    <div>id: {post.id}</div>
                    <div>By {post.user?.login ?? "unknown"}</div>
                </div>

                <div className="body">
                    {String(post.text ?? "").split('\n').map((line, i) => (
                        <p key={i}>{line}</p>
                    ))}
                </div>

                <div className="footer">
                    <div className="left">
                        <img src="/img/voteup.png" alt="vote up" />
                        <span className="positive-score">
                                {post.score != null ? (post.score > 0 ? `+${post.score}` : post.score) : 0}
                            </span>
                        <img src="/img/votedown.png" alt="vote down" />
                    </div>
                    <div className="right">
                        <img src="/img/date_16x16.png" alt="date" />
                        {post.creationTime ? new Date(post.creationTime).toLocaleString() : ""}
                        <img src="/img/comments_16x16.png" alt="comments" />
                        Comments: {Array.isArray(post.comments) ? post.comments.length : 0}
                    </div>
                </div>
            </article>
        </main>
    );
};

export default Post;