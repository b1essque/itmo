package ru.itmo.wp.web.page;

import ru.itmo.wp.model.domain.User;
import ru.itmo.wp.model.service.EventService;
import ru.itmo.wp.model.service.TalkService;
import ru.itmo.wp.model.service.UserService;
import com.google.common.base.Strings;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.Map;

public abstract class Page {
    private static final String SESSION_USER_KEY = "user";
    private static final String SESSION_MESSAGE_KEY = "message";

    protected final UserService userService;
    protected final EventService eventService;
    protected final TalkService talkService;
    private static HttpServletRequest request;

    protected Page(UserService userService, EventService eventService, TalkService talkService) {
        this.userService = userService;
        this.eventService = eventService;
        this.talkService = talkService;
    }

    protected void before(HttpServletRequest request, Map<String, Object> view) {
        Page.request = request;

        User user = getUser();
        if (user != null) {
            view.put("user", user);
        }

        putMessage(view);
        view.put("userCount", userService.findCount());
    }

    protected void after(HttpServletRequest request, Map<String, Object> view) {
        view.put("userCount", userService.findCount());
    }

    protected void action(HttpServletRequest request, Map<String, Object> view) {
    }

    protected User getUser() {
        return (User) getSession().getAttribute(SESSION_USER_KEY);
    }

    protected void setUser(User user) {
        getSession().setAttribute(SESSION_USER_KEY, user);
    }

    protected void removeUser(User user) {
        getSession().removeAttribute(SESSION_USER_KEY);
    }

    protected void setMessage(String message) {
        getSession().setAttribute(SESSION_MESSAGE_KEY, message);
    }

    private HttpSession getSession() {
        return request.getSession();
    }

    private void putMessage(Map<String, Object> view) {
        String message = (String) getSession().getAttribute(SESSION_MESSAGE_KEY);
        if (!Strings.isNullOrEmpty(message)) {
            view.put(SESSION_MESSAGE_KEY, message);
            getSession().removeAttribute(SESSION_MESSAGE_KEY);
        }
    }

}
