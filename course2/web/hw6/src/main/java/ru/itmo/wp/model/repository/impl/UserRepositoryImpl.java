package ru.itmo.wp.model.repository.impl;

import ru.itmo.wp.model.domain.User;
import ru.itmo.wp.model.repository.UserRepository;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserRepositoryImpl extends BaseRepositoryImpl<User> implements UserRepository {
    private static final Map<String, ColumnHandler<User>> COLUMN_HANDLERS;
    static {
        Map<String, ColumnHandler<User>> m = new HashMap<>();
        m.put("id", (u, rs, i) -> u.setId(rs.getLong(i)));
        m.put("login", (u, rs, i) -> u.setLogin(rs.getString(i)));
        m.put("email", (u, rs, i) -> u.setEmail(rs.getString(i)));
        m.put("creationTime", (u, rs, i) -> u.setCreationTime(rs.getTimestamp(i)));
        COLUMN_HANDLERS = Collections.unmodifiableMap(m);
    }

    @Override
    public User find(long id) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("id", id);
        return findBy(fields);
    }

    @Override
    public User findByLogin(String login) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("login", login);
        return findBy(fields);
    }

    @Override
    public User findByEmail(String email) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("email", email);
        return findBy(fields);
    }

    @Override
    public User findByEmailAndPasswordSha(String email, String passwordSha) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("email", email);
        fields.put("passwordSha", passwordSha);
        return findBy(fields);
    }

    @Override
    public User findByLoginAndPasswordSha(String login, String passwordSha) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("login", login);
        fields.put("passwordSha", passwordSha);
        return findBy(fields);
    }

    @Override
    public List<User> findAll() {
        return super.findAll();
    }

    @Override
    public List<User> findByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        String placeholders = String.join(", ", Collections.nCopies(ids.size(), "?"));
        String sqlSuffix = "WHERE id IN (" + placeholders + ")";
        return findList(sqlSuffix, ids.toArray());
    }

    @Override
    public long findCount() {
        return super.findCount();
    }

    @Override
    public void save(User user, String passwordSha) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("login", user.getLogin());
        fields.put("email", user.getEmail());
        fields.put("passwordSha", passwordSha);
        save(user, fields);
    }

    @Override
    protected Map<String, ColumnHandler<User>> getColumnHandlers() {
        return COLUMN_HANDLERS;
    }

    @Override
    protected User createModel() {
        return new User();
    }

    @Override
    protected Class<User> getModelClass() {
        return User.class;
    }
}
