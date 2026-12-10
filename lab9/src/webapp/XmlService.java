package webapp;

import org.w3c.dom.*;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import javax.xml.xpath.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class XmlService {

    private final File xmlFile;
    private final File xsdFile;
    private Schema schema;
    private Document doc;

    public XmlService(String xmlPath, String xsdPath) {
        this.xmlFile = new File(xmlPath);
        this.xsdFile = new File(xsdPath);
    }

    public synchronized void loadAndValidate() throws Exception {
        SchemaFactory sf = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        this.schema = sf.newSchema(xsdFile);

        Validator validator = schema.newValidator();
        validator.validate(new StreamSource(xmlFile));

        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        dbf.setSchema(schema);
        DocumentBuilder db = dbf.newDocumentBuilder();
        this.doc = db.parse(xmlFile);
        stripWhitespaceNodes(this.doc.getDocumentElement());
    }

    public synchronized List<Book> getAllBooks() {
        List<Book> list = new ArrayList<>();
        NodeList nodes = doc.getElementsByTagName("book");
        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            list.add(toBook(e));
        }
        return list;
    }

    public synchronized Book findById(String id) throws Exception {
        XPath xp = XPathFactory.newInstance().newXPath();
        xp.setXPathVariableResolver(v -> "target".equals(v.getLocalPart()) ? id : null);
        Element e = (Element) xp.evaluate("//book[@id=$target]", doc, XPathConstants.NODE);
        return e == null ? null : toBook(e);
    }

    private Book toBook(Element e) {
        Book b = new Book();
        b.id = e.getAttribute("id");
        b.copies = Integer.parseInt(e.getAttribute("copies"));
        b.available = Integer.parseInt(e.getAttribute("available"));
        b.title = text(e, "title");
        b.author = text(e, "author");
        b.year = Integer.parseInt(text(e, "year"));
        b.category = text(e, "category");
        b.price = Double.parseDouble(text(e, "price"));
        return b;
    }

    private String text(Element parent, String tag) {
        NodeList nl = parent.getElementsByTagName(tag);
        return nl.getLength() > 0 ? nl.item(0).getTextContent().trim() : "";
    }

    public synchronized void addBook(Book b) throws Exception {
        if (b.id == null || b.id.isBlank()) {
            throw new IllegalArgumentException("ID книги не может быть пустым");
        }
        if (findById(b.id) != null) {
            throw new IllegalArgumentException("Книга с ID '" + b.id + "' уже существует");
        }
        if (b.copies <= 0) {
            throw new IllegalArgumentException("Общее количество экземпляров должно быть > 0");
        }
        if (b.available < 0 || b.available > b.copies) {
            throw new IllegalArgumentException("Количество в наличии должно быть от 0 до " + b.copies);
        }
        if (b.price < 0) {
            throw new IllegalArgumentException("Цена не может быть отрицательной");
        }

        Element book = doc.createElement("book");
        book.setAttribute("id", b.id);
        book.setAttribute("copies", String.valueOf(b.copies));
        book.setAttribute("available", String.valueOf(b.available));

        book.appendChild(makeText("title", b.title));
        book.appendChild(makeText("author", b.author));
        book.appendChild(makeText("year", String.valueOf(b.year)));
        book.appendChild(makeText("category", b.category));
        book.appendChild(makeText("price", String.format(Locale.US, "%.2f", b.price)));

        doc.getDocumentElement().appendChild(book);
        save();
    }

    private Element makeText(String tag, String value) {
        Element el = doc.createElement(tag);
        el.setTextContent(value);
        return el;
    }

    // Поиск по автору через XPath (подстрока, без учёта регистра)
    public synchronized List<Book> findByAuthor(String author) throws Exception {
        String lower = "абвгдеёжзийклмнопрстуфхцчшщъыьэюяabcdefghijklmnopqrstuvwxyz";
        String upper = "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String expr = "//book[contains(translate(author, '" + upper + "', '" + lower + "'), "
                + "translate($query, '" + upper + "', '" + lower + "'))]";
        return findByXPathWithVar(expr, author);
    }

    // Поиск по году через XPath
    public synchronized List<Book> findByYear(int year) throws Exception {
        return findByXPathWithVar("//book[year=$query]", String.valueOf(year));
    }

    // Поиск по категории через XPath (подстрока, без учёта регистра)
    public synchronized List<Book> findByCategory(String category) throws Exception {
        String lower = "абвгдеёжзийклмнопрстуфхцчшщъыьэюяabcdefghijklmnopqrstuvwxyz";
        String upper = "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String expr = "//book[contains(translate(category, '" + upper + "', '" + lower + "'), "
                + "translate($query, '" + upper + "', '" + lower + "'))]";
        return findByXPathWithVar(expr, category);
    }

    private List<Book> findByXPathWithVar(String expr, String queryValue) throws Exception {
        XPath xp = XPathFactory.newInstance().newXPath();
        xp.setXPathVariableResolver(v -> "query".equals(v.getLocalPart()) ? queryValue : null);
        NodeList nl = (NodeList) xp.evaluate(expr, doc, XPathConstants.NODESET);
        List<Book> res = new ArrayList<>();
        for (int i = 0; i < nl.getLength(); i++) {
            res.add(toBook((Element) nl.item(i)));
        }
        return res;
    }

    // Переоценка книги (изменение цены)
    public synchronized boolean changePrice(String id, double newPrice) throws Exception {
        if (newPrice < 0) {
            throw new IllegalArgumentException("Цена не может быть отрицательной");
        }
        XPath xp = XPathFactory.newInstance().newXPath();
        xp.setXPathVariableResolver(v -> "target".equals(v.getLocalPart()) ? id : null);
        Element book = (Element) xp.evaluate("//book[@id=$target]", doc, XPathConstants.NODE);
        if (book == null) return false;

        Element price = (Element) book.getElementsByTagName("price").item(0);
        price.setTextContent(String.format(Locale.US, "%.2f", newPrice));
        save();
        return true;
    }

    // Уменьшение количества экземпляров книги в наличии на 1
    public synchronized Book lendBook(String id) throws Exception {
        XPath xp = XPathFactory.newInstance().newXPath();
        xp.setXPathVariableResolver(v -> "target".equals(v.getLocalPart()) ? id : null);
        Element book = (Element) xp.evaluate("//book[@id=$target]", doc, XPathConstants.NODE);
        if (book == null) {
            throw new IllegalArgumentException("Книга с ID '" + id + "' не найдена");
        }
        int available = Integer.parseInt(book.getAttribute("available"));
        if (available <= 0) {
            return null;
        }
        book.setAttribute("available", String.valueOf(available - 1));
        save();
        return toBook(book);
    }

    public synchronized void save() throws Exception {
        stripWhitespaceNodes(doc.getDocumentElement());
        if (schema != null) {
            schema.newValidator().validate(new DOMSource(doc));
        }
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer t = tf.newTransformer();
        t.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        t.setOutputProperty(OutputKeys.INDENT, "yes");
        t.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
        t.transform(new DOMSource(doc), new StreamResult(xmlFile));
    }

    private void stripWhitespaceNodes(Node node) {
        NodeList children = node.getChildNodes();
        for (int i = children.getLength() - 1; i >= 0; i--) {
            Node child = children.item(i);
            if (child.getNodeType() == Node.TEXT_NODE && child.getTextContent().trim().isEmpty()) {
                node.removeChild(child);
            } else if (child.getNodeType() == Node.ELEMENT_NODE) {
                stripWhitespaceNodes(child);
            }
        }
    }
}
