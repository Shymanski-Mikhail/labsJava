package xmlapp;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class LibraryApp extends JFrame {

    private final XmlService xml;
    private final JTable table;
    private final DefaultTableModel model;

    public LibraryApp(XmlService xml) {
        this.xml = xml;
        setTitle("Библиотека — XML (DOM + XPath + XSD)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        model = new DefaultTableModel(
                new Object[]{"ID", "Название", "Автор", "Год", "Категория",
                        "Цена", "Всего", "В наличии"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        setJMenuBar(buildMenu());
        refreshTable(xml.getAllBooks());
    }

    private JMenuBar buildMenu() {
        JMenuBar bar = new JMenuBar();

        JMenu books = new JMenu("Книги");
        JMenuItem all = new JMenuItem("Показать все");
        all.addActionListener(e -> refreshTable(xml.getAllBooks()));
        books.add(all);

        JMenuItem add = new JMenuItem("Добавить книгу");
        add.addActionListener(e -> onAdd());
        books.add(add);

        JMenuItem price = new JMenuItem("Изменить цену");
        price.addActionListener(e -> onChangePrice());
        books.add(price);

        JMenuItem lend = new JMenuItem("Выдать книгу");
        lend.addActionListener(e -> onLend());
        books.add(lend);

        JMenu search = new JMenu("Поиск");
        JMenuItem byAuthor = new JMenuItem("По автору");
        byAuthor.addActionListener(e -> onSearchAuthor());
        search.add(byAuthor);

        JMenuItem byYear = new JMenuItem("По году");
        byYear.addActionListener(e -> onSearchYear());
        search.add(byYear);

        JMenuItem byCat = new JMenuItem("По категории");
        byCat.addActionListener(e -> onSearchCategory());
        search.add(byCat);

        bar.add(books);
        bar.add(search);
        return bar;
    }

    private void refreshTable(List<Book> books) {
        model.setRowCount(0);
        for (Book b : books) {
            model.addRow(new Object[]{
                    b.id, b.title, b.author, b.year, b.category,
                    b.price, b.copies, b.available
            });
        }
    }

    private void onAdd() {
        try {
            JTextField id = new JTextField();
            JTextField title = new JTextField();
            JTextField author = new JTextField();
            JTextField year = new JTextField();
            JTextField category = new JTextField();
            JTextField price = new JTextField();
            JTextField copies = new JTextField();
            JTextField available = new JTextField();

            Object[] msg = {
                    "ID:", id, "Название:", title, "Автор:", author,
                    "Год:", year, "Категория:", category, "Цена:", price,
                    "Всего экз.:", copies, "В наличии:", available
            };

            int res = JOptionPane.showConfirmDialog(this, msg,
                    "Новая книга", JOptionPane.OK_CANCEL_OPTION);
            if (res != JOptionPane.OK_OPTION) return;

            Book b = new Book(
                    id.getText().trim(),
                    title.getText().trim(),
                    author.getText().trim(),
                    Integer.parseInt(year.getText().trim()),
                    category.getText().trim(),
                    Double.parseDouble(price.getText().trim()),
                    Integer.parseInt(copies.getText().trim()),
                    Integer.parseInt(available.getText().trim())
            );
            xml.addBook(b);
            refreshTable(xml.getAllBooks());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage());
        }
    }

    private void onSearchAuthor() {
        String author = JOptionPane.showInputDialog(this, "Автор:");
        if (author == null) return;
        try {
            refreshTable(xml.findByAuthor(author.trim()));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage());
        }
    }

    private void onSearchYear() {
        String s = JOptionPane.showInputDialog(this, "Год:");
        if (s == null) return;
        try {
            refreshTable(xml.findByYear(Integer.parseInt(s.trim())));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage());
        }
    }

    private void onSearchCategory() {
        String cat = JOptionPane.showInputDialog(this, "Категория:");
        if (cat == null) return;
        try {
            refreshTable(xml.findByCategory(cat.trim()));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage());
        }
    }

    private void onChangePrice() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Выберите книгу в таблице");
            return;
        }
        String id = (String) model.getValueAt(row, 0);
        String s = JOptionPane.showInputDialog(this, "Новая цена:");
        if (s == null) return;
        try {
            if (!xml.changePrice(id, Double.parseDouble(s.trim()))) {
                JOptionPane.showMessageDialog(this, "Книга не найдена");
                return;
            }
            refreshTable(xml.getAllBooks());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage());
        }
    }

    private void onLend() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Выберите книгу в таблице");
            return;
        }
        String id = (String) model.getValueAt(row, 0);
        try {
            if (!xml.lendBook(id)) {
                JOptionPane.showMessageDialog(this, "Нет в наличии");
                return;
            }
            refreshTable(xml.getAllBooks());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage());
        }
    }
}