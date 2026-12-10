package webapp;

import java.util.List;
import java.util.Locale;

public class HtmlPages {

    private static final int PAGE_SIZE = 7;

    private static final String CSS = """
            * { box-sizing: border-box; }
            body {
                margin: 0;
                font-family: 'Segoe UI', Tahoma, Arial, sans-serif;
                background: #f4f6f9;
                color: #1f2937;
            }
            header {
                background: #1e3a8a;
                color: #fff;
                padding: 14px 28px;
                display: flex;
                align-items: center;
                justify-content: space-between;
            }
            header .brand { font-size: 20px; font-weight: 700; }
            header .user-bar { display: flex; align-items: center; gap: 14px; font-size: 14px; }
            header .badge {
                background: #3b82f6;
                padding: 3px 10px;
                border-radius: 12px;
                font-size: 12px;
                font-weight: 600;
            }
            nav.menu {
                background: #ffffff;
                border-bottom: 1px solid #e5e7eb;
                padding: 0 28px;
                display: flex;
                gap: 6px;
                flex-wrap: wrap;
            }
            nav.menu a {
                display: inline-block;
                padding: 12px 16px;
                text-decoration: none;
                color: #374151;
                font-weight: 500;
                border-bottom: 3px solid transparent;
            }
            nav.menu a:hover { color: #1e3a8a; background: #f8fafc; }
            nav.menu a.active {
                color: #1e3a8a;
                border-bottom-color: #1e3a8a;
                font-weight: 600;
            }
            .container { max-width: 1120px; margin: 24px auto; padding: 0 20px; }
            .card {
                background: #ffffff;
                border: 1px solid #e5e7eb;
                border-radius: 8px;
                padding: 22px;
                box-shadow: 0 1px 3px rgba(0,0,0,0.05);
                margin-bottom: 20px;
            }
            .auth-wrap { max-width: 440px; margin: 56px auto; padding: 0 16px; }
            h1, h2, h3 { margin-top: 0; color: #111827; }
            .alert {
                padding: 12px 16px;
                border-radius: 6px;
                margin-bottom: 16px;
                font-size: 14px;
            }
            .alert-error { background: #fef2f2; color: #991b1b; border: 1px solid #fecaca; }
            .alert-ok { background: #ecfdf5; color: #065f46; border: 1px solid #a7f3d0; }
            .form-group { margin-bottom: 14px; }
            label { display: block; font-size: 13px; font-weight: 600; margin-bottom: 5px; color: #374151; }
            input[type=text], input[type=password], input[type=number], select {
                width: 100%;
                padding: 9px 11px;
                border: 1px solid #d1d5db;
                border-radius: 6px;
                font-size: 14px;
            }
            .form-grid {
                display: grid;
                grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
                gap: 14px;
            }
            button, .btn {
                display: inline-block;
                background: #1e3a8a;
                color: #fff;
                border: none;
                padding: 9px 16px;
                border-radius: 6px;
                font-size: 14px;
                font-weight: 600;
                cursor: pointer;
                text-decoration: none;
            }
            button:hover, .btn:hover { background: #1d4ed8; }
            .btn-secondary { background: #6b7280; }
            .btn-secondary:hover { background: #4b5563; }
            .btn-logout {
                background: rgba(255,255,255,0.18);
                padding: 6px 12px;
                font-size: 13px;
            }
            .btn-logout:hover { background: rgba(255,255,255,0.3); }
            .table-scroll {
                max-height: 440px;
                overflow-y: auto;
                border: 1px solid #e5e7eb;
                border-radius: 6px;
            }
            table { width: 100%; border-collapse: collapse; font-size: 14px; }
            th, td {
                padding: 10px 12px;
                border-bottom: 1px solid #e5e7eb;
                text-align: left;
            }
            th {
                background: #f8fafc;
                position: sticky;
                top: 0;
                font-weight: 600;
                color: #374151;
            }
            tr:hover td { background: #f9fafb; }
            .status-ok { color: #065f46; font-weight: 600; }
            .status-none { color: #991b1b; font-weight: 600; }
            .pagination {
                margin-top: 14px;
                display: flex;
                gap: 6px;
                align-items: center;
                flex-wrap: wrap;
            }
            .pagination a, .pagination span {
                padding: 6px 11px;
                border: 1px solid #d1d5db;
                border-radius: 5px;
                text-decoration: none;
                color: #1f2937;
                font-size: 13px;
                background: #fff;
            }
            .pagination span.current {
                background: #1e3a8a;
                color: #fff;
                border-color: #1e3a8a;
                font-weight: 600;
            }
            .hint { font-size: 13px; color: #6b7280; margin-top: 10px; }
            """;

    public static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static String alerts(String message, String error) {
        StringBuilder sb = new StringBuilder();
        if (error != null && !error.isBlank()) {
            sb.append("<div class=\"alert alert-error\">").append(esc(error)).append("</div>");
        }
        if (message != null && !message.isBlank()) {
            sb.append("<div class=\"alert alert-ok\">").append(esc(message)).append("</div>");
        }
        return sb.toString();
    }

    public static String loginPage(String message, String error) {
        return "<!DOCTYPE html><html lang=\"ru\"><head><meta charset=\"UTF-8\">"
                + "<title>Вход — Библиотека</title><style>" + CSS + "</style></head><body>"
                + "<header><div class=\"brand\">ИС «Библиотека» (XML)</div></header>"
                + "<div class=\"auth-wrap\"><div class=\"card\">"
                + "<h2>Вход в систему</h2>"
                + alerts(message, error)
                + "<form method=\"post\" action=\"/login\">"
                + "<div class=\"form-group\"><label>Логин</label>"
                + "<input type=\"text\" name=\"username\" required autofocus></div>"
                + "<div class=\"form-group\"><label>Пароль</label>"
                + "<input type=\"password\" name=\"password\" required></div>"
                + "<button type=\"submit\" style=\"width:100%\">Войти</button>"
                + "</form>"
                + "<p class=\"hint\">Нет аккаунта? <a href=\"/register\">Зарегистрироваться</a></p>"
                + "<hr style=\"border:none;border-top:1px solid #e5e7eb;margin:14px 0\">"
                + "<div class=\"hint\">Тестовые аккаунты из <code>users.xml</code>:<br>"
                + "Библиотекарь: <b>admin</b> / <b>admin</b><br>"
                + "Читатель: <b>ivanov</b> / <b>1234</b> или <b>petrova</b> / <b>1234</b></div>"
                + "</div></div></body></html>";
    }

    public static String registerPage(String message, String error) {
        return "<!DOCTYPE html><html lang=\"ru\"><head><meta charset=\"UTF-8\">"
                + "<title>Регистрация — Библиотека</title><style>" + CSS + "</style></head><body>"
                + "<header><div class=\"brand\">ИС «Библиотека» (XML)</div></header>"
                + "<div class=\"auth-wrap\"><div class=\"card\">"
                + "<h2>Регистрация пользователя</h2>"
                + alerts(message, error)
                + "<form method=\"post\" action=\"/register\">"
                + "<div class=\"form-group\"><label>ФИО</label>"
                + "<input type=\"text\" name=\"fullName\" required placeholder=\"Сидоров Пётр Алексеевич\"></div>"
                + "<div class=\"form-group\"><label>Логин</label>"
                + "<input type=\"text\" name=\"username\" required></div>"
                + "<div class=\"form-group\"><label>Пароль</label>"
                + "<input type=\"password\" name=\"password\" required></div>"
                + "<div class=\"form-group\"><label>Категория (роль)</label>"
                + "<select name=\"role\">"
                + "<option value=\"READER\">Читатель</option>"
                + "<option value=\"LIBRARIAN\">Библиотекарь</option>"
                + "</select></div>"
                + "<button type=\"submit\" style=\"width:100%\">Создать аккаунт</button>"
                + "</form>"
                + "<p class=\"hint\">Уже зарегистрированы? <a href=\"/login\">Войти</a></p>"
                + "</div></div></body></html>";
    }

    private static String layoutStart(String title, UserAccount user, String activeKey) {
        String roleLabel = user.isLibrarian() ? "Библиотекарь" : "Читатель";
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html lang=\"ru\"><head><meta charset=\"UTF-8\">")
                .append("<title>").append(esc(title)).append(" — Библиотека</title>")
                .append("<style>").append(CSS).append("</style></head><body>")
                .append("<header>")
                .append("<div class=\"brand\">ИС «Библиотека»</div>")
                .append("<div class=\"user-bar\">")
                .append("<span>").append(esc(user.fullName)).append(" (<b>").append(esc(user.username)).append("</b>)</span>")
                .append("<span class=\"badge\">").append(roleLabel).append("</span>")
                .append("<form method=\"post\" action=\"/logout\" style=\"margin:0\">")
                .append("<button type=\"submit\" class=\"btn-logout\">Выйти</button></form>")
                .append("</div></header>");

        sb.append("<nav class=\"menu\">");
        if (user.isLibrarian()) {
            sb.append(menuLink("/librarian/books", "3.1.1 Все книги", "books".equals(activeKey)));
            sb.append(menuLink("/librarian/add", "3.1.2 Добавить книгу", "add".equals(activeKey)));
            sb.append(menuLink("/librarian/reprice", "3.1.3 Переоценка книг", "reprice".equals(activeKey)));
            sb.append(menuLink("/librarian/lend", "3.1.4 Выдача книги читателю", "lend".equals(activeKey)));
            sb.append(menuLink("/librarian/readers", "3.1.5 Читатели и аккаунты", "readers".equals(activeKey)));
        } else {
            sb.append(menuLink("/reader/books", "3.2.1 Все книги", "books".equals(activeKey)));
            sb.append(menuLink("/reader/search", "3.2.2 Поиск книг", "search".equals(activeKey)));
            sb.append(menuLink("/reader/account", "3.2.3 Мой аккаунт", "account".equals(activeKey)));
        }
        sb.append("</nav><div class=\"container\">");
        return sb.toString();
    }

    private static String menuLink(String href, String label, boolean active) {
        return "<a href=\"" + href + "\"" + (active ? " class=\"active\"" : "") + ">" + esc(label) + "</a>";
    }

    private static String layoutEnd() {
        return "</div></body></html>";
    }

    private static String booksTable(List<Book> books, int page, String baseUrl, boolean showAll) {
        if (books.isEmpty()) {
            return "<p>Книги не найдены.</p>";
        }
        int total = books.size();
        int totalPages = showAll ? 1 : Math.max(1, (int) Math.ceil((double) total / PAGE_SIZE));
        int currentPage = Math.max(1, Math.min(page, totalPages));
        int from = showAll ? 0 : (currentPage - 1) * PAGE_SIZE;
        int to = showAll ? total : Math.min(from + PAGE_SIZE, total);
        List<Book> slice = books.subList(from, to);

        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"table-scroll\"><table><thead><tr>")
                .append("<th>ID</th><th>Название</th><th>Автор</th><th>Год</th>")
                .append("<th>Категория</th><th>Цена</th><th>Всего экз.</th><th>В наличии</th>")
                .append("</tr></thead><tbody>");
        for (Book b : slice) {
            String availClass = b.available > 0 ? "status-ok" : "status-none";
            sb.append("<tr>")
                    .append("<td>").append(esc(b.id)).append("</td>")
                    .append("<td><b>").append(esc(b.title)).append("</b></td>")
                    .append("<td>").append(esc(b.author)).append("</td>")
                    .append("<td>").append(b.year).append("</td>")
                    .append("<td>").append(esc(b.category)).append("</td>")
                    .append("<td>").append(String.format(Locale.US, "%.2f", b.price)).append("</td>")
                    .append("<td>").append(b.copies).append("</td>")
                    .append("<td class=\"").append(availClass).append("\">").append(b.available).append("</td>")
                    .append("</tr>");
        }
        sb.append("</tbody></table></div>");

        if (baseUrl != null) {
            String sep = baseUrl.contains("?") ? "&" : "?";
            sb.append("<div class=\"pagination\">");
            if (!showAll) {
                for (int p = 1; p <= totalPages; p++) {
                    if (p == currentPage) {
                        sb.append("<span class=\"current\">").append(p).append("</span>");
                    } else {
                        sb.append("<a href=\"").append(baseUrl).append(sep).append("page=").append(p).append("\">")
                                .append(p).append("</a>");
                    }
                }
                sb.append("<a href=\"").append(baseUrl).append(sep).append("all=1\">Показать все с прокруткой (")
                        .append(total).append(")</a>");
            } else {
                sb.append("<a href=\"").append(baseUrl).append("\">Постраничный режим</a>");
                sb.append("<span>Всего записей: ").append(total).append("</span>");
            }
            sb.append("</div>");
        }
        return sb.toString();
    }

    // 3.1.1 (Библиотекарь) и 3.2.1 (Читатель) — вывод всех книг
    public static String allBooksPage(UserAccount user, List<Book> books, int page, boolean showAll,
                                      String message, String error) {
        String baseUrl = user.isLibrarian() ? "/librarian/books" : "/reader/books";
        String roleTitle = user.isLibrarian() ? "Каталог библиотеки (панель библиотекаря)" : "Каталог книг библиотеки";
        return layoutStart("Все книги", user, "books")
                + "<div class=\"card\"><h2>" + roleTitle + "</h2>"
                + alerts(message, error)
                + booksTable(books, page, baseUrl, showAll)
                + "</div>"
                + layoutEnd();
    }

    // 3.1.2 Добавление новой книги
    public static String librarianAddBookPage(UserAccount user, String nextSuggestedId, String message, String error) {
        return layoutStart("Добавление книги", user, "add")
                + "<div class=\"card\"><h2>Добавление новой книги в library.xml</h2>"
                + alerts(message, error)
                + "<form method=\"post\" action=\"/librarian/add\">"
                + "<div class=\"form-grid\">"
                + "<div class=\"form-group\"><label>ID книги</label>"
                + "<input type=\"text\" name=\"id\" value=\"" + esc(nextSuggestedId) + "\" required></div>"
                + "<div class=\"form-group\"><label>Название</label>"
                + "<input type=\"text\" name=\"title\" required></div>"
                + "<div class=\"form-group\"><label>Автор</label>"
                + "<input type=\"text\" name=\"author\" required></div>"
                + "<div class=\"form-group\"><label>Год издания</label>"
                + "<input type=\"number\" name=\"year\" min=\"1\" max=\"2100\" value=\"2024\" required></div>"
                + "<div class=\"form-group\"><label>Категория</label>"
                + "<input type=\"text\" name=\"category\" required placeholder=\"Роман, Повесть, Фантастика...\"></div>"
                + "<div class=\"form-group\"><label>Цена</label>"
                + "<input type=\"number\" name=\"price\" step=\"0.01\" min=\"0\" value=\"35.00\" required></div>"
                + "<div class=\"form-group\"><label>Всего экземпляров</label>"
                + "<input type=\"number\" name=\"copies\" min=\"1\" value=\"3\" required></div>"
                + "<div class=\"form-group\"><label>В наличии</label>"
                + "<input type=\"number\" name=\"available\" min=\"0\" value=\"3\" required></div>"
                + "</div>"
                + "<div style=\"margin-top:12px\"><button type=\"submit\">Сохранить книгу</button></div>"
                + "</form></div>"
                + layoutEnd();
    }

    // 3.1.3 Переоценка отдельных книг
    public static String librarianRepricePage(UserAccount user, List<Book> books, String message, String error) {
        StringBuilder options = new StringBuilder();
        for (Book b : books) {
            options.append("<option value=\"").append(esc(b.id)).append("\">[")
                    .append(esc(b.id)).append("] ").append(esc(b.title))
                    .append(" — текущая цена: ").append(String.format(Locale.US, "%.2f", b.price))
                    .append("</option>");
        }
        return layoutStart("Переоценка книг", user, "reprice")
                + "<div class=\"card\"><h2>Переоценка книги (изменение цены)</h2>"
                + alerts(message, error)
                + "<form method=\"post\" action=\"/librarian/reprice\">"
                + "<div class=\"form-grid\">"
                + "<div class=\"form-group\"><label>Выберите книгу</label>"
                + "<select name=\"bookId\" required>" + options + "</select></div>"
                + "<div class=\"form-group\"><label>Новая цена</label>"
                + "<input type=\"number\" name=\"newPrice\" step=\"0.01\" min=\"0\" required placeholder=\"49.90\"></div>"
                + "</div>"
                + "<div style=\"margin-top:12px\"><button type=\"submit\">Обновить цену</button></div>"
                + "</form></div>"
                + "<div class=\"card\"><h3>Текущие цены в каталоге</h3>"
                + booksTable(books, 1, null, true)
                + "</div>"
                + layoutEnd();
    }

    // 3.1.4 Эмулирование выдачи книги читателю
    public static String librarianLendPage(UserAccount user, List<Book> books, List<UserAccount> readers,
                                           String message, String error) {
        StringBuilder bookOpts = new StringBuilder();
        for (Book b : books) {
            String disabled = b.available <= 0 ? " disabled" : "";
            bookOpts.append("<option value=\"").append(esc(b.id)).append("\"").append(disabled).append(">[")
                    .append(esc(b.id)).append("] ").append(esc(b.title)).append(" — ").append(esc(b.author))
                    .append(" (в наличии: ").append(b.available).append(" из ").append(b.copies).append(")")
                    .append("</option>");
        }
        StringBuilder readerOpts = new StringBuilder();
        for (UserAccount r : readers) {
            readerOpts.append("<option value=\"").append(esc(r.username)).append("\">")
                    .append(esc(r.fullName)).append(" (логин: ").append(esc(r.username))
                    .append(", выдано книг: ").append(r.loans.size()).append(")</option>");
        }

        String formHtml;
        if (readers.isEmpty()) {
            formHtml = "<p>В системе пока нет зарегистрированных читателей.</p>";
        } else {
            formHtml = "<form method=\"post\" action=\"/librarian/lend\">"
                    + "<div class=\"form-grid\">"
                    + "<div class=\"form-group\"><label>Книга для выдачи</label>"
                    + "<select name=\"bookId\" required>" + bookOpts + "</select></div>"
                    + "<div class=\"form-group\"><label>Читатель</label>"
                    + "<select name=\"readerUsername\" required>" + readerOpts + "</select></div>"
                    + "</div>"
                    + "<div style=\"margin-top:12px\"><button type=\"submit\">Выдать книгу</button></div>"
                    + "</form>";
        }

        return layoutStart("Выдача книги", user, "lend")
                + "<div class=\"card\"><h2>Выдача книги читателю</h2>"
                + "<p class=\"hint\">Количество доступных экземпляров в <code>library.xml</code> уменьшается на 1, "
                + "а запись о выданной книге сохраняется в аккаунт читателя в <code>users.xml</code>.</p>"
                + alerts(message, error)
                + formHtml
                + "</div>"
                + "<div class=\"card\"><h3>Остатки книг</h3>"
                + booksTable(books, 1, null, true)
                + "</div>"
                + layoutEnd();
    }

    // 3.1.5 Просмотр списка читателей и аккаунтов каждого из них
    public static String librarianReadersPage(UserAccount user, List<UserAccount> readers, UserAccount selectedReader) {
        StringBuilder sb = new StringBuilder();
        sb.append(layoutStart("Список читателей", user, "readers"));
        sb.append("<div class=\"card\"><h2>Список зарегистрированных читателей</h2>");
        if (readers.isEmpty()) {
            sb.append("<p>Читатели отсутствуют.</p>");
        } else {
            sb.append("<div class=\"table-scroll\"><table><thead><tr>")
                    .append("<th>Логин</th><th>ФИО</th><th>Роль</th><th>Выдано книг</th><th>Действие</th>")
                    .append("</tr></thead><tbody>");
            for (UserAccount r : readers) {
                sb.append("<tr>")
                        .append("<td><b>").append(esc(r.username)).append("</b></td>")
                        .append("<td>").append(esc(r.fullName)).append("</td>")
                        .append("<td>Читатель</td>")
                        .append("<td>").append(r.loans.size()).append("</td>")
                        .append("<td><a class=\"btn\" style=\"padding:5px 11px;font-size:12px\" href=\"/librarian/readers?user=")
                        .append(esc(r.username)).append("\">Открыть аккаунт</a></td>")
                        .append("</tr>");
            }
            sb.append("</tbody></table></div>");
        }
        sb.append("</div>");

        if (selectedReader != null) {
            sb.append(renderAccountCard(selectedReader, "Аккаунт читателя: " + selectedReader.fullName));
        } else {
            for (UserAccount r : readers) {
                sb.append(renderAccountCard(r, "Аккаунт читателя: " + r.fullName));
            }
        }
        sb.append(layoutEnd());
        return sb.toString();
    }

    // 3.2.2 Поиск книги по автору / году издания / категории
    public static String readerSearchPage(UserAccount user, String searchBy, String query,
                                          List<Book> results, String error) {
        String by = searchBy == null ? "author" : searchBy;
        String q = query == null ? "" : query;

        StringBuilder sb = new StringBuilder();
        sb.append(layoutStart("Поиск книг", user, "search"));
        sb.append("<div class=\"card\"><h2>Поиск книг в каталоге (XPath)</h2>");
        sb.append(alerts(null, error));
        sb.append("<form method=\"get\" action=\"/reader/search\">")
                .append("<div class=\"form-grid\">")
                .append("<div class=\"form-group\"><label>Критерий поиска</label>")
                .append("<select name=\"by\">")
                .append("<option value=\"author\"").append("author".equals(by) ? " selected" : "").append(">По автору</option>")
                .append("<option value=\"year\"").append("year".equals(by) ? " selected" : "").append(">По году издания</option>")
                .append("<option value=\"category\"").append("category".equals(by) ? " selected" : "").append(">По категории</option>")
                .append("</select></div>")
                .append("<div class=\"form-group\"><label>Значение для поиска</label>")
                .append("<input type=\"text\" name=\"q\" value=\"").append(esc(q))
                .append("\" required placeholder=\"Например: Толстой, 1869 или Роман\"></div>")
                .append("</div>")
                .append("<div style=\"margin-top:12px;display:flex;gap:8px\">")
                .append("<button type=\"submit\">Найти</button>")
                .append("<a class=\"btn btn-secondary\" href=\"/reader/search\">Сбросить</a>")
                .append("</div></form></div>");

        if (results != null) {
            sb.append("<div class=\"card\"><h3>Результаты поиска (найдено: ").append(results.size()).append(")</h3>")
                    .append(booksTable(results, 1, null, true))
                    .append("</div>");
        }
        sb.append(layoutEnd());
        return sb.toString();
    }

    // 3.2.3 Просмотр своего аккаунта читателем
    public static String readerAccountPage(UserAccount user) {
        return layoutStart("Мой аккаунт", user, "account")
                + renderAccountCard(user, "Личный кабинет читателя")
                + layoutEnd();
    }

    private static String renderAccountCard(UserAccount account, String heading) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"card\"><h2>").append(esc(heading)).append("</h2>")
                .append("<p><b>Логин:</b> ").append(esc(account.username))
                .append(" &nbsp;|&nbsp; <b>ФИО:</b> ").append(esc(account.fullName))
                .append(" &nbsp;|&nbsp; <b>Роль:</b> ").append(account.isLibrarian() ? "Библиотекарь" : "Читатель")
                .append(" &nbsp;|&nbsp; <b>Всего выдано книг:</b> ").append(account.loans.size()).append("</p>");

        sb.append("<h3>Выданные книги</h3>");
        if (account.loans.isEmpty()) {
            sb.append("<p class=\"hint\">За этим аккаунтом пока не числится выданных книг.</p>");
        } else {
            sb.append("<div class=\"table-scroll\"><table><thead><tr>")
                    .append("<th>ID книги</th><th>Название</th><th>Автор</th><th>Дата выдачи</th>")
                    .append("</tr></thead><tbody>");
            for (Loan loan : account.loans) {
                sb.append("<tr>")
                        .append("<td>").append(esc(loan.bookId)).append("</td>")
                        .append("<td><b>").append(esc(loan.title)).append("</b></td>")
                        .append("<td>").append(esc(loan.author)).append("</td>")
                        .append("<td>").append(esc(loan.issueDate)).append("</td>")
                        .append("</tr>");
            }
            sb.append("</tbody></table></div>");
        }
        sb.append("</div>");
        return sb.toString();
    }
}
