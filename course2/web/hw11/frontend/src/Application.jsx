import './App.css';
import React, {useEffect, useState} from "react";
import Middle from "./components/Middle/Middle";
import Footer from "./components/Footer/Footer";
import Header from "./components/Header/Header";
import axios from "axios";

function Application({page, login, setLogin}) {

    const [posts, setPosts] = useState(null)

    const reloadPosts = () => {
        axios.get("/api/posts").then((response)=>{
            setPosts(response.data)
        }).catch((error)=>{
            console.log(error)
        })
    };

    useEffect(() => {
        reloadPosts()
    }, []);

    const pageWithPosts =
        React.isValidElement(page)
            ? React.cloneElement(page, {posts, reloadPosts, login})
            : page;

    return (
        <div>
            <Header setLogin={setLogin} login={login}/>
            <Middle
                posts={posts}
                page={pageWithPosts}
            />
            <Footer/>
        </div>
    );
}

export default Application;