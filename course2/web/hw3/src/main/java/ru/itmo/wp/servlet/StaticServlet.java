package ru.itmo.wp.servlet;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;

public class StaticServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String uri = processUri(request.getRequestURI());
        if (uri == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        String[] paths = uri.split("\\+");
        File[] files = new File[paths.length];
        String mimeType = null;

        for (int i = 0; i < paths.length; i++) {
            String path = paths[i];
            if (path.isEmpty()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            File file = findFile(path, response);
            if (file == null) {
                return;
            }

            if (i == 0) {
                mimeType = getServletContext().getMimeType(file.getName());
                if (mimeType == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
            }

            files[i] = file;
        }

        response.setContentType(mimeType);
        try (OutputStream outputStream = response.getOutputStream()) {
            for (File file : files) {
                Files.copy(file.toPath(), outputStream);
            }
            outputStream.flush();
        }
    }

    private String processUri(String uri) {
        if (uri == null) {
            return null;
        }

        uri = uri.trim();
        if (uri.isEmpty() || "/".equals(uri)) {
            return null;
        }

        if (uri.startsWith("/")) {
            uri = uri.substring(1);
        }
        return uri;
    }

    private File findFile(String uri, HttpServletResponse response) throws IOException {
        if (uri.contains("..")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }

        String realPath = getServletContext().getRealPath("/");
        File root = new File(realPath);
        File projectRoot = root.getParentFile();
        if (projectRoot != null) {
            projectRoot = projectRoot.getParentFile();
        }
        File staticDir = new File(projectRoot, "src/main/webapp/static");
        File file = new File(staticDir, uri);

        if (!file.isFile()) {
            file = new File(getServletContext().getRealPath("/static/" + uri));
        }

        if (file.isFile()) {
            return file;
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return null;
        }
    }
}
