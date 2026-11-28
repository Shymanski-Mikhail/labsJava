package xmlapp;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        String xmlPath = "resources/library/library.xml";
        String xsdPath = "resources/library/library.xsd";

        try {
            XmlService service = new XmlService(xmlPath, xsdPath);
            service.loadAndValidate();   // проверка по XSD при загрузке

            SwingUtilities.invokeLater(() -> {
                LibraryApp app = new LibraryApp(service);
                app.setVisible(true);
            });
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Ошибка загрузки/валидации XML:\n" + e.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
}