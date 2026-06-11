package ru.itmo.wp.web.page;

import java.util.Map;

public abstract class AbstractPage implements PageComponent {
    public void parentAction(Map<String, Object> view) {
        view.put("message", "Action from AbstractPage");
    }
}