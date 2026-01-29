package de.vzg.reposis.tools.mycore;
import java.util.ArrayList;
import java.util.List;

/**
 * Builds an XSLT stylesheet for creating bidirectional parent–child
 * relationships between two MyCoRe objects.
 * <p>
 * The generated stylesheet contains a set of XSLT templates that:
 * <ul>
 *   <li>Preserve the original XML structure using an identity template</li>
 *   <li>Add a {@code <children>} element to the parent object's structure</li>
 *   <li>Add a {@code <parents>} element to the child object's structure</li>
 *   <li>Resolve a {@code mods:relatedItem} element in the child object and
 *       attach an {@code xlink:href} pointing to the parent object</li>
 * </ul>
 * </p>
 * <p>
 * For each parent–child relationship, three XSLT templates are created:
 * one for the parent structure, one for the child structure, and one for
 * linking the related MODS item.
 * </p>
 * <p>
 * The resulting XSLT document is complete and can be used directly to
 * transform MyCoRe object XML files.
 * </p>
 *
 * At the moment this class supports xpath and value for mods:identifier.
 */


public class MyCoReRelationshipXsltBuilder {

    private static final String XSL_NS = "http://www.w3.org/1999/XSL/Transform";
    private static final String XLINK_NS = "http://www.w3.org/1999/xlink";
    private static final String MODS_NS = "http://www.loc.gov/mods/v3";

    private final List<String> templates = new ArrayList<>();

    public void addIdentityTemplate() {
        templates.add("""
            <xsl:template match="@*|node()">
              <xsl:copy>
                <xsl:apply-templates select="@*|node()"/>
              </xsl:copy>
            </xsl:template>
            """);
    }

    public void addParentChildLink(
            String parentId,
            String childId,
            String identifierValue,
            String identifierXPath
    ) {
        String escapedValue = identifierValue.replace("'", "&apos;");


        templates.add("""
            <xsl:template match="mycoreobject[@ID='%s']/structure">
              <xsl:copy>
                <xsl:apply-templates select="@*|node()"/>
                <children class="MCRMetaLinkID" inherited="0">
                  <child inherited="0"
                         xlink:type="locator"
                         xlink:href="%s"/>
                </children>
              </xsl:copy>
            </xsl:template>
            """.formatted(parentId, childId, childId));


        templates.add("""
            <xsl:template match="mycoreobject[@ID='%s']/structure">
              <xsl:copy>
                <xsl:apply-templates select="@*|node()"/>
                <parents class="MCRMetaLinkID" inherited="0">
                  <parent inherited="0"
                          xlink:type="locator"
                          xlink:href="%s"/>
                </parents>
              </xsl:copy>
            </xsl:template>
            """.formatted(childId, parentId));


        templates.add("""
            <xsl:template
                match="mods:relatedItem[%s='%s']
                       [ancestor::mycoreobject[@ID='%s']]">
              <xsl:copy>
                <xsl:copy-of select="@*"/>
                <xsl:attribute name="xlink:href">%s</xsl:attribute>
                <xsl:attribute name="xlink:type">simple</xsl:attribute>
                <xsl:apply-templates select="node()"/>
              </xsl:copy>
            </xsl:template>
            """.formatted(identifierXPath, escapedValue, childId, parentId));
    }

    public String build() {
        return """
            <?xml version="1.0" encoding="UTF-8"?>
            <xsl:stylesheet version="1.0"
                xmlns:xsl="%s"
                xmlns:xlink="%s"
                xmlns:mods="%s"
                exclude-result-prefixes="mods xlink">

            %s
            </xsl:stylesheet>
            """.formatted(
                XSL_NS,
                XLINK_NS,
                MODS_NS,
                String.join("\n", templates)
        );
    }

    public int getTemplateCount() {
        return templates.size();
    }
}

