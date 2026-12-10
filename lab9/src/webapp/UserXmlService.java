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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class UserXmlService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final File xmlFile;
    private final File xsdFile;
    private Schema schema;
    private Document doc;

    public UserXmlService(String xmlPath, String xsdPath) {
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

    public synchronized UserAccount authenticate(String username, String password) throws Exception {
        UserAccount user = findByUsername(username);
        if (user != null && user.password.equals(password)) {
            return user;
        }
        return null;
    }

    public synchronized UserAccount findByUsername(String username) throws Exception {
        Element el = findUserElement(username);
        return el == null ? null : toUser(el);
    }

    public synchronized List<UserAccount> getAllReaders() throws Exception {
        XPath xp = XPathFactory.newInstance().newXPath();
        NodeList nl = (NodeList) xp.evaluate("//user[@role='READER']", doc, XPathConstants.NODESET);
        List<UserAccount> list = new ArrayList<>();
        for (int i = 0; i < nl.getLength(); i++) {
            list.add(toUser((Element) nl.item(i)));
        }
        return list;
    }

    public synchronized List<UserAccount> getAllUsers() {
        NodeList nl = doc.getElementsByTagName("user");
        List<UserAccount> list = new ArrayList<>();
        for (int i = 0; i < nl.getLength(); i++) {
            list.add(toUser((Element) nl.item(i)));
        }
        return list;
    }

    public synchronized UserAccount registerUser(String username, String password, String fullName, String role) throws Exception {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Логин не может быть пустым");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Пароль не может быть пустым");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("ФИО не может быть пустым");
        }
        String normalizedRole = "LIBRARIAN".equalsIgnoreCase(role) ? "LIBRARIAN" : "READER";
        if (findUserElement(username) != null) {
            throw new IllegalArgumentException("Пользователь с логином '" + username + "' уже зарегистрирован");
        }

        Element userEl = doc.createElement("user");
        userEl.setAttribute("username", username);
        userEl.setAttribute("role", normalizedRole);

        userEl.appendChild(makeText("password", password));
        userEl.appendChild(makeText("fullName", fullName));
        userEl.appendChild(doc.createElement("loans"));

        doc.getDocumentElement().appendChild(userEl);
        save();
        return toUser(userEl);
    }

    public synchronized void recordLoan(String readerUsername, Book book) throws Exception {
        Element userEl = findUserElement(readerUsername);
        if (userEl == null) {
            throw new IllegalArgumentException("Читатель '" + readerUsername + "' не найден");
        }
        if (!"READER".equalsIgnoreCase(userEl.getAttribute("role"))) {
            throw new IllegalArgumentException("Книги выдаются только пользователям с ролью Читатель");
        }

        NodeList loansList = userEl.getElementsByTagName("loans");
        Element loansEl;
        if (loansList.getLength() > 0) {
            loansEl = (Element) loansList.item(0);
        } else {
            loansEl = doc.createElement("loans");
            userEl.appendChild(loansEl);
        }

        Element loanEl = doc.createElement("loan");
        loanEl.setAttribute("bookId", book.id);
        loanEl.appendChild(makeText("title", book.title));
        loanEl.appendChild(makeText("author", book.author));
        loanEl.appendChild(makeText("issueDate", LocalDateTime.now().format(DATE_FMT)));

        loansEl.appendChild(loanEl);
        save();
    }

    private Element findUserElement(String username) throws Exception {
        XPath xp = XPathFactory.newInstance().newXPath();
        xp.setXPathVariableResolver(v -> "u".equals(v.getLocalPart()) ? username : null);
        return (Element) xp.evaluate("//user[@username=$u]", doc, XPathConstants.NODE);
    }

    private UserAccount toUser(Element e) {
        UserAccount u = new UserAccount();
        u.username = e.getAttribute("username");
        u.role = e.getAttribute("role");
        u.password = text(e, "password");
        u.fullName = text(e, "fullName");

        NodeList loanNodes = e.getElementsByTagName("loan");
        for (int i = 0; i < loanNodes.getLength(); i++) {
            Element le = (Element) loanNodes.item(i);
            Loan loan = new Loan(
                    le.getAttribute("bookId"),
                    text(le, "title"),
                    text(le, "author"),
                    text(le, "issueDate")
            );
            u.loans.add(loan);
        }
        return u;
    }

    private String text(Element parent, String tag) {
        NodeList nl = parent.getElementsByTagName(tag);
        return nl.getLength() > 0 ? nl.item(0).getTextContent().trim() : "";
    }

    private Element makeText(String tag, String value) {
        Element el = doc.createElement(tag);
        el.setTextContent(value);
        return el;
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
