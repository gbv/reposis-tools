package de.vzg.reposis.tools.shell;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.xpath.XPathExpression;
import org.jdom2.xpath.XPathFactory;
import org.springframework.shell.command.annotation.Command;
import org.springframework.shell.command.annotation.Option;

import de.vzg.reposis.tools.gazin.GazinMetadata;
import de.vzg.reposis.tools.gazin.GazinService;
import de.vzg.reposis.tools.mycore.MyCoReObjectService;
import de.vzg.reposis.tools.mycore.MyCoReRestService;
import de.vzg.reposis.tools.youtube.YTDLPWrapper;

@Command(command = "gazin-tools")
public class GazinToolsShell {

    private final MyCoReObjectService objectService;
    private final MyCoReRestService restService;
    private final GazinService gazinService;
    private final YTDLPWrapper ytdlpWrapper;

    public GazinToolsShell(MyCoReObjectService objectService, GazinService gazinService,
        YTDLPWrapper ytdlpWrapper, MyCoReRestService restService) {
        this.objectService = objectService;
        this.gazinService = gazinService;
        this.ytdlpWrapper = ytdlpWrapper;
        this.restService = restService;
    }

    @Command(command = "create-document", description = "Create derivate mycore object for gazin audio file")
    public void createDerivateObject(
        @Option(shortNames = { 'f' }, longNames = { "doc-file" }, required = true) String docFilePath,
        @Option(shortNames = { 'P' }, longNames = {
            "parent-mycore-id" }, required = true) String parentMyCoReId,
        @Option(shortNames = { 'r' }, longNames = { "repository" }, required = true) String repository,
        @Option(shortNames = { 'u' }, longNames = { "user" }, required = true) String user,
        @Option(shortNames = { 'p' }, longNames = "password", required = true) String password,
        @Option(shortNames = { 'c' }, longNames = "cookies", required = false) String cookies) {
        // Stellen wir sicher, dass wir die türkische und kurdische Dokument-Variante haben
        String trDocPath = ensureTurkishDocPath(docFilePath);
        String kurDocPath = ensureKurdishDocPath(docFilePath);

        // Kurdischen Titel extrahieren
        String xmlKur = gazinService.parseGazinDocument(kurDocPath);
        GazinMetadata kurMetadata = gazinService.parseGazinMetadata(xmlKur);
        String kurdishTitle = kurMetadata.getTitle();

        // Bestimmen, welche Metadaten für die Audioquelle verwendet werden sollen
        GazinMetadata metadataForAudio = kurMetadata;
        String turkishTitle = null;

        if (trDocPath != null) {
            // Wenn türkische Datei existiert, extrahieren wir die Metadaten daraus (wie gefordert)
            String xmlTr = gazinService.parseGazinDocument(trDocPath);
            GazinMetadata trMetadata = gazinService.parseGazinMetadata(xmlTr);
            turkishTitle = trMetadata.getTitle();
        }

        List<String> files = new ArrayList<String>();
        String source = metadataForAudio.getSource();
        String outputFile = null;

        if (source.startsWith("http://youtube") || source.startsWith("https://youtube") ||
            source.startsWith("http://www.youtube") || source.startsWith("https://www.youtube")) {
            // youtube
            System.out.println("Downloading audio from youtube: " + source);
            String[] split = docFilePath.split("/");
            String lastPart = split[split.length - 1].replace(".docx", ".mp3");

            outputFile = ytdlpWrapper.downloadAudio(source, lastPart, cookies);
            files.add(outputFile);
        } else if (source.startsWith("http://") || source.startsWith("https://")) {
            System.err.println(
                "Currently only local files and youtube are supported as source audio file. Found: "
                    + source);
            return;
        } else {
            String[] split = docFilePath.split("/");
            String pathToDocFile = String.join("/", Stream.of(split).limit(split.length - 1).toList());
            System.out.println("Using local audio file: " + source + ".MP3");
            files.add(pathToDocFile + "/" + source + ".MP3");
        }

        String token;
        try {
            token = restService.getLoginToken(repository, user, password);
            Document mycoreObject = objectService.readFromClasspath("template/gazin/gazin_template.xml");

            // Metadaten anwenden
            objectService.setParent(mycoreObject, parentMyCoReId);

            if (turkishTitle != null) {
                // Beide Titel setzen, wenn türkischer Titel vorhanden
                gazinService.setTitles(mycoreObject, kurdishTitle, turkishTitle);
            } else {
                // Nur kurdischen Titel setzen und türkischen Titel aus Template entfernen
                gazinService.setKurdishTitleOnly(mycoreObject, kurdishTitle);
            }

            // Alias setzen basierend auf dem kurdischen Titel
            if (kurdishTitle != null) {
                XPathExpression<Element> aliasExpr = XPathFactory.instance()
                    .compile(GazinService.ALIAS_XPATH,
                        org.jdom2.filter.Filters.element(),
                        null,
                        MyCoReObjectService.MODS_NAMESPACE,
                        MyCoReObjectService.XLINK_NAMESPACE);
                Element aliasElement = aliasExpr.evaluateFirst(mycoreObject);
                if (aliasElement != null) {
                    String normalizedTitleFirstWord = kurdishTitle.trim().split("\\s+", 2)[0]
                        .replaceAll("[^\\p{L}\\p{N}]", "")
                        .toLowerCase();
                    aliasElement.setText(normalizedTitleFirstWord);
                } else {
                    throw new RuntimeException("Alias element not found in template");
                }
            } else {
                throw new RuntimeException("Kurdish title is required in Gazin metadata");
            }

            String mycoreID = restService.createObject(repository, token, mycoreObject);
            String derivateID = restService.createDerivate(repository, token, mycoreID);
            for (String file : files) {
                byte[] bytes = Files.readAllBytes(Paths.get(file));
                String[] split = file.split("/");
                String lastPart = split[split.length - 1].replace(".MP3", ".mp3");
                restService.uploadFile(repository, token, derivateID, mycoreID, bytes, lastPart);
            }
        } catch (IOException | URISyntaxException e) {
            throw new RuntimeException(e);
        }

        if (outputFile != null) {
            try {
                Files.deleteIfExists(Paths.get(outputFile));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Stellt sicher, dass der Pfad zur türkischen Dokumentvariante (_TR.docx) zurückgegeben wird, wenn verfügbar
     * Gibt null zurück, wenn die türkische Variante nicht existiert
     */
    private String ensureTurkishDocPath(String docFilePath) {
        if (docFilePath.endsWith("_TR.docx")) {
            return docFilePath;
        } else if (docFilePath.endsWith("_KUR.docx")) {
            String trPath = docFilePath.replace("_KUR.docx", "_TR.docx");
            if (Files.exists(Paths.get(trPath))) {
                return trPath;
            } else {
                return null; // Türkische Datei existiert nicht
            }
        } else {
            throw new RuntimeException("Document file must end with _TR.docx or _KUR.docx: " + docFilePath);
        }
    }

    /**
     * Stellt sicher, dass der Pfad zur kurdischen Dokumentvariante (_KUR.docx) zurückgegeben wird
     */
    private String ensureKurdishDocPath(String docFilePath) {
        if (docFilePath.endsWith("_KUR.docx")) {
            return docFilePath;
        } else if (docFilePath.endsWith("_TR.docx")) {
            return docFilePath.replace("_TR.docx", "_KUR.docx");
        } else {
            throw new RuntimeException("Document file must end with _TR.docx or _KUR.docx: " + docFilePath);
        }
    }
}
