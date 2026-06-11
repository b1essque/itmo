package ru.itmo.wp.web.page;

import ru.itmo.wp.model.service.ArticleService;
import ru.itmo.wp.web.FrontServlet;
import ru.itmo.wp.web.annotation.Json;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/** @noinspection unused*/
public class IndexPage extends Page {
    private final ArticleService articleService = FrontServlet.getArticleService();

    private void action(HttpServletRequest request, Map<String, Object> view) {
        String message = takeSessionMessage(request);
        if (message != null) {
            view.put("message", message);
        }
    }

    @Json
    private void findAll(HttpServletRequest request, Map<String, Object> view) {
        view.put("articles", articleService.findAllWithAuthors());
    }
}
