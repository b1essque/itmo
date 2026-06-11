package ru.itmo.wp.web;

import freemarker.template.*;
import ru.itmo.wp.web.exception.NotFoundException;
import ru.itmo.wp.web.exception.RedirectException;
import ru.itmo.wp.web.page.IndexPage;
import ru.itmo.wp.web.page.NotFoundPage;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

public class FrontServlet extends HttpServlet {
    private static final String BASE_PACKAGE = FrontServlet.class.getPackage().getName() + ".page";
    private static final String DEFAULT_ACTION = "action";
    private static final String LANG_SESSION_ATTR = "lang";

    private Configuration sourceConfiguration;
    private Configuration targetConfiguration;

    private Configuration newFreemarkerConfiguration(String templateDirName, boolean debug)
            throws ServletException {
        File templateDir = new File(templateDirName);
        if (!templateDir.isDirectory()) {
            return null;
        }

        Configuration configuration = new Configuration(Configuration.VERSION_2_3_31);
        try {
            configuration.setDirectoryForTemplateLoading(templateDir);
        } catch (IOException e) {
            throw new ServletException("Can't create freemarker configuration [templateDir="
                    + templateDir + "]");
        }
        configuration.setDefaultEncoding(StandardCharsets.UTF_8.name());
        configuration.setTemplateExceptionHandler(debug ? TemplateExceptionHandler.HTML_DEBUG_HANDLER :
                TemplateExceptionHandler.RETHROW_HANDLER);
        configuration.setLogTemplateExceptions(false);
        configuration.setWrapUncheckedExceptions(true);
        configuration.setLocalizedLookup(false);

        return configuration;
    }

    @Override
    public void init() throws ServletException {
        sourceConfiguration = newFreemarkerConfiguration(
                getServletContext().getRealPath("/") + "../../src/main/webapp/WEB-INF/templates", true);
        targetConfiguration = newFreemarkerConfiguration(
                getServletContext().getRealPath("WEB-INF/templates"), false);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        process(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        process(request, response);
    }

    private void process(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        try {
            Route route = Route.newRoute(request);
            try {
                process(route, request, response);
            } catch (NotFoundException e) {
                try {
                    process(Route.newNotFoundRoute(), request, response);
                } catch (NotFoundException notFoundException) {
                    throw new ServletException(notFoundException);
                }
            }
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid request parameters");
        }
    }

    private void process(Route route, HttpServletRequest request, HttpServletResponse response)
            throws NotFoundException, ServletException, IOException {
        Class<?> pageClass;
        try {
            pageClass = Class.forName(route.getClassName());
        } catch (ClassNotFoundException e) {
            throw new NotFoundException();
        }

        Set<Method> allMethods = new LinkedHashSet<>();
        Collections.addAll(allMethods, pageClass.getMethods());
        for (Class<?> c = pageClass; c != null; c = c.getSuperclass()) {
            Collections.addAll(allMethods, c.getDeclaredMethods());
        }

        List<Method> candidates = allMethods.stream()
                .filter(m -> m.getName().equals(route.getAction()))
                .collect(Collectors.toList());

        if (candidates.isEmpty()) {
            throw new NotFoundException();
        }

        candidates.sort((m1, m2) -> Integer.compare(m2.getParameterCount(), m1.getParameterCount()));
        Method method = candidates.get(0);

        Object page;
        try {
            page = pageClass.getDeclaredConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException
                 | NoSuchMethodException | InvocationTargetException e) {
            throw new ServletException("Can't create page [pageClass="
                    + pageClass + "]");
        }

        Map<String, Object> view = new HashMap<>();
        method.setAccessible(true);

        try {
            List<Object> argsList = new ArrayList<>();
            for (Class<?> paramType : method.getParameterTypes()) {
                argsList.add(
                        HttpServletRequest.class.isAssignableFrom(paramType) ? request :
                                Map.class.isAssignableFrom(paramType) ? view : null
                );
            }
            method.invoke(page, argsList.toArray());
        } catch (IllegalAccessException e) {
            throw new ServletException("Can't invoke action method [pageClass="
                    + pageClass + ", method=" + method + "]");
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RedirectException) {
                RedirectException redirectException = (RedirectException) cause;
                response.sendRedirect(redirectException.getTarget());
                return;
            } else {
                throw new ServletException("Can't invoke action method [pageClass="
                        + pageClass + ", method=" + method + "]", cause);
            }
        }

        String langParam = request.getParameter(LANG_SESSION_ATTR);
        if (langParam != null) {
            langParam = langParam.trim().toLowerCase(Locale.ROOT);

            langParam = langParam.replaceAll("[^a-z]", "");

            if (langParam.matches("^[a-z]{2}$")) {
                request.getSession().setAttribute(LANG_SESSION_ATTR, langParam);
            } else {
                request.getSession().removeAttribute(LANG_SESSION_ATTR);
            }
        }

        Template template = newTemplate(pageClass.getSimpleName() + ".ftlh", request);
        response.setContentType("text/html");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        try {
            template.process(view, response.getWriter());
        } catch (TemplateException e) {
            if (sourceConfiguration == null) {
                throw new ServletException("Can't render template [pageClass="
                        + pageClass + ", action=" + method + "]", e);
            }
        }
    }

    private Template newTemplate(String templateName, HttpServletRequest request) throws ServletException {
        List<String> names = new ArrayList<>();
        String lang = null;
        if (request != null && request.getSession(false) != null) {
            Object langObj = request.getSession().getAttribute(LANG_SESSION_ATTR);
            if (langObj instanceof String) {
                lang = (String) langObj;
            }
        }
        if (lang != null && !lang.equals("en") && lang.matches("^[a-z]{2}$")) {
            int idx = templateName.lastIndexOf(".ftlh");
            String base = (idx >= 0) ? templateName.substring(0, idx) : templateName;
            names.add(base + "_" + lang + ".ftlh");
        }
        names.add(templateName);

        Template template = null;

        for (String name : names) {
            if (sourceConfiguration != null) {
                try {
                    template = sourceConfiguration.getTemplate(name);
                    if (template != null)
                        return template;
                } catch (TemplateNotFoundException ignored) {
                } catch (IOException e) {
                    throw new ServletException("Can't load template [templateName=" + name + "]", e);
                }
            }

            if (targetConfiguration != null) {
                try {
                    template = targetConfiguration.getTemplate(name);
                    if (template != null)
                        return template;
                } catch (TemplateNotFoundException ignored) {
                } catch (IOException e) {
                    throw new ServletException("Can't load template [templateName=" + name + "]", e);
                }
            }
        }

        throw new ServletException("Can't find template [templateName=" + templateName + "]");
    }

    private static class Route {
        private final String className;
        private final String action;

        private Route(String className, String action) {
            this.className = className;
            this.action = action;
        }

        private String getClassName() {
            return className;
        }

        private String getAction() {
            return action;
        }

        private static Route newNotFoundRoute() {
            return new Route(NotFoundPage.class.getName(), DEFAULT_ACTION);
        }

        private static Route newIndexRoute() {
            return new Route(IndexPage.class.getName(), DEFAULT_ACTION);
        }

        private static Route newRoute(HttpServletRequest request) {
            String uri = request.getRequestURI();

            List<String> classNameParts = Arrays.stream(uri.split("/"))
                    .filter(part -> !part.isEmpty())
                    .collect(Collectors.toList());

            if (classNameParts.isEmpty()) {
                return newIndexRoute();
            }

            StringBuilder simpleClassName = new StringBuilder(classNameParts.get(classNameParts.size() - 1));
            int lastDotIndex = simpleClassName.lastIndexOf(".");
            int pos = Math.max(lastDotIndex + 1, 0);
            if (simpleClassName.length() > pos) {
                simpleClassName.setCharAt(pos, Character.toUpperCase(simpleClassName.charAt(pos)));
            }
            classNameParts.set(classNameParts.size() - 1, simpleClassName.toString());

            String className = BASE_PACKAGE + "." + String.join(".", classNameParts) + "Page";

            String action = request.getParameter("action");
            if (action == null || action.isEmpty()) {
                action = DEFAULT_ACTION;
            }

            return new Route(className, action);
        }
    }
}
