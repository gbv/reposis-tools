package de.vzg.reposis.tools.mycore;

import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.Namespace;
import org.jdom2.filter.Filters;
import org.jdom2.xpath.XPathExpression;
import org.jdom2.xpath.XPathFactory;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class MyCoReObjectRelationService {

    private static final Namespace MODS =
            Namespace.getNamespace("mods", "http://www.loc.gov/mods/v3");

    private static final Namespace XLINK =
            Namespace.getNamespace("xlink", "http://www.w3.org/1999/xlink");

    private final XPathExpression<Element> topIdentifierXP;
    private final XPathExpression<Element> relatedIdentifierXP;
    private final XPathExpression<Element> relatedWithoutLinkXP;

    public MyCoReObjectRelationService() {
        XPathFactory xp = XPathFactory.instance();

        topIdentifierXP = xp.compile(
                "//mods:mods/mods:identifier",
                Filters.element(), null, MODS);

        relatedIdentifierXP = xp.compile(
                "//mods:relatedItem//mods:identifier",
                Filters.element(), null, MODS);

        relatedWithoutLinkXP = xp.compile(
                "//mods:relatedItem[not(@xlink:href)]//mods:identifier",
                Filters.element(), null, MODS, XLINK);
    }

    public SeriesRelations findRelations(
            Map<String, Document> objects,
            Collection<String> rawIdentifiers
    ) {
        List<String> identifiers = rawIdentifiers.stream()
                .map(MyCoReObjectRelationService::normalizeIdentifier)
                .toList();

        Map<String, String> parents = new HashMap<>();
        Map<String, List<String>> children = new HashMap<>();

        for (var entry : objects.entrySet()) {
            String objectId = entry.getKey();
            Document doc = entry.getValue();

            List<String> topIds = topIdentifierXP.evaluate(doc).stream()
                    .map(Element::getTextTrim)
                    .toList();

            List<String> relatedIds = relatedIdentifierXP.evaluate(doc).stream()
                    .map(Element::getTextTrim)
                    .toList();

            for (String val : identifiers) {
                if (topIds.contains(val) && !relatedIds.contains(val)) {
                    parents.put(val, objectId);
                }
            }

            for (Element e : relatedWithoutLinkXP.evaluate(doc)) {
                String relVal = e.getTextTrim();
                if (identifiers.contains(relVal)) {
                    children.computeIfAbsent(relVal, k -> new ArrayList<>())
                            .add(objectId);
                }
            }
        }

        return new SeriesRelations(parents, children);
    }

    public static String normalizeIdentifier(String value) {
        int idx = value.indexOf(':');
        return idx >= 0 ? value.substring(idx + 1) : value;
    }

    public record SeriesRelations(
            Map<String, String> parents,
            Map<String, List<String>> children
    ) {}
}
