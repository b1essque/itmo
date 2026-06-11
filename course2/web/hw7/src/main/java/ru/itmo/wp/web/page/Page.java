package ru.itmo.wp.web.page;

import ru.itmo.wp.model.domain.User;
import ru.itmo.wp.model.exception.ValidationException;
import ru.itmo.wp.model.service.ArticleService;
import ru.itmo.wp.model.service.UserService;
import ru.itmo.wp.web.FrontServlet;

import javax.servlet.http.HttpServletRequest;

public abstract class Page {
    private static final String SESSION_USER_KEY = "user";
    private static final String SESSION_MESSAGE_KEY = "message";

    protected final UserService userService;
    protected final ArticleService articleService;

    protected Page() {
        this(FrontServlet.getUserService(), FrontServlet.getArticleService());
    }

    private Page(UserService userService, ArticleService articleService) {
        this.userService = userService;
        this.articleService = articleService;
    }

    protected User getSessionUser(HttpServletRequest request) {
        return (User) request.getSession().getAttribute(SESSION_USER_KEY);
    }

    protected void setSessionUser(HttpServletRequest request, User user) {
        if (user == null) {
            request.getSession().removeAttribute(SESSION_USER_KEY);
        } else {
            request.getSession().setAttribute(SESSION_USER_KEY, user);
        }
    }

    protected void setSessionMessage(HttpServletRequest request, String message) {
        if (message == null) {
            request.getSession().removeAttribute(SESSION_MESSAGE_KEY);
        } else {
            request.getSession().setAttribute(SESSION_MESSAGE_KEY, message);
        }
    }

    protected String takeSessionMessage(HttpServletRequest request) {
        Object value = request.getSession().getAttribute(SESSION_MESSAGE_KEY);
        if (value instanceof String) {
            request.getSession().removeAttribute(SESSION_MESSAGE_KEY);
            String message = (String) value;
            message = message.trim();
            if (!message.isEmpty()) {
                return message;
            } else {
                return null;
            }
        }
        return null;
    }

    protected User requireUser(HttpServletRequest request) throws ValidationException {
        User user = getSessionUser(request);
        if (user == null) {
            throw new ValidationException("You must be logged in");
        }
        return user;
    }
}