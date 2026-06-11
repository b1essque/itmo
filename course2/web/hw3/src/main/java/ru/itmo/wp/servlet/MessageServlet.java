package ru.itmo.wp.servlet;

import com.google.gson.Gson;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class MessageServlet extends HttpServlet {
    private static final String USER = "user";
    private static final String TEXT = "text";
    private static final String AUTH = "/auth";
    private static final String FINDALL = "/findAll";
    private static final String ADD = "/add";
    private static final String SUCCESS = "OK";

    private static final List<Message> MESSAGES = new CopyOnWriteArrayList<>();
    private static final Gson GSON = new Gson();

    private static final class Message {
        private final String user;
        private final String text;
        private final long time;

        public Message(String user, String text) {
            this.user = user;
            this.text = text;
            this.time = System.currentTimeMillis();
        }

        public String getUser() { return user; }
        public String getText() { return text; }
        public long getTime() { return time; }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String pathInfo = request.getPathInfo();
        switch (pathInfo != null ? pathInfo : "") {
            case AUTH:
                auth(request, response);
                break;
            case FINDALL:
                getMessages(response);
                break;
            case ADD:
                addMessages(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void auth(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession();
        String user = request.getParameter(USER);
        if (isValid(user)) {
            session.setAttribute(USER, user.trim());
        }
        Object currUser = session.getAttribute(USER);
        if (currUser == null) {
            currUser = "";
        }
        writeJson(response, currUser);

    }

    private void getMessages(HttpServletResponse response) throws IOException {
        List<Message> sorted = new ArrayList<>(MESSAGES);
        sorted.sort(Comparator.comparingLong(Message::getTime));
        writeJson(response, sorted);
    }

    private void addMessages(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String user = (String) session.getAttribute(USER);
        if (user == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String text = request.getParameter(TEXT);
        if (!isValid(text)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        MESSAGES.add(new Message(user, text.trim()));
        writeJson(response, SUCCESS);
    }


    private boolean isValid(String input) {
        return input != null && !input.trim().isEmpty();
    }

    private void writeJson(HttpServletResponse response, Object data) throws IOException {
        try (java.io.PrintWriter writer = response.getWriter()) {
            writer.print(GSON.toJson(data));
        }
    }
}
