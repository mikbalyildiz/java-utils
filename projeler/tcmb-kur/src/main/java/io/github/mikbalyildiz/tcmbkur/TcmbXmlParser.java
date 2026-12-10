package io.github.mikbalyildiz.tcmbkur;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

/**
 * Parses the TCMB "today.xml" bulletin format using the JDK DOM parser.
 *
 * <p>External entities and DTDs are disabled, so untrusted documents cannot
 * trigger network or file system access.
 */
public final class TcmbXmlParser {

    private static final DateTimeFormatter BULLETIN_DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public RateTable parse(InputStream in) throws RateParseException {
        Document doc;
        try {
            doc = newBuilder().parse(in);
        } catch (SAXException | IOException e) {
            throw new RateParseException("Invalid XML document: " + e.getMessage(), e);
        }

        Element root = doc.getDocumentElement();
        if (!"Tarih_Date".equals(root.getTagName())) {
            throw new RateParseException("Unexpected root element: " + root.getTagName());
        }

        LocalDate date = parseDate(root.getAttribute("Tarih"));
        String bulletinNo = root.getAttribute("Bulten_No");

        NodeList nodes = root.getElementsByTagName("Currency");
        List<Currency> currencies = new ArrayList<>(nodes.getLength());
        for (int i = 0; i < nodes.getLength(); i++) {
            currencies.add(parseCurrency((Element) nodes.item(i)));
        }
        return new RateTable(date, bulletinNo.isEmpty() ? null : bulletinNo, currencies);
    }

    private static DocumentBuilder newBuilder() throws RateParseException {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);
            DocumentBuilder builder = factory.newDocumentBuilder();
            // Keep parse errors out of stderr; they are reported through exceptions.
            builder.setErrorHandler(null);
            return builder;
        } catch (ParserConfigurationException e) {
            throw new RateParseException("XML parser could not be configured", e);
        }
    }

    private static LocalDate parseDate(String value) throws RateParseException {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim(), BULLETIN_DATE);
        } catch (DateTimeParseException e) {
            throw new RateParseException("Invalid bulletin date: " + value, e);
        }
    }

    private static Currency parseCurrency(Element el) throws RateParseException {
        String code = el.getAttribute("CurrencyCode");
        if (code.isEmpty()) {
            code = el.getAttribute("Kod");
        }
        if (code.isEmpty()) {
            throw new RateParseException("Currency element without a code");
        }
        String unitText = text(el, "Unit");
        int unit;
        try {
            unit = unitText == null ? 1 : Integer.parseInt(unitText);
        } catch (NumberFormatException e) {
            throw new RateParseException("Invalid unit for " + code + ": " + unitText, e);
        }
        return new Currency(
                code,
                unit,
                text(el, "Isim"),
                text(el, "CurrencyName"),
                decimal(el, "ForexBuying", code),
                decimal(el, "ForexSelling", code),
                decimal(el, "BanknoteBuying", code),
                decimal(el, "BanknoteSelling", code));
    }

    /** Returns the trimmed text of the first matching child, or {@code null} if missing or empty. */
    private static String text(Element parent, String tag) {
        NodeList list = parent.getElementsByTagName(tag);
        if (list.getLength() == 0) {
            return null;
        }
        String value = list.item(0).getTextContent().trim();
        return value.isEmpty() ? null : value;
    }

    private static BigDecimal decimal(Element parent, String tag, String code) throws RateParseException {
        String value = text(parent, tag);
        if (value == null) {
            return null;
        }
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            throw new RateParseException("Invalid " + tag + " for " + code + ": " + value, e);
        }
    }
}
