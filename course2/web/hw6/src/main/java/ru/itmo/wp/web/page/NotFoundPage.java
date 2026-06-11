package ru.itmo.wp.web.page;

import ru.itmo.wp.model.service.EventService;
import ru.itmo.wp.model.service.TalkService;
import ru.itmo.wp.model.service.UserService;

@SuppressWarnings({"unused"})
public class NotFoundPage extends Page {
    public NotFoundPage(UserService userService, EventService eventService, TalkService talkService) {
        super(userService, eventService, talkService);
    }
}
