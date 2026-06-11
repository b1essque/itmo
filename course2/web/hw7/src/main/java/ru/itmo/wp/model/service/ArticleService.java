package ru.itmo.wp.model.service;

import com.google.common.base.Strings;
import ru.itmo.wp.model.domain.Article;
import ru.itmo.wp.model.domain.User;
import ru.itmo.wp.model.exception.ValidationException;
import ru.itmo.wp.model.repository.ArticleRepository;
import ru.itmo.wp.model.repository.UserRepository;

import java.util.*;
import java.util.stream.Collectors;

public class ArticleService {
    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private static final int MAX_TITLE_LENGTH = 255;
    private static final int MAX_TEXT_LENGTH = 10000;

    public ArticleService(ArticleRepository articleRepository, UserRepository userRepository) {
        this.articleRepository = articleRepository;
        this.userRepository = userRepository;
    }

    public void validateArticle(Article article) throws ValidationException {
        if (Strings.isNullOrEmpty(article.getTitle())) {
            throw new ValidationException("Title is required");
        }
        if (article.getTitle().trim().isEmpty()) {
            throw new ValidationException("Title can't be empty");
        }
        if (article.getTitle().length() > MAX_TITLE_LENGTH) {
            throw new ValidationException("Title can't be longer than " + MAX_TITLE_LENGTH + " characters");
        }

        if (Strings.isNullOrEmpty(article.getText())) {
            throw new ValidationException("Text is required");
        }
        if (article.getText().trim().isEmpty()) {
            throw new ValidationException("Text can't be empty");
        }
        if (article.getText().length() > MAX_TEXT_LENGTH) {
            throw new ValidationException("Text can't be longer than " + MAX_TEXT_LENGTH + " characters");
        }
    }

    public void save(Article article, User user) throws ValidationException {
        validateArticle(article);
        article.setUserId(user.getId());
        article.setHidden(false);
        articleRepository.save(article);
    }

    public List<Article> findAll() {
        return articleRepository.findAll();
    }

    public Article find(long id) {
        return articleRepository.find(id);
    }

    public List<Article> findByUserId(long userId) {
        return articleRepository.findByUserId(userId);
    }

    public List<Map<String, Object>> findAllWithAuthors() {
        List<Article> articles = articleRepository.findAllNotHidden();

        if (articles.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> userIds = articles.stream()
                .map(Article::getUserId)
                .collect(Collectors.toSet());

        Map<Long, User> usersMap = new HashMap<>();
        for (Long userId : userIds) {
            User user = userRepository.find(userId);
            if (user != null) {
                usersMap.put(userId, user);
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Article article : articles) {
            Map<String, Object> articleData = new HashMap<>();
            articleData.put("id", article.getId());
            articleData.put("title", article.getTitle());
            articleData.put("text", article.getText());
            articleData.put("creationTime", article.getCreationTime());

            User author = usersMap.get(article.getUserId());
            if (author != null) {
                Map<String, Object> authorData = new HashMap<>();
                authorData.put("id", author.getId());
                authorData.put("login", author.getLogin());
                articleData.put("author", authorData);
            }

            result.add(articleData);
        }

        return result;
    }

    public void setHidden(long articleId, boolean hidden, User user) throws ValidationException {
        Article article = articleRepository.find(articleId);
        if (article == null) {
            throw new ValidationException("Article not found");
        }
        if (article.getUserId() != user.getId()) {
            throw new ValidationException("You can only change hidden status of your own articles");
        }
        articleRepository.updateHidden(articleId, hidden);
    }
}