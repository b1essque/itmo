package ru.itmo.wp.model.repository.impl;

import ru.itmo.wp.model.domain.Article;
import ru.itmo.wp.model.repository.ArticleRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ArticleRepositoryImpl extends BaseRepositoryImpl<Article> implements ArticleRepository {
    private static final String ARTICLE_TABLE = "Article";

    @Override
    public Article find(long id) {
        return findById(ARTICLE_TABLE, id);
    }

    @Override
    public List<Article> findAll() {
        return findAll(ARTICLE_TABLE, "creationTime DESC");
    }

    @Override
    public List<Article> findByUserId(long userId) {
        return findByColumn(ARTICLE_TABLE, "userId", userId, "creationTime ASC");
    }

    @Override
    public List<Article> findAllNotHidden() {
        String sql = "SELECT * FROM `" + ARTICLE_TABLE + "` WHERE `hidden`=? ORDER BY creationTime DESC";
        return loadAll(sql, false);
    }

    @Override
    public void save(Article article) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("userId", article.getUserId());
        fields.put("title", article.getTitle());
        fields.put("text", article.getText());
        fields.put("hidden", article.isHidden());
        save(article, fields);
    }

    @Override
    public void updateHidden(long id, boolean hidden) {
        Map<String, Object> fieldsToUpdate = new HashMap<>();
        fieldsToUpdate.put("hidden", hidden);
        updateById(id, fieldsToUpdate);
    }

    @Override
    protected Class<Article> getModelClass() {
        return Article.class;
    }

    @Override
    protected Map<String, ColumnHandler<Article>> getColumnHandlers() {
        Map<String, ColumnHandler<Article>> handlers = new HashMap<>();
        handlers.put("id", (article, rs, i) -> article.setId(rs.getLong(i)));
        handlers.put("userId", (article, rs, i) -> article.setUserId(rs.getLong(i)));
        handlers.put("title", (article, rs, i) -> article.setTitle(rs.getString(i)));
        handlers.put("text", (article, rs, i) -> article.setText(rs.getString(i)));
        handlers.put("creationTime", (article, rs, i) -> article.setCreationTime(rs.getTimestamp(i)));
        handlers.put("hidden", (article, rs, i) -> article.setHidden(rs.getBoolean(i)));
        return handlers;
    }

    @Override
    protected Article createModel() {
        return new Article();
    }
}