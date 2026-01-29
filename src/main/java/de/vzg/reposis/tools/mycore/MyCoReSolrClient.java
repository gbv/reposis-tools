package de.vzg.reposis.tools.mycore;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MyCoReSolrClient {

    private static final Logger log = LoggerFactory.getLogger(MyCoReSolrClient.class);

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String solrSelectUrl;
    private final String basicAuthHeader;

    /**
     * Constructor sets up Basic Auth for Solr requests.
     *
     * @param solrSelectUrl Solr select URL
     * @param solrUser      Solr username
     * @param solrPassword  Solr password
     */
    public MyCoReSolrClient(String solrSelectUrl, String solrUser, String solrPassword) {
        this.solrSelectUrl = solrSelectUrl;
        this.httpClient = HttpClient.newHttpClient();


        String auth = solrUser + ":" + solrPassword;
        this.basicAuthHeader = "Basic " + Base64.getEncoder()
                .encodeToString(auth.getBytes(StandardCharsets.UTF_8));

        log.info("Configured Solr service with Basic Auth user {}", solrUser);
    }

    /**
     * Fetches MyCoRe object IDs from Solr using identifier values.
     *
     * @param identifiers ISBN / ISSN / other identifier values
     * @return list of MyCoRe object IDs
     */
    public List<String> fetchObjectIdsByIdentifiers(Collection<String> identifiers)
            throws IOException, InterruptedException {

        if (identifiers == null || identifiers.isEmpty()) {
            return List.of();
        }

        final int MAX_CHUNK_SIZE = 20;
        List<String> allIds = new ArrayList<>();
        List<String> idList = new ArrayList<>(identifiers);
        int total = idList.size();
        int processed = 0;

        while (processed < total) {
            int end = Math.min(processed + MAX_CHUNK_SIZE, total);
            List<String> chunk = idList.subList(processed, end);
            processed = end;

            String query = buildQuery(chunk);
            String url = solrSelectUrl + "?" + query;

            log.info("Sending Solr request ({} of {} identifiers) to: {}", chunk.size(), total, url);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", basicAuthHeader)
                    .GET()
                    .build();

            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new IOException("Solr request failed with HTTP " + response.statusCode());
            }

            List<String> ids = parseIds(response.body());
            allIds.addAll(ids);
        }

        log.info("Total objects retrieved from Solr: {}", allIds.size());
        return allIds;
    }

    /**
     * Builds Solr query string.
     */
    private String buildQuery(Collection<String> identifiers) {
        String joinedValues = identifiers.stream()
                .map(MyCoReSolrClient::normalizeIdentifier)
                .map(v -> "\"" + v + "\"")
                .collect(Collectors.joining(" OR "));

        String solrQuery =
                "(mods.identifier:(" + joinedValues + ")) OR " +
                        "(mods.identifier.host:(" + joinedValues + "))";

        return "q=" + url(solrQuery)
                + "&rows=5000"
                + "&fl=id"
                + "&wt=json";
    }

    /**
     * Removes identifier prefixes like "isbn:", "issn:", etc.
     */
    private static String normalizeIdentifier(String value) {
        int idx = value.indexOf(':');
        return idx > -1 ? value.substring(idx + 1) : value;
    }

    /**
     * Parses Solr JSON response and extracts object IDs.
     */
    private List<String> parseIds(String json) throws IOException {
        JsonNode root = objectMapper.readTree(json);
        JsonNode docs = root.path("response").path("docs");

        List<String> ids = new ArrayList<>();
        for (JsonNode doc : docs) {
            if (doc.has("id")) {
                ids.add(doc.get("id").asText());
            }
        }

        log.info("Solr returned {} object IDs", ids.size());
        return ids;
    }

    private static String url(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
