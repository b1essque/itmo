package ru.itmo.wp.model.service;

import com.google.common.base.Strings;
import com.google.common.hash.Hashing;
import ru.itmo.wp.model.domain.User;
import ru.itmo.wp.model.dto.RegistrationDto;
import ru.itmo.wp.model.exception.ValidationException;
import ru.itmo.wp.model.repository.UserRepository;

import java.nio.charset.StandardCharsets;
import java.util.List;

/** @noinspection UnstableApiUsage*/
public class UserService {
    private final UserRepository userRepository;
    private static final String PASSWORD_SALT = "160e65dc7185ae4a6effd0402a32c33f9f393779";
    private static final int MAX_LOGIN_LENGTH = 20;
    private static final int MIN_PASSWORD_LENGTH = 4;
    private static final int MAX_PASSWORD_LENGTH = 25;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void validateRegistration(RegistrationDto dto) throws ValidationException {
        if (Strings.isNullOrEmpty(dto.getLogin())) {
            throw new ValidationException("Login is required");
        }
        if (!dto.getLogin().matches("[a-z]+")) {
            throw new ValidationException("Login can contain only lowercase Latin letters");
        }
        if (dto.getLogin().length() > MAX_LOGIN_LENGTH) {
            throw new ValidationException("Login can't be longer than " + MAX_LOGIN_LENGTH + " letters");
        }
        if (dto.getLogin().contains("@")) {
            throw new ValidationException("Login can't contain '@'");
        }
        if (userRepository.findByLogin(dto.getLogin()) != null) {
            throw new ValidationException("Login is already in use");
        }

        if (Strings.isNullOrEmpty(dto.getEmail())) {
            throw new ValidationException("Email is required");
        }
        if (!dto.getEmail().contains("@") || dto.getEmail().chars().filter(ch -> ch == '@').count() != 1) {
            throw new ValidationException("Invalid email");
        }
        if (userRepository.findByEmail(dto.getEmail()) != null) {
            throw new ValidationException("Email is already in use");
        }

        if (Strings.isNullOrEmpty(dto.getPassword())) {
            throw new ValidationException("Password is required");
        }
        if (dto.getPassword().length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("Password can't be shorter than " + MIN_PASSWORD_LENGTH + " characters");
        }
        if (dto.getPassword().length() > MAX_PASSWORD_LENGTH) {
            throw new ValidationException("Password can't be longer than " + MAX_PASSWORD_LENGTH + " characters");
        }

        if (Strings.isNullOrEmpty(dto.getPasswordConfirmation())) {
            throw new ValidationException("Password confirmation is required");
        }
        if (!dto.getPassword().equals(dto.getPasswordConfirmation())) {
            throw new ValidationException("Password and confirmation do not match");
        }
    }

    public void register(RegistrationDto dto) {
        User user = new User();
        user.setLogin(dto.getLogin());
        user.setEmail(dto.getEmail());
        user.setAdmin(false);
        userRepository.save(user, getPasswordSha(dto.getPassword()));
    }

    private String getPasswordSha(String password) {
        return Hashing.sha256().hashBytes((PASSWORD_SALT + password).getBytes(StandardCharsets.UTF_8)).toString();
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User find(long id) {
        return userRepository.find(id);
    }

    public void validateEnter(String loginOrEmail, String password) throws ValidationException {
        if (Strings.isNullOrEmpty(loginOrEmail)) {
            throw new ValidationException("Login or email is required");
        }
        if (Strings.isNullOrEmpty(password)) {
            throw new ValidationException("Password is required");
        }

        User user = findByLoginOrEmailAndPassword(loginOrEmail, password);
        if (user == null) {
            throw new ValidationException("Invalid login or password");
        }
    }

    public User findByLoginOrEmailAndPassword(String loginOrEmail, String password) {
        if (Strings.isNullOrEmpty(loginOrEmail)) {
            return null;
        }
        if (Strings.isNullOrEmpty(password)) {
            return null;
        }

        String passwordSha = getPasswordSha(password);

        if (loginOrEmail.contains("@")) {
            return userRepository.findByEmailAndPasswordSha(loginOrEmail, passwordSha);
        } else {
            String login = loginOrEmail.toLowerCase();
            return userRepository.findByLoginAndPasswordSha(login, passwordSha);
        }
    }

    public void setAdmin(String userIdStr, String adminStr, User currentUser) throws ValidationException {
        if (currentUser == null) {
            throw new ValidationException("You must be logged in");
        }
        if (!currentUser.isAdmin()) {
            throw new ValidationException("Only administrators can change admin status");
        }
        if (userIdStr == null || adminStr == null) {
            throw new ValidationException("Invalid parameters");
        }

        final long userId;
        try {
            userId = Long.parseLong(userIdStr);
        } catch (NumberFormatException e) {
            throw new ValidationException("Invalid user id");
        }
        final boolean admin = "true".equalsIgnoreCase(adminStr);

        User target = userRepository.find(userId);
        if (target == null) throw new ValidationException("User not found");

        userRepository.updateAdmin(userId, admin);
    }
}
