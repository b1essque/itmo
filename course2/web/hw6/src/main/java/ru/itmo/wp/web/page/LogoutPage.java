package ru.itmo.wp.web.page;

import ru.itmo.wp.model.domain.Event;
import ru.itmo.wp.model.service.EventService;
import ru.itmo.wp.model.service.TalkService;
import ru.itmo.wp.model.service.UserService;
import ru.itmo.wp.web.exception.RedirectException;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@SuppressWarnings({"unused"})
public class LogoutPage extends Page {
    public LogoutPage(UserService userService, EventService eventService, TalkService talkService) {
        super(userService, eventService, talkService);
    }

    @Override
    protected void action(HttpServletRequest request, Map<String, Object> view) {
        Event event = new Event();
        event.setUserId(getUser().getId());
        event.setType(Event.Type.LOGOUT);
        eventService.save(event);
        removeUser(getUser());

        setMessage("Good bye. Hope to see you soon!");
        throw new RedirectException("/index");
    }
}
