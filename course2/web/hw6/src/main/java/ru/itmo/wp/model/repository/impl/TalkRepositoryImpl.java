package ru.itmo.wp.model.repository.impl;

import ru.itmo.wp.model.domain.Talk;
import ru.itmo.wp.model.repository.TalkRepository;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TalkRepositoryImpl extends BaseRepositoryImpl<Talk> implements TalkRepository {
    private static final Map<String, ColumnHandler<Talk>> COLUMN_HANDLERS;
    static {
        Map<String, ColumnHandler<Talk>> m = new HashMap<>();
        m.put("id", (t, rs, i) -> t.setId(rs.getLong(i)));
        m.put("sourceUserId", (t, rs, i) -> t.setSourceUserId(rs.getLong(i)));
        m.put("targetUserId", (t, rs, i) -> t.setTargetUserId(rs.getLong(i)));
        m.put("text", (t, rs, i) -> t.setText(rs.getString(i)));
        m.put("creationTime", (t, rs, i) -> t.setCreationTime(rs.getTimestamp(i)));
        COLUMN_HANDLERS = Collections.unmodifiableMap(m);
    }

    @Override
    public void save(Talk talk) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("sourceUserId", talk.getSourceUserId());
        fields.put("targetUserId", talk.getTargetUserId());
        fields.put("text", talk.getText());
        save(talk, fields);
    }

    @Override
    public List<Talk> findByUserInvolved(long userId) {
        return findList("WHERE sourceUserId=? OR targetUserId=? ORDER BY creationTime DESC", userId, userId);
    }

    @Override
    protected Map<String, ColumnHandler<Talk>> getColumnHandlers() {
        return COLUMN_HANDLERS;
    }

    @Override
    protected Talk createModel() {
        return new Talk();
    }

    @Override
    protected Class<Talk> getModelClass() {
        return Talk.class;
    }
}
