package ru.itmo.wp.model.repository.impl;

import ru.itmo.wp.model.domain.User;
import ru.itmo.wp.model.repository.UserRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserRepositoryImpl extends BaseRepositoryImpl<User> implements UserRepository {
    private static final String USER_TABLE = "User";

    @Override
    public User find(long id) {
        return findById(USER_TABLE, id);
    }

    @Override
    public User findByLogin(String login) {
        return findByColumnUnique(USER_TABLE, "login", login);
    }

    @Override
    public User findByEmail(String email) {
        return findByColumnUnique(USER_TABLE, "email", email);
    }

    @Override
    public User findByLoginAndPasswordSha(String login, String passwordSha) {
        return findByTwoColumns(USER_TABLE, "login", login, "passwordSha", passwordSha);
    }

    @Override
    public User findByEmailAndPasswordSha(String email, String passwordSha) {
        return findByTwoColumns(USER_TABLE, "email", email, "passwordSha", passwordSha);
    }

    @Override
    public List<User> findAll() {
        return findAll(USER_TABLE, "id DESC");
    }

    @Override
    public void save(User user, String passwordSha) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("login", user.getLogin());
        fields.put("email", user.getEmail());
        fields.put("passwordSha", passwordSha);
        fields.put("admin", user.isAdmin());
        save(user, fields);
    }

    @Override
    public void updateAdmin(long id, boolean admin) {
        updateBooleanFieldById(id, "admin", admin);
    }

    @Override
    protected Class<User> getModelClass() {
        return User.class;
    }

    @Override
    protected Map<String, ColumnHandler<User>> getColumnHandlers() {
        Map<String, ColumnHandler<User>> handlers = new HashMap<>();
        handlers.put("id", (user, rs, i) -> user.setId(rs.getLong(i)));
        handlers.put("login", (user, rs, i) -> user.setLogin(rs.getString(i)));
        handlers.put("email", (user, rs, i) -> user.setEmail(rs.getString(i)));
        handlers.put("creationTime", (user, rs, i) -> user.setCreationTime(rs.getTimestamp(i)));
        handlers.put("admin", (u, rs, i) -> u.setAdmin(rs.getBoolean(i)));
        return handlers;
    }

    @Override
    protected User createModel() {
        return new User();
    }
}
