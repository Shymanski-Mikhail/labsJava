package webapp;

import java.awt.Desktop;
import java.io.File;
import java.net.URI;

public class Main {
    public static void main(String[] args) {
        int port = 8080;
        boolean openBrowser = true;
        for (String arg : args) {
            if ("--no-browser".equals(arg)) {
                openBrowser = false;
            } else if (arg.startsWith("--port=")) {
                port = Integer.parseInt(arg.substring("--port=".length()));
            }
        }

        File resDir = resolveResourcesDir();
        String booksXml = new File(resDir, "library.xml").getPath();
        String booksXsd = new File(resDir, "library.xsd").getPath();
        String usersXml = new File(resDir, "users.xml").getPath();
        String usersXsd = new File(resDir, "users.xsd").getPath();

        try {
            XmlService bookService = new XmlService(booksXml, booksXsd);
            bookService.loadAndValidate();

            UserXmlService userService = new UserXmlService(usersXml, usersXsd);
            userService.loadAndValidate();

            LibraryWebServer webServer = new LibraryWebServer(bookService, userService, port);
            webServer.start();

            String url = "http://localhost:" + port + "/";
            System.out.println("==================================================");
            System.out.println("Веб-приложение «Библиотека» запущено: " + url);
            System.out.println("Книги (XML + XSD): " + booksXml);
            System.out.println("Аккаунты (XML + XSD): " + usersXml);
            System.out.println("Тестовые аккаунты:");
            System.out.println("  Библиотекарь: admin / admin");
            System.out.println("  Читатель:     ivanov / 1234  (или petrova / 1234)");
            System.out.println("Для остановки нажмите Ctrl+C");
            System.out.println("==================================================");

            if (openBrowser && Desktop.isDesktopSupported()) {
                try {
                    Desktop.getDesktop().browse(new URI(url));
                } catch (Exception ignored) {}
            }
        } catch (Exception e) {
            System.err.println("Ошибка запуска приложения: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static File resolveResourcesDir() {
        File local = new File("resources/library");
        if (new File(local, "library.xml").exists()) {
            return local;
        }
        File nested = new File("lab9/resources/library");
        if (new File(nested, "library.xml").exists()) {
            return nested;
        }
        return local;
    }
}
