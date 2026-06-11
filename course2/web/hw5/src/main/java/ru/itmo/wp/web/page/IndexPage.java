package ru.itmo.wp.web.page;

import java.util.Map;

@SuppressWarnings({"unused", "RedundantSuppression"})
public class IndexPage extends Page {
    private void action(Map<String, Object> view) {
        view.put("name", "gera");
    }
}