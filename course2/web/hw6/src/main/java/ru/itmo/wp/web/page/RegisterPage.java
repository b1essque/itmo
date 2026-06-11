package ru.itmo.wp.web.page;

import ru.itmo.wp.model.domain.User;
import ru.itmo.wp.model.dto.RegistrationDto;
import ru.itmo.wp.model.exception.ValidationException;
import ru.itmo.wp.model.service.EventService;
import ru.itmo.wp.model.service.TalkService;
import ru.itmo.wp.model.service.UserService;
import ru.itmo.wp.web.exception.RedirectException;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@SuppressWarnings({"unused"})
public class RegisterPage extends Page {
    public RegisterPage(UserService userService, EventService eventService, TalkService talkService) {
        super(userService, eventService, talkService);
    }

    private void register(HttpServletRequest request, Map<String, Object> view) throws ValidationException {
        RegistrationDto registrationDto = new RegistrationDto(
                request.getParameter("login"),
                request.getParameter("email"),
                request.getParameter("password"),
                request.getParameter("passwordConfirmation")
        );

        userService.validateRegistration(registrationDto);
        userService.register(registrationDto);

        User registeredUser = userService.findByLoginOrEmailAndPassword(registrationDto.getLogin(), registrationDto.getPassword());
        eventService.saveEnter(registeredUser.getId());
        setUser(registeredUser);
        setMessage("You are successfully registered! Hello, " + registrationDto.getLogin());

        throw new RedirectException("/index");
    }
}