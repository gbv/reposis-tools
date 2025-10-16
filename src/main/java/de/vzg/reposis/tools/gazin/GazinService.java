package de.vzg.reposis.tools.gazin;

import static java.util.regex.Pattern.*;
import static java.util.regex.Pattern.quote;

import java.io.FileInputStream;
import java.io.InputStream;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.sax.ToXMLContentHandler;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.xpath.XPathExpression;
import org.jdom2.xpath.XPathFactory;
import org.springframework.stereotype.Service;

import de.vzg.reposis.tools.gazin.GazinMetadata.GazinMetadataBuilder;
import de.vzg.reposis.tools.mycore.MyCoReObjectService;

@Service
public class GazinService {

    public static final String ALIAS_XPATH = "/mycoreobject/service/servflags/servflag[@type='alias']";
    public static final String TITLE_XPATH_KU =
        "/mycoreobject/metadata/def.modsContainer/modsContainer/mods:mods/mods:titleInfo[@xml:lang=\"ku\"]/mods:title";
    public static final String TITLE_XPATH_TR =
        "/mycoreobject/metadata/def.modsContainer/modsContainer/mods:mods/mods:titleInfo[@xml:lang=\"tr\"]/mods:title";

    MyCoReObjectService objectService;

    public GazinService(MyCoReObjectService objectService) {
        this.objectService = objectService;
    }

    public GazinMetadata parseGazinMetadata(String xmlText) {
        GazinMetadataBuilder builder = GazinMetadata.builder();

        builder.file(extractField(xmlText, "file"));
        builder.source(extractField(xmlText, "source audio file"));
        builder.performer(extractField(xmlText, "performer"));
        builder.author_composer(extractField(xmlText, "author-composer"));
        String title = extractField(xmlText, "title");
        if (title != null) {
            title = title.replace("<i>", "").replace("</i>", "");
            builder.title(title);
        }
        builder.genre(extractField(xmlText, "genre"));
        builder.year(extractField(xmlText, "year of recording"));
        builder.kurdish_transcription(extractField(xmlText, "Kurdish transcription"));
        builder.kurdish_proofreading(extractField(xmlText, "Kurdish proofreading"));
        builder.turkish_translation(extractField(xmlText, "Turkish translation"));

        return builder.build();
    }

    private String extractField(String text, String fieldName) {
        String pattern = "<p>@" + quote(fieldName) + ":\\s*[\\u00A0]*(.*?)</p>";
        Pattern regex = compile(pattern, CASE_INSENSITIVE | DOTALL);
        Matcher matcher = regex.matcher(text);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return null;
    }

    public String parseGazinDocument(String docFilePath) {
        AutoDetectParser autoDetectParser = new AutoDetectParser();
        ToXMLContentHandler handler = new ToXMLContentHandler();
        Metadata metadata = new Metadata();
        String xml;

        try (InputStream stream = new FileInputStream(docFilePath)) {
            autoDetectParser.parse(stream, handler, metadata);
            xml = handler.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return xml;
    }

    public void applyGazinMetadata(String parentMyCoReId, Document mycoreObject,
        GazinMetadata gazinMetadata) {
        objectService.setParent(mycoreObject, parentMyCoReId);

        if (gazinMetadata.getTitle() != null) {
            XPathExpression<Element> titleExpr = XPathFactory.instance()
                .compile(TITLE_XPATH_KU,
                    org.jdom2.filter.Filters.element(),
                    null,
                    MyCoReObjectService.MODS_NAMESPACE,
                    MyCoReObjectService.XLINK_NAMESPACE);

            Element titleElement = titleExpr.evaluateFirst(mycoreObject);
            if (titleElement != null) {
                titleElement.setText(gazinMetadata.getTitle());
            } else {
                throw new RuntimeException("Title element not found in template");
            }

            XPathExpression<Element> aliasExpr = XPathFactory.instance()
                .compile(ALIAS_XPATH,
                    org.jdom2.filter.Filters.element(),
                    null,
                    MyCoReObjectService.MODS_NAMESPACE,
                    MyCoReObjectService.XLINK_NAMESPACE);
            Element aliasElement = aliasExpr.evaluateFirst(mycoreObject);
            if (aliasElement != null) {
                String normalizedTitleFirstWord = gazinMetadata.getTitle().trim().split("\\s+", 2)[0]
                    .replaceAll("[^\\p{L}\\p{N}]", "")
                    .toLowerCase();
                aliasElement.setText(normalizedTitleFirstWord);
            } else {
                throw new RuntimeException("Alias element not found in template");
            }

        } else {
            throw new RuntimeException("Title is required in Gazin metadata");
        }
    }

    /**
     * Setzt sowohl den kurdischen als auch den türkischen Titel im MyCoRe-Objekt
     *
     * @param mycoreObject Das MyCoRe-Objekt
     * @param kuTitle Der kurdische Titel
     * @param trTitle Der türkische Titel
     */
    public void setTitles(Document mycoreObject, String kuTitle, String trTitle) {
        if (kuTitle == null || trTitle == null) {
            throw new RuntimeException("Both kurdish and turkish titles are required");
        }

        // Kurdischen Titel setzen
        XPathExpression<Element> kuTitleExpr = XPathFactory.instance()
            .compile(TITLE_XPATH_KU,
                org.jdom2.filter.Filters.element(),
                null,
                MyCoReObjectService.MODS_NAMESPACE,
                MyCoReObjectService.XLINK_NAMESPACE);

        Element kuTitleElement = kuTitleExpr.evaluateFirst(mycoreObject);
        if (kuTitleElement != null) {
            kuTitleElement.setText(kuTitle);
        } else {
            throw new RuntimeException("Kurdish title element not found in template");
        }

        // Türkischen Titel setzen
        XPathExpression<Element> trTitleExpr = XPathFactory.instance()
            .compile(TITLE_XPATH_TR,
                org.jdom2.filter.Filters.element(),
                null,
                MyCoReObjectService.MODS_NAMESPACE,
                MyCoReObjectService.XLINK_NAMESPACE);

        Element trTitleElement = trTitleExpr.evaluateFirst(mycoreObject);
        if (trTitleElement != null) {
            trTitleElement.setText(trTitle);
        } else {
            throw new RuntimeException("Turkish title element not found in template");
        }
    }

    /**
     * Setzt nur den kurdischen Titel und entfernt den türkischen Titel komplett aus dem Dokument
     *
     * @param mycoreObject Das MyCoRe-Objekt
     * @param kuTitle Der kurdische Titel
     */
    public void setKurdishTitleOnly(Document mycoreObject, String kuTitle) {
        if (kuTitle == null) {
            throw new RuntimeException("Kurdish title is required");
        }

        // Kurdischen Titel setzen
        XPathExpression<Element> kuTitleExpr = XPathFactory.instance()
            .compile(TITLE_XPATH_KU,
                org.jdom2.filter.Filters.element(),
                null,
                MyCoReObjectService.MODS_NAMESPACE,
                MyCoReObjectService.XLINK_NAMESPACE);

        Element kuTitleElement = kuTitleExpr.evaluateFirst(mycoreObject);
        if (kuTitleElement != null) {
            kuTitleElement.setText(kuTitle);
        } else {
            throw new RuntimeException("Kurdish title element not found in template");
        }

        // Türkischen Titel-Eintrag entfernen
        XPathExpression<Element> trTitleInfoExpr = XPathFactory.instance()
            .compile(
                "/mycoreobject/metadata/def.modsContainer/modsContainer/mods:mods/mods:titleInfo[@xml:lang=\"tr\"]",
                org.jdom2.filter.Filters.element(),
                null,
                MyCoReObjectService.MODS_NAMESPACE,
                MyCoReObjectService.XLINK_NAMESPACE);

        Element trTitleInfoElement = trTitleInfoExpr.evaluateFirst(mycoreObject);
        if (trTitleInfoElement != null) {
            trTitleInfoElement.detach();
        }
    }
}
