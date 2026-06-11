package ru.itmo.wp.form;

import javax.validation.constraints.*;

public class UserCredentials {
    @NotBlank
    @Size(min = 2, max = 20)
    @Pattern(regexp = "[a-z]+", message = "Expected lowercase Latin letters")
    private String login;

    @NotBlank
    @Size(min = 4, max = 25)
    private String password;

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
