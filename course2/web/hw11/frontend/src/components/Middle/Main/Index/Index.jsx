import React, {useMemo} from 'react';
import {useNavigate} from 'react-router-dom';

const MAX_LENGTH = 400;

const Index = ({posts = [], setPage, setSelectedPost}) => {

    const navigate = useNavigate();

    const sorted = useMemo(() => {
        const list = Array.isArray(posts) ? posts : [];
        return list.slice().sort((a, b) => {
            const timeA = a?.creationTime ? new Date(a.creationTime).getTime() : null;
            const timeB = b?.creationTime ? new Date(b.creationTime).getTime() : null;

            if (timeA != null && timeB != null && timeB !== timeA) {
                return timeB - timeA;
            }
            return (b?.id ?? 0) - (a?.id ?? 0);
        });
    }, [posts]);

    const getPreview = (text, maxLength) => {
        if (!text) return '';
        if (text.length <= maxLength) return text;
        return text.substring(0, maxLength) + '...';
    };

    const onOpenPost = (e, postId) => {
        e.preventDefault();
        navigate(`/posts/${postId}`);
    };

    return (
        <main>
            {sorted.map(post => (
                <article key={post.id}>
                    <div className="title">
                        <a href="#" onClick={(e) => onOpenPost(e, post.id)}>
                            {post.title}
                        </a>
                    </div>

                    <div className="information">
                        <div>id: {post.id}</div>
                        <div>By {post.user?.login ?? "unknown"}</div>
                    </div>

                    <div className="body">
                        {getPreview(post.text, MAX_LENGTH).split('\n').map((line, i) => (
                            <p key={i} style={{margin: '0 0 5px 0'}}>{line}</p>
                        ))}
                    </div>

                    {Array.isArray(post.attachments) && post.attachments.length > 0 && (
                        <ul className="attachment">
                            {post.attachments.map((att, i) => (
                                <li key={i}>
                                    <a href={att?.href || '#'} onClick={(e) => e.preventDefault()}>
                                        {att?.name || 'Attachment'}
                                    </a>
                                </li>
                            ))}
                        </ul>
                    )}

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
            ))}
        </main>
    );
};

export default Index;