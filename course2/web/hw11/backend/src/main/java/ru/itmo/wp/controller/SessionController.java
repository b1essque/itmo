package ru.itmo.wp.controller;

import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.itmo.wp.domain.User;
import ru.itmo.wp.form.UserCredentials;
import ru.itmo.wp.form.validator.UserCredentialsEnterValidator;

import javax.validation.Valid;

@RestController
@RequestMapping("/api")
public class SessionController {
    private final UserCredentialsEnterValidator userCredentialsEnterValidator;

    public SessionController(UserCredentialsEnterValidator userCredentialsEnterValidator) {
        this.userCredentialsEnterValidator = userCredentialsEnterValidator;
    }

    @PostMapping("/sessions")
    public Object enter(@Valid @RequestBody UserCredentials userCredentials, BindingResult bindingResult) {
        userCredentialsEnterValidator.validate(userCredentials, bindingResult);

        if (bindingResult.hasErrors()) {
            return bindingResult.getAllErrors().get(0).getDefaultMessage();
        }

        User user = new User();
        user.setLogin(userCredentials.getLogin());
        return user;
    }
}