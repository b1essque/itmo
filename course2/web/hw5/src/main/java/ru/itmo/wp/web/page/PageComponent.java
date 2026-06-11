package ru.itmo.wp.web.page;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

public interface PageComponent {
    default void defaultAction(HttpServletRequest request, Map<String, Object> view) {
        view.put("message", "Default action from PageComponent");
    }
}