package ru.itmo.wp.web.page;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

public class Page extends AbstractPage {
    public void customAction(HttpServletRequest request, Map<String, Object> view) {
        view.put("message", "Action from Page");
    }
}