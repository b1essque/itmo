import React, { useEffect, useState } from 'react';
import axios from 'axios';

const Users = () => {
    const [users, setUsers] = useState([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        axios.get('/api/users')
            .then(response => {
                setUsers(response.data);
                setLoading(false);
            })
            .catch(error => {
                console.error('Failed to fetch users:', error);
                setLoading(false);
            });
    }, []);

    if (loading) {
        return <div>Loading users...</div>;
    }

    return (
        <div className="datatable">
            <div className="caption">All Users</div>
            <table>
                <thead>
                <tr>
                    <th>Id</th>
                    <th>Login</th>
                </tr>
                </thead>
                <tbody>
                {users
                    .slice()
                    .sort((a, b) => a.id - b.id)
                    .map(user => (
                        <tr key={user.id}>
                            <td>{user.id}</td>
                            <td>{user.login}</td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );
};

export default Users;