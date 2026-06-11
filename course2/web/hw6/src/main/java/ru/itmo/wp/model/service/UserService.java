package ru.itmo.wp.model.service;

import java.util.function.Predicate;
import com.google.common.base.Strings;
import com.google.common.hash.Hashing;
import ru.itmo.wp.model.domain.User;
import ru.itmo.wp.model.dto.RegistrationDto;
import ru.itmo.wp.model.exception.ValidationException;
import ru.itmo.wp.model.repository.UserRepository;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class UserService {
    private static final String PASSWORD_SALT = "1174f9d7bc21e00e9a5fd0a783a44c9a9f73413c";
    private static final int MIN_LOGIN_LENGTH = 1;
    private static final int MAX_LOGIN_LENGTH = 8;
    private static final int MIN_PASSWORD_LENGTH = 4;
    private static final int MAX_PASSWORD_LENGTH = 64;

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    public void validateRegistration(RegistrationDto registrationDto) throws ValidationException {
        Map<Predicate<RegistrationDto>, String> validators = new LinkedHashMap<>();

        validators.put(dto -> Strings.isNullOrEmpty(dto.getLogin()), "Login is required");
        validators.put(dto -> !dto.getLogin().matches("[a-z]+"), "Login can contain only lowercase Latin letters");
        validators.put(dto -> dto.getLogin().contains("@"), "Login can't contain '@' character");
        validators.put(dto -> dto.getLogin().length() > MAX_LOGIN_LENGTH,
                "Login can't be longer than " + MAX_LOGIN_LENGTH + " letters");
        validators.put(dto -> userRepository.findByLogin(dto.getLogin()) != null, "Login is already in use");

        validators.put(dto -> Strings.isNullOrEmpty(dto.getEmail()), "Email is required");
        validators.put(dto -> {
            if (dto.getEmail() == null) return false;
            return !dto.getEmail().contains("@");
        }, "Wrong email");
        validators.put(dto -> {
            if (dto.getEmail() == null) return false;
            long atCount = dto.getEmail().chars().filter(ch -> ch == '@').count();
            return atCount != 1;
        }, "Email can contain one '@' character");
        validators.put(dto -> userRepository.findByEmail(dto.getEmail()) != null, "Email is already in use");

        validators.put(dto -> Strings.isNullOrEmpty(dto.getPassword()), "Password is required");
        validators.put(dto -> dto.getPassword() != null && dto.getPassword().length() < MIN_PASSWORD_LENGTH,
                "Password can't be shorter than " + MIN_PASSWORD_LENGTH + " characters");
        validators.put(dto -> dto.getPassword() != null && dto.getPassword().length() > MAX_PASSWORD_LENGTH,
                "Password can't be longer than " + MAX_PASSWORD_LENGTH + " characters");
        validators.put(dto -> Strings.isNullOrEmpty(dto.getPasswordConfirmation()),
                "Password confirmation is required");
        validators.put(dto -> !dto.getPassword().equals(dto.getPasswordConfirmation()),
                "Password and password confirmation do not match");

        for (Map.Entry<Predicate<RegistrationDto>, String> validator : validators.entrySet()) {
            if (validator.getKey().test(registrationDto)) {
                throw new ValidationException(validator.getValue());
            }
        }
    }

    public void register(RegistrationDto registrationDto) {
        User user = new User();
        user.setLogin(registrationDto.getLogin());
        user.setEmail(registrationDto.getEmail());
        userRepository.save(user, getPasswordSha(registrationDto.getPassword()));
    }

    private String getPasswordSha(String password) {
        return Hashing.sha256().hashBytes((PASSWORD_SALT + password).getBytes(StandardCharsets.UTF_8)).toString();
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public List<User> findByIds(List<Long> ids) {
        return userRepository.findByIds(ids);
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

    public long findCount() {
        return userRepository.findCount();
    }
}
