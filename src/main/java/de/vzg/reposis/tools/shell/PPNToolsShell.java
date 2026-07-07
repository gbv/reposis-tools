package de.vzg.reposis.tools.shell;


import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jdom2.Document;
import org.springframework.shell.command.annotation.Command;
import org.springframework.shell.command.annotation.Option;

import de.vzg.reposis.tools.mycore.MyCoReObjectService;
import de.vzg.reposis.tools.mycore.MyCoReRestService;

@Command(command = "ppn-tools")
public class PPNToolsShell {

    private static final Pattern RECEIVE_ID_PATTERN = Pattern.compile("/receive/([^/?#]+)");

    private final MyCoReObjectService objectService;
    private final MyCoReRestService restService;

    public PPNToolsShell(MyCoReObjectService objectService, MyCoReRestService restService) {
        this.objectService = objectService;
        this.restService = restService;
    }

    @Command(command = "add-noa-ppn-identifiers",
        description = "Add gvk PPN URI identifiers from a NOA CSV file to existing MyCoRe objects")
    public void addNoaPPNIdentifiers(
        @Option(shortNames = { 'f' }, longNames = { "csv-file" }, required = true) String csvFile,
        @Option(shortNames = { 'r' }, longNames = { "repository" }, required = true) String repository,
        @Option(shortNames = { 'u' }, longNames = { "user" }, required = true) String user,
        @Option(shortNames = { 'p' }, longNames = "password", required = true) String password,
        @Option(longNames = { "dry-run" }) boolean dryRun) {
        List<PPNUpdateRow> rows = readRows(Path.of(csvFile));
        System.out.println("Read " + rows.size() + " update rows from " + csvFile + ".");

        int changed = 0;
        int unchanged = 0;
        int failed = 0;

        try {
            String token = restService.getLoginToken(repository, user, password);
            for (PPNUpdateRow row : rows) {
                try {
                    UpdateResult result = updateObjectPPN(repository, token, row, dryRun);
                    if (result.changed()) {
                        changed++;
                    } else {
                        unchanged++;
                    }
                } catch (RuntimeException e) {
                    failed++;
                    System.err.println(e.getMessage());
                }
            }
        } catch (IOException | URISyntaxException e) {
            throw new RuntimeException(e);
        }

        System.out.println("Done. changed=" + changed + ", unchanged=" + unchanged + ", failed=" + failed
            + ", dryRun=" + dryRun);
    }

    @Command(command = "add-ppn-identifier",
        description = "Add a gvk PPN URI identifier to one MyCoRe object by receive URL")
    public void addPPNIdentifier(
        @Option(longNames = { "record-url" }, required = true) String recordUrl,
        @Option(longNames = { "ppn" }, required = true) String ppn,
        @Option(shortNames = { 'r' }, longNames = { "repository" }, required = true) String repository,
        @Option(shortNames = { 'u' }, longNames = { "user" }, required = true) String user,
        @Option(shortNames = { 'p' }, longNames = "password", required = true) String password,
        @Option(longNames = { "dry-run" }) boolean dryRun) {
        String objectID = extractObjectID(recordUrl)
            .orElseThrow(() -> new IllegalArgumentException("Record URL has no receive object ID: " + recordUrl));
        if (ppn.isBlank()) {
            throw new IllegalArgumentException("PPN must not be blank");
        }

        try {
            String token = restService.getLoginToken(repository, user, password);
            UpdateResult result = updateObjectPPN(repository, token, new PPNUpdateRow(objectID, ppn.trim()), dryRun);
            System.out.println("Done. " + result.message());
        } catch (IOException | URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    private UpdateResult updateObjectPPN(String repository, String token, PPNUpdateRow row, boolean dryRun) {
        try {
            Document object = restService.getObject(repository, token, row.objectID());
            boolean added = objectService.addPPNUriIdentifier(object, row.ppn());
            if (!added) {
                String message = "SKIP " + row.objectID() + " already has PPN " + row.ppn();
                System.out.println(message);
                return new UpdateResult(false, message);
            }

            if (dryRun) {
                String message = "DRY-RUN " + row.objectID() + " add PPN " + row.ppn();
                System.out.println(message);
                return new UpdateResult(true, message);
            }

            restService.updateObject(repository, token, row.objectID(), object);
            String message = "UPDATED " + row.objectID() + " add PPN " + row.ppn();
            System.out.println(message);
            return new UpdateResult(true, message);
        } catch (IOException | RuntimeException e) {
            throw new RuntimeException("FAILED " + row.objectID() + " PPN " + row.ppn() + ": " + e.getMessage(), e);
        }
    }

    private List<PPNUpdateRow> readRows(Path csvFile) {
        List<String> lines;
        try {
            lines = Files.readAllLines(csvFile, StandardCharsets.ISO_8859_1);
        } catch (IOException e) {
            throw new RuntimeException("Could not read CSV file " + csvFile, e);
        }

        List<PPNUpdateRow> rows = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            int lineNumber = i + 1;
            if (line.isBlank()) {
                continue;
            }

            List<String> columns = parseSemicolonCsvLine(line);
            if (columns.size() < 4) {
                throw new IllegalArgumentException("CSV line " + lineNumber + " has fewer than 4 columns");
            }

            String recordUrl = columns.get(2).trim();
            String ppn = columns.get(3).trim();
            String objectID = extractObjectID(recordUrl)
                .orElseThrow(() -> new IllegalArgumentException(
                    "CSV line " + lineNumber + " has no receive object ID in " + recordUrl));
            if (ppn.isBlank()) {
                throw new IllegalArgumentException("CSV line " + lineNumber + " has no PPN");
            }

            rows.add(new PPNUpdateRow(objectID, ppn));
        }
        return rows;
    }

    private Optional<String> extractObjectID(String recordUrl) {
        Matcher matcher = RECEIVE_ID_PATTERN.matcher(recordUrl);
        if (!matcher.find()) {
            return Optional.empty();
        }
        return Optional.of(matcher.group(1));
    }

    private List<String> parseSemicolonCsvLine(String line) {
        List<String> columns = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append(ch);
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ';' && !inQuotes) {
                columns.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }

        columns.add(current.toString());
        return columns;
    }

    private record PPNUpdateRow(String objectID, String ppn) {
    }

    private record UpdateResult(boolean changed, String message) {
    }
}
