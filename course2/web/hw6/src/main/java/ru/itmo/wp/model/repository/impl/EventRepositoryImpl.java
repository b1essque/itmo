package ru.itmo.wp.model.repository.impl;

import ru.itmo.wp.model.domain.Event;
import ru.itmo.wp.model.repository.EventRepository;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class EventRepositoryImpl extends BaseRepositoryImpl<Event> implements EventRepository {
    private static final Map<String, ColumnHandler<Event>> COLUMN_HANDLERS;
    static {
        Map<String, ColumnHandler<Event>> m = new HashMap<>();
        m.put("id", (e, rs, i) -> e.setId(rs.getLong(i)));
        m.put("userId", (e, rs, i) -> e.setUserId(rs.getLong(i)));
        m.put("type", (e, rs, i) -> e.setType(Event.Type.valueOf(rs.getString(i))));
        m.put("creationTime", (e, rs, i) -> e.setCreationTime(rs.getTimestamp(i)));
        COLUMN_HANDLERS = Collections.unmodifiableMap(m);
    }

    @Override
    public void save(Event event) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("userId", event.getUserId());
        fields.put("type", event.getType().name());
        save(event, fields);
    }

    @Override
    protected Map<String, ColumnHandler<Event>> getColumnHandlers() {
        return COLUMN_HANDLERS;
    }

    @Override
    protected Event createModel() {
        return new Event();
    }

    @Override
    protected Class<Event> getModelClass() {
        return Event.class;
    }
}
