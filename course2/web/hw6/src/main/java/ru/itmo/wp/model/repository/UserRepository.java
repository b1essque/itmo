package ru.itmo.wp.model.repository;

import ru.itmo.wp.model.domain.User;

import java.util.List;

public interface UserRepository {
    User find(long id);

    User findByLogin(String login);

    User findByEmail(String email);

    User findByEmailAndPasswordSha(String email, String passwordSha);

    User findByLoginAndPasswordSha(String login, String passwordSha);

    List<User> findAll();

    List<User> findByIds(List<Long> ids);

    void save(User user, String passwordSha);

    long findCount();
}
