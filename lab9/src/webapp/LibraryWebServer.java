package webapp;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

public class LibraryWebServer {

    private static final String SESSION_COOKIE = "LIB_SESSION";

    private final XmlService bookService;
    private final UserXmlService userService;
    private final int port;
    private final Map<String, String> sessions = new ConcurrentHashMap<>();
    private HttpServer server;

    public LibraryWebServer(XmlService bookService, UserXmlService userService, int port) {
        this.bookService = bookService;
        this.userService = userService;
        this.port = port;
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.setExecutor(Executors.newFixedThreadPool(8));

        server.createContext("/", this::handleRoot);
        server.createContext("/login", this::handleLogin);
        server.createContext("/register", this::handleRegister);
        server.createContext("/logout", this::handleLogout);

        // Маршруты Библиотекаря (3.1.1 – 3.1.5)
        server.createContext("/librarian/books", this::handleLibrarianBooks);
        server.createContext("/librarian/add", this::handleLibrarianAdd);
        server.createContext("/librarian/reprice", this::handleLibrarianReprice);
        server.createContext("/librarian/lend", this::handleLibrarianLend);
        server.createContext("/librarian/readers", this::handleLibrarianReaders);

        // Маршруты Читателя (3.2.1 – 3.2.3)
        server.createContext("/reader/books", this::handleReaderBooks);
        server.createContext("/reader/search", this::handleReaderSearch);
        server.createContext("/reader/account", this::handleReaderAccount);

        server.start();
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private void handleRoot(HttpExchange ex) throws IOException {
        if (!"/".equals(ex.getRequestURI().getPath())) {
            redirect(ex, "/");
            return;
        }
        UserAccount user = currentUser(ex);
        if (user == null) {
            redirect(ex, "/login");
        } else if (user.isLibrarian()) {
            redirect(ex, "/librarian/books");
        } else {
            redirect(ex, "/reader/books");
        }
    }

    private void handleLogin(HttpExchange ex) throws IOException {
        UserAccount existing = currentUser(ex);
        if (existing != null) {
            redirect(ex, existing.isLibrarian() ? "/librarian/books" : "/reader/books");
            return;
        }

        if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> q = queryParams(ex);
            sendHtml(ex, 200, HtmlPages.loginPage(q.get("msg"), q.get("err")));
            return;
        }

        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> form = formParams(ex);
            String username = trim(form.get("username"));
            String password = form.getOrDefault("password", "");
            try {
                UserAccount user = userService.authenticate(username, password);
                if (user == null) {
                    sendHtml(ex, 401, HtmlPages.loginPage(null, "Неверный логин или пароль"));
                    return;
                }
                String token = UUID.randomUUID().toString();
                sessions.put(token, user.username);
                ex.getResponseHeaders().add("Set-Cookie",
                        SESSION_COOKIE + "=" + token + "; Path=/; HttpOnly; SameSite=Lax");
                redirect(ex, user.isLibrarian() ? "/librarian/books" : "/reader/books");
            } catch (Exception e) {
                sendHtml(ex, 500, HtmlPages.loginPage(null, "Ошибка входа: " + e.getMessage()));
            }
            return;
        }
        redirect(ex, "/login");
    }

    private void handleRegister(HttpExchange ex) throws IOException {
        UserAccount existing = currentUser(ex);
        if (existing != null) {
            redirect(ex, existing.isLibrarian() ? "/librarian/books" : "/reader/books");
            return;
        }

        if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
            sendHtml(ex, 200, HtmlPages.registerPage(null, null));
            return;
        }

        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> form = formParams(ex);
            String fullName = trim(form.get("fullName"));
            String username = trim(form.get("username"));
            String password = form.getOrDefault("password", "");
            String role = trim(form.get("role"));
            try {
                userService.registerUser(username, password, fullName, role);
                redirect(ex, "/login?msg=" + urlEnc("Аккаунт '" + username + "' создан. Войдите в систему."));
            } catch (Exception e) {
                sendHtml(ex, 400, HtmlPages.registerPage(null, e.getMessage()));
            }
            return;
        }
        redirect(ex, "/register");
    }

    private void handleLogout(HttpExchange ex) throws IOException {
        String token = getSessionToken(ex);
        if (token != null) {
            sessions.remove(token);
        }
        ex.getResponseHeaders().add("Set-Cookie",
                SESSION_COOKIE + "=; Path=/; Max-Age=0; HttpOnly");
        redirect(ex, "/login?msg=" + urlEnc("Вы вышли из системы"));
    }

    // 3.1.1 Вывод всех сведений о книгах (Библиотекарь)
    private void handleLibrarianBooks(HttpExchange ex) throws IOException {
        UserAccount user = requireRole(ex, "LIBRARIAN");
        if (user == null) return;

        Map<String, String> q = queryParams(ex);
        int page = parseIntOrDefault(q.get("page"), 1);
        boolean showAll = "1".equals(q.get("all"));
        sendHtml(ex, 200, HtmlPages.allBooksPage(
                user, bookService.getAllBooks(), page, showAll, q.get("msg"), q.get("err")));
    }

    // 3.1.2 Добавление новой книги
    private void handleLibrarianAdd(HttpExchange ex) throws IOException {
        UserAccount user = requireRole(ex, "LIBRARIAN");
        if (user == null) return;

        if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> q = queryParams(ex);
            sendHtml(ex, 200, HtmlPages.librarianAddBookPage(
                    user, suggestNextBookId(), q.get("msg"), q.get("err")));
            return;
        }

        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> form = formParams(ex);
            try {
                Book b = new Book(
                        trim(form.get("id")),
                        trim(form.get("title")),
                        trim(form.get("author")),
                        Integer.parseInt(trim(form.get("year"))),
                        trim(form.get("category")),
                        Double.parseDouble(trim(form.get("price")).replace(',', '.')),
                        Integer.parseInt(trim(form.get("copies"))),
                        Integer.parseInt(trim(form.get("available")))
                );
                bookService.addBook(b);
                redirect(ex, "/librarian/books?msg=" + urlEnc("Книга '" + b.title + "' добавлена в каталог"));
            } catch (Exception e) {
                sendHtml(ex, 400, HtmlPages.librarianAddBookPage(
                        user, trim(form.get("id")), null, "Ошибка добавления: " + e.getMessage()));
            }
            return;
        }
        redirect(ex, "/librarian/add");
    }

    // 3.1.3 Переоценка отдельных книг
    private void handleLibrarianReprice(HttpExchange ex) throws IOException {
        UserAccount user = requireRole(ex, "LIBRARIAN");
        if (user == null) return;

        if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> q = queryParams(ex);
            sendHtml(ex, 200, HtmlPages.librarianRepricePage(
                    user, bookService.getAllBooks(), q.get("msg"), q.get("err")));
            return;
        }

        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> form = formParams(ex);
            String bookId = trim(form.get("bookId"));
            try {
                double newPrice = Double.parseDouble(trim(form.get("newPrice")).replace(',', '.'));
                boolean ok = bookService.changePrice(bookId, newPrice);
                if (!ok) {
                    sendHtml(ex, 404, HtmlPages.librarianRepricePage(
                            user, bookService.getAllBooks(), null, "Книга с ID '" + bookId + "' не найдена"));
                    return;
                }
                redirect(ex, "/librarian/reprice?msg="
                        + urlEnc(String.format(Locale.US, "Цена книги [%s] изменена на %.2f", bookId, newPrice)));
            } catch (Exception e) {
                sendHtml(ex, 400, HtmlPages.librarianRepricePage(
                        user, bookService.getAllBooks(), null, "Ошибка переоценки: " + e.getMessage()));
            }
            return;
        }
        redirect(ex, "/librarian/reprice");
    }

    // 3.1.4 Эмулирование выдачи книги читателю
    private void handleLibrarianLend(HttpExchange ex) throws IOException {
        UserAccount user = requireRole(ex, "LIBRARIAN");
        if (user == null) return;

        try {
            if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
                Map<String, String> q = queryParams(ex);
                sendHtml(ex, 200, HtmlPages.librarianLendPage(
                        user, bookService.getAllBooks(), userService.getAllReaders(), q.get("msg"), q.get("err")));
                return;
            }

            if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
                Map<String, String> form = formParams(ex);
                String bookId = trim(form.get("bookId"));
                String readerUsername = trim(form.get("readerUsername"));

                UserAccount reader = userService.findByUsername(readerUsername);
                if (reader == null || !reader.isReader()) {
                    sendHtml(ex, 400, HtmlPages.librarianLendPage(
                            user, bookService.getAllBooks(), userService.getAllReaders(),
                            null, "Выбранный читатель не найден"));
                    return;
                }

                Book lentBook = bookService.lendBook(bookId);
                if (lentBook == null) {
                    sendHtml(ex, 400, HtmlPages.librarianLendPage(
                            user, bookService.getAllBooks(), userService.getAllReaders(),
                            null, "Книги [" + bookId + "] нет в наличии (0 экз.)"));
                    return;
                }

                userService.recordLoan(readerUsername, lentBook);
                redirect(ex, "/librarian/lend?msg="
                        + urlEnc("Книга '" + lentBook.title + "' выдана читателю " + reader.fullName));
                return;
            }
        } catch (Exception e) {
            try {
                sendHtml(ex, 400, HtmlPages.librarianLendPage(
                        user, bookService.getAllBooks(), userService.getAllReaders(),
                        null, "Ошибка выдачи: " + e.getMessage()));
            } catch (Exception inner) {
                sendHtml(ex, 500, "Ошибка сервера: " + inner.getMessage());
            }
            return;
        }
        redirect(ex, "/librarian/lend");
    }

    // 3.1.5 Просмотр списка читателей и аккаунтов каждого из них
    private void handleLibrarianReaders(HttpExchange ex) throws IOException {
        UserAccount user = requireRole(ex, "LIBRARIAN");
        if (user == null) return;

        try {
            Map<String, String> q = queryParams(ex);
            String target = trim(q.get("user"));
            UserAccount selected = null;
            if (!target.isEmpty()) {
                UserAccount candidate = userService.findByUsername(target);
                if (candidate != null && candidate.isReader()) {
                    selected = candidate;
                }
            }
            sendHtml(ex, 200, HtmlPages.librarianReadersPage(user, userService.getAllReaders(), selected));
        } catch (Exception e) {
            sendHtml(ex, 500, "Ошибка чтения списка читателей: " + e.getMessage());
        }
    }

    // 3.2.1 Вывод всех сведений о книгах (Читатель)
    private void handleReaderBooks(HttpExchange ex) throws IOException {
        UserAccount user = requireRole(ex, "READER");
        if (user == null) return;

        Map<String, String> q = queryParams(ex);
        int page = parseIntOrDefault(q.get("page"), 1);
        boolean showAll = "1".equals(q.get("all"));
        sendHtml(ex, 200, HtmlPages.allBooksPage(
                user, bookService.getAllBooks(), page, showAll, q.get("msg"), q.get("err")));
    }

    // 3.2.2 Поиск книги по автору / году издания / категории
    private void handleReaderSearch(HttpExchange ex) throws IOException {
        UserAccount user = requireRole(ex, "READER");
        if (user == null) return;

        Map<String, String> q = queryParams(ex);
        String by = trim(q.get("by"));
        String query = trim(q.get("q"));
        if (query.isEmpty()) {
            sendHtml(ex, 200, HtmlPages.readerSearchPage(user, by.isEmpty() ? "author" : by, "", null, null));
            return;
        }

        try {
            List<Book> results;
            switch (by) {
                case "year" -> results = bookService.findByYear(Integer.parseInt(query));
                case "category" -> results = bookService.findByCategory(query);
                default -> {
                    by = "author";
                    results = bookService.findByAuthor(query);
                }
            }
            sendHtml(ex, 200, HtmlPages.readerSearchPage(user, by, query, results, null));
        } catch (NumberFormatException nfe) {
            sendHtml(ex, 400, HtmlPages.readerSearchPage(
                    user, by, query, null, "Год издания должен быть целым числом"));
        } catch (Exception e) {
            sendHtml(ex, 400, HtmlPages.readerSearchPage(
                    user, by, query, null, "Ошибка поиска: " + e.getMessage()));
        }
    }

    // 3.2.3 Просмотр своего аккаунта
    private void handleReaderAccount(HttpExchange ex) throws IOException {
        UserAccount user = requireRole(ex, "READER");
        if (user == null) return;
        sendHtml(ex, 200, HtmlPages.readerAccountPage(user));
    }

    private UserAccount requireRole(HttpExchange ex, String expectedRole) throws IOException {
        UserAccount user = currentUser(ex);
        if (user == null) {
            redirect(ex, "/login?err=" + urlEnc("Для доступа к приложению необходимо войти в аккаунт"));
            return null;
        }
        if (!expectedRole.equalsIgnoreCase(user.role)) {
            redirect(ex, user.isLibrarian() ? "/librarian/books" : "/reader/books");
            return null;
        }
        return user;
    }

    private UserAccount currentUser(HttpExchange ex) {
        String token = getSessionToken(ex);
        if (token == null) return null;
        String username = sessions.get(token);
        if (username == null) return null;
        try {
            return userService.findByUsername(username);
        } catch (Exception e) {
            return null;
        }
    }

    private String getSessionToken(HttpExchange ex) {
        List<String> cookies = ex.getRequestHeaders().get("Cookie");
        if (cookies == null) return null;
        for (String header : cookies) {
            for (String part : header.split(";")) {
                String trimmed = part.trim();
                int eq = trimmed.indexOf('=');
                if (eq > 0) {
                    String name = trimmed.substring(0, eq).trim();
                    String val = trimmed.substring(eq + 1).trim();
                    if (SESSION_COOKIE.equals(name) && !val.isEmpty()) {
                        return val;
                    }
                }
            }
        }
        return null;
    }

    private String suggestNextBookId() {
        List<Book> all = bookService.getAllBooks();
        int max = all.size();
        for (Book b : all) {
            if (b.id != null && b.id.startsWith("b")) {
                try {
                    int n = Integer.parseInt(b.id.substring(1));
                    if (n > max) max = n;
                } catch (NumberFormatException ignored) {}
            }
        }
        return "b" + (max + 1);
    }

    private static Map<String, String> queryParams(HttpExchange ex) {
        return parseUrlEncoded(ex.getRequestURI().getRawQuery());
    }

    private static Map<String, String> formParams(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        return parseUrlEncoded(body);
    }

    private static Map<String, String> parseUrlEncoded(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null || raw.isEmpty()) return map;
        for (String pair : raw.split("&")) {
            if (pair.isEmpty()) continue;
            int idx = pair.indexOf('=');
            if (idx >= 0) {
                String k = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                String v = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                map.put(k, v);
            } else {
                map.put(URLDecoder.decode(pair, StandardCharsets.UTF_8), "");
            }
        }
        return map;
    }

    private static void sendHtml(HttpExchange ex, int status, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void redirect(HttpExchange ex, String location) throws IOException {
        ex.getResponseHeaders().set("Location", location);
        ex.sendResponseHeaders(302, -1);
        ex.close();
    }

    private static String urlEnc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private static int parseIntOrDefault(String s, int def) {
        if (s == null) return def;
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
