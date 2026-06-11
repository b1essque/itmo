package ru.itmo.wp.web.page;

import ru.itmo.wp.model.domain.User;
import ru.itmo.wp.model.dto.SendTalkDto;
import ru.itmo.wp.model.exception.ValidationException;
import ru.itmo.wp.model.service.EventService;
import ru.itmo.wp.model.service.TalkService;
import ru.itmo.wp.model.service.UserService;
import ru.itmo.wp.web.exception.RedirectException;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@SuppressWarnings({"unused"})
public class TalksPage extends Page {
    public TalksPage(UserService userService, EventService eventService, TalkService talkService) {
        super(userService, eventService, talkService);
    }

    protected void action(HttpServletRequest request, Map<String, Object> view) {
        User user = getUser();
        if (user == null) {
            setMessage("You are not authorized");
            throw new RedirectException("/index");
        }

        List<User> users = userService.findAll();
        view.put("users", users);
        view.put("talks", talkService.findAllByUserId(user.getId()));
    }

    private void send(HttpServletRequest request, Map<String, Object> view) throws ValidationException {
        User user = getUser();
        if (user == null) {
            setMessage("You are not authorized");
            throw new RedirectException("/index");
        }

        SendTalkDto sendTalkDto = new SendTalkDto(
                request.getParameter("targetUserId"),
                request.getParameter("text")
        );

        talkService.sendMessage(user.getId(), sendTalkDto);
        setMessage("Your message was sent!");
        throw new RedirectException("/talks");
    }
}