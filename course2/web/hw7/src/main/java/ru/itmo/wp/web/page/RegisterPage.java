package ru.itmo.wp.web.page;

import ru.itmo.wp.model.domain.User;
import ru.itmo.wp.model.dto.RegistrationDto;
import ru.itmo.wp.model.exception.RepositoryException;
import ru.itmo.wp.model.exception.ValidationException;
import ru.itmo.wp.web.exception.RedirectException;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/** @noinspection unused*/
public class RegisterPage extends Page {
    private void action(HttpServletRequest request, Map<String, Object> view) {
        // No operations.
    }

    private void register(HttpServletRequest request, Map<String, Object> view) throws ValidationException {
        RegistrationDto registrationDto = new RegistrationDto(
                request.getParameter("login"),
                request.getParameter("email"),
                request.getParameter("password"),
                request.getParameter("passwordConfirmation")
        );

        try {
            userService.validateRegistration(registrationDto);
            userService.register(registrationDto);
            User registratedUser = userService.findByLoginOrEmailAndPassword(registrationDto.getLogin(), registrationDto.getPassword());
            setSessionUser(request, registratedUser);
            setSessionMessage(request, "You are successfully registered! Hello, " + registrationDto.getLogin());
        } catch (RepositoryException e) {
            String message = e.getMessage();
            if (message != null && message.contains("Duplicate entry")) {
                throw new ValidationException("Login or email is already in use");
            }
            String errorMessage;
            if (e.getCause() != null) {
                errorMessage = e.getCause().getMessage();
            } else {
                errorMessage = e.getMessage();
            }
            throw new ValidationException("Registration failed: " + errorMessage);
        }
        throw new RedirectException("/index");
    }
}
