package ru.itmo.wp.model.dto;

public class RegistrationDto {
    private String login;
    private String email;
    private String password;
    private String passwordConfirmation;

    public RegistrationDto() {
    }

    public RegistrationDto(String login, String email, String password, String passwordConfirmation) {
        this.login = login;
        this.email = email;
        this.password = password;
        this.passwordConfirmation = passwordConfirmation;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPasswordConfirmation() {
        return passwordConfirmation;
    }

    public void setPasswordConfirmation(String passwordConfirmation) {
        this.passwordConfirmation = passwordConfirmation;
    }
}