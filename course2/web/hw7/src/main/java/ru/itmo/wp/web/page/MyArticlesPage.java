package ru.itmo.wp.web.page;

import ru.itmo.wp.model.domain.Article;
import ru.itmo.wp.model.domain.User;
import ru.itmo.wp.model.exception.ValidationException;
import ru.itmo.wp.web.annotation.Json;
import ru.itmo.wp.web.exception.RedirectException;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/** @noinspection unused*/
public class MyArticlesPage extends Page {
    private void action(HttpServletRequest request, Map<String, Object> view) {
        User user = getSessionUser(request);
        if (user == null) {
            throw new RedirectException("/index");
        }

        List<Article> articles = articleService.findByUserId(user.getId());
        view.put("articles", articles);
    }

    @Json
    private void setHidden(HttpServletRequest request, Map<String, Object> view) throws ValidationException {
        User user = requireUser(request);
        String articleIdStr = request.getParameter("id");
        String hiddenStr = request.getParameter("hidden");

        if (articleIdStr == null || hiddenStr == null) {
            throw new ValidationException("Invalid parameters: id=" + articleIdStr + ", hidden=" + hiddenStr);
        }

        try {
            long articleId = Long.parseLong(articleIdStr);
            boolean hidden = "true".equalsIgnoreCase(hiddenStr);

            articleService.setHidden(articleId, hidden, user);
            view.put("success", true);
        } catch (NumberFormatException e) {
            throw new ValidationException("Invalid article ID: " + articleIdStr);
        }
    }
}