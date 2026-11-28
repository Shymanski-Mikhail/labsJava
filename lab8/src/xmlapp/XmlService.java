package xmlapp;

import org.w3c.dom.*;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import javax.xml.xpath.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class XmlService {

    private final File xmlFile;
    private final File xsdFile;
    private Document doc;

    public XmlService(String xmlPath, String xsdPath) {
        this.xmlFile = new File(xmlPath);
        this.xsdFile = new File(xsdPath);
    }

    public void loadAndValidate() throws Exception {
        SchemaFactory sf = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        Schema schema = sf.newSchema(xsdFile);

        Validator validator = schema.newValidator();
        validator.validate(new javax.xml.transform.stream.StreamSource(xmlFile));

        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        dbf.setSchema(schema);
        DocumentBuilder db = dbf.newDocumentBuilder();
        this.doc = db.parse(xmlFile);
    }

    public Document getDocument() { return doc; }

    public List<Book> getAllBooks() {
        List<Book> list = new ArrayList<>();
        NodeList nodes = doc.getElementsByTagName("book");
        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            list.add(toBook(e));
        }
        return list;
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

    public void addBook(Book b) throws Exception {
        Element book = doc.createElement("book");
        book.setAttribute("id", b.id);
        book.setAttribute("copies", String.valueOf(b.copies));
        book.setAttribute("available", String.valueOf(b.available));

        book.appendChild(makeText("title", b.title));
        book.appendChild(makeText("author", b.author));
        book.appendChild(makeText("year", String.valueOf(b.year)));
        book.appendChild(makeText("category", b.category));
        book.appendChild(makeText("price", String.valueOf(b.price)));

        doc.getDocumentElement().appendChild(book);
        save();
    }

    private Element makeText(String tag, String value) {
        Element el = doc.createElement(tag);
        el.setTextContent(value);
        return el;
    }

    public List<Book> findByAuthor(String author) throws Exception {
        return findByXPath("//book[author='" + author + "']");
    }

    public List<Book> findByYear(int year) throws Exception {
        return findByXPath("//book[year='" + year + "']");
    }

    public List<Book> findByCategory(String category) throws Exception {
        return findByXPath("//book[category='" + category + "']");
    }

    private List<Book> findByXPath(String expr) throws Exception {
        XPath xp = XPathFactory.newInstance().newXPath();
        NodeList nl = (NodeList) xp.evaluate(expr, doc, XPathConstants.NODESET);
        List<Book> res = new ArrayList<>();
        for (int i = 0; i < nl.getLength(); i++) {
            res.add(toBook((Element) nl.item(i)));
        }
        return res;
    }

    // 4.3.4 — переоценка книги
    public boolean changePrice(String id, double newPrice) throws Exception {
        XPath xp = XPathFactory.newInstance().newXPath();
        Element book = (Element) xp.evaluate(
                "//book[@id='" + id + "']", doc, XPathConstants.NODE);
        if (book == null) return false;
        Element price = (Element) book.getElementsByTagName("price").item(0);
        price.setTextContent(String.valueOf(newPrice));
        save();
        return true;
    }

    public boolean lendBook(String id) throws Exception {
        XPath xp = XPathFactory.newInstance().newXPath();
        Element book = (Element) xp.evaluate(
                "//book[@id='" + id + "']", doc, XPathConstants.NODE);
        if (book == null) return false;
        int available = Integer.parseInt(book.getAttribute("available"));
        if (available <= 0) return false;
        book.setAttribute("available", String.valueOf(available - 1));
        save();
        return true;
    }

    public void save() throws Exception {
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer t = tf.newTransformer();
        t.setOutputProperty(OutputKeys.INDENT, "yes");
        t.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
        t.transform(new DOMSource(doc), new StreamResult(xmlFile));
    }
}