package de.vzg.reposis.tools.mycore;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;

import org.apache.commons.codec.digest.DigestUtils;
import org.apache.hc.client5.http.auth.AuthScope;
import org.apache.hc.client5.http.auth.BasicUserPrincipal;
import org.apache.hc.client5.http.auth.UsernamePasswordCredentials;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.entity.mime.MultipartEntityBuilder;
import org.apache.hc.client5.http.impl.auth.BasicCredentialsProvider;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.core5.http.HttpResponse;
import org.apache.logging.log4j.LogManager;
import org.jdom2.Document;
import org.jdom2.input.SAXBuilder;
import org.jdom2.output.Format;
import org.jdom2.output.XMLOutputter;

import com.google.gson.Gson;


public class MyCoReRestClient {

    private final String OBJECT_API_PATH;
    private final String AUTH_API_PATH;

    public static final String USER_AGENT = "reposis-tools/1.0";

    protected MyCoReRestClient(String version) {
        if ("v1".equalsIgnoreCase(version)) {
            this.OBJECT_API_PATH = "api/v1/objects";
            this.AUTH_API_PATH = "api/v1/auth/login";
        } else {
            this.OBJECT_API_PATH = "api/v2/objects";
            this.AUTH_API_PATH = "api/v2/auth/login";
        }
    }

    public String appendSlashIfNotPresent(String urlToInstance) {
        if (!urlToInstance.endsWith("/")) {
            urlToInstance += "/";
        }
        return urlToInstance;
    }

    public AuthApiResponse login(String repo, String userName, String password)
        throws IOException, URISyntaxException {
        final String uriString = appendSlashIfNotPresent(repo) + AUTH_API_PATH;
        URI uri = new URI(uriString);

        final BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();
        final UsernamePasswordCredentials credentials = new UsernamePasswordCredentials(
            new BasicUserPrincipal(userName),
            password.toCharArray());
        credentialsProvider.setCredentials(new AuthScope(uri.getHost(), uri.getPort()), credentials);

        final HttpClient httpClient = HttpClientBuilder.create()
            .setDefaultCredentialsProvider(credentialsProvider)
            .build();

        final HttpGet get = new HttpGet(uri);
        get.setHeader("User-Agent", USER_AGENT);
        return httpClient.execute(get, (resp) -> {
            try (final InputStream is = resp.getEntity().getContent();
                final InputStreamReader isr = new InputStreamReader(is, StandardCharsets.UTF_8)) {
                final Gson gson = new Gson();
                return gson.fromJson(isr, AuthApiResponse.class);
            }
        });
    }

    public String createObject(String repo, String auth, Document object) throws IOException {
        final String uriString = appendSlashIfNotPresent(repo) + OBJECT_API_PATH;
        final HttpClient httpClient = HttpClientBuilder.create().build();
        final HttpPost post = new HttpPost(uriString);
        post.setHeader("User-Agent", USER_AGENT);
        post.setHeader("Authorization", auth);
        final String entity = new XMLOutputter(Format.getPrettyFormat()).outputString(object);

        post.setEntity(MultipartEntityBuilder.create()
            .addBinaryBody("file", new ByteArrayInputStream(entity.getBytes(StandardCharsets.UTF_8)))
            .build());

        final HttpResponse execute = httpClient.execute(post);

        if (execute.getCode() == 201) {
            final String location = execute.getFirstHeader("Location").getValue();
            return location.substring(location.lastIndexOf("/") + 1);
        }

        throw new IOException("Error while ingesting MCRObject. " + execute.getCode() + " - "
            + execute.getReasonPhrase());
    }

    public String getLoginToken(String repository, String username, String password)
        throws IOException, URISyntaxException {
        final AuthApiResponse authApiResponse = login(repository, username, password);
        return authApiResponse.getToken_type() + " " + authApiResponse.getAccess_token();
    }

    public String createDerivate(String repo, String auth, String parentObjectID)
        throws IOException {
        final String uriString =
            appendSlashIfNotPresent(repo) + OBJECT_API_PATH + "/" + parentObjectID + "/derivates";
        LogManager.getLogger().info("Sending derivate to {}", uriString);
        final HttpClient httpClient = HttpClientBuilder.create().build();
        final HttpPost post = new HttpPost(uriString);
        post.setHeader("Authorization", auth);
        post.setHeader("User-Agent", USER_AGENT);

        final MultipartEntityBuilder formDataBuilder = MultipartEntityBuilder.create()
            .addTextBody("label", "data object from " + parentObjectID)
            .addTextBody("classifications", "derivate_types:content");
        post.setEntity(formDataBuilder.build());

        final HttpResponse execute = httpClient.execute(post);

        if (execute.getCode() == 201) {
            final String location = execute.getFirstHeader("Location").getValue();

            return location.substring(location.lastIndexOf("/") + 1);
        }

        throw new IOException(
            "Error while ingesting MCRDerivate. " + execute.getCode() + " - " + execute
                .getReasonPhrase());
    }

    public void uploadFile(String repo, String auth, String derivate, String parentObjectID,
        byte[] pdf,
        String fileName) throws IOException {
        final String uriString =
            appendSlashIfNotPresent(repo) + OBJECT_API_PATH + "/" + parentObjectID + "/derivates/"
                + derivate + "/contents";
        final HttpClient httpClient = HttpClientBuilder.create().build();
        final HttpPost post = new HttpPost(uriString);
        post.setHeader("User-Agent", USER_AGENT);
        post.setHeader("Authorization", auth);
        LogManager.getLogger().info("Sending file to {}", uriString);

        String md5 = DigestUtils
            .md5Hex(pdf).toUpperCase();

        final MultipartEntityBuilder formDataBuilder = MultipartEntityBuilder.create()
            .addBinaryBody("file", pdf)
            .addTextBody("path", "/" + fileName)
            .addTextBody("maindoc", "true")
            .addTextBody("unzip", "false")
            .addTextBody("size", String.valueOf(pdf.length))
            .addTextBody("md5", md5);

        post.setEntity(formDataBuilder.build());

        final HttpResponse execute = httpClient.execute(post);

        if (execute.getCode() == 201) {
            return;
        }
        throw new IOException(
            "Error while ingesting File. " + execute.getCode() + " - " + execute
                .getReasonPhrase());
    }


    public Document getObject(String repo, String auth, String objectId)
            throws IOException, URISyntaxException {

        String uriString = appendSlashIfNotPresent(repo)
                + "api/v2/objects/" + objectId;

        HttpClient httpClient = HttpClientBuilder.create().build();
        HttpGet get = new HttpGet(new URI(uriString));
        get.setHeader("User-Agent", USER_AGENT);
        get.setHeader("Authorization", auth);

        return httpClient.execute(get, response -> {
            int status = response.getCode();
            if (status != 200) {
                throw new IOException("GET object failed: HTTP " + status);
            }
            try (InputStream is = response.getEntity().getContent()) {
                return new SAXBuilder().build(is);
            } catch (Exception e) {
                throw new IOException("Failed to parse XML for " + objectId, e);
            }
        });
    }

}
