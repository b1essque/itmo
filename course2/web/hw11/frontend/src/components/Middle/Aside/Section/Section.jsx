import React from 'react';
import {useNavigate} from "react-router-dom";

const MAX_LENGTH = 25;

const Section = ({post}) => {

    const router = useNavigate();

    const getPreview = () => {
        if (post.text.length > MAX_LENGTH) return post.text.substring(0, MAX_LENGTH) + '...';
        return post.text;
    }

    return (
        <section>
            <div className="header">
                {post.title}
            </div>
            <div className="body">
                {getPreview().split('\n').map((line, i) => (
                    <p key={i}>{line}</p>
                ))}
            </div>
            <div className="footer">
                <a href="#" onClick={(e) => {
                    e.preventDefault();
                    router(`/posts/${post.id}`);
                }}>View all</a>
            </div>
        </section>
    );
};

export default Section;