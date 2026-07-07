package de.vzg.reposis.tools.mycore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringReader;

import org.jdom2.Document;
import org.jdom2.input.SAXBuilder;
import org.junit.jupiter.api.Test;

class MyCoReObjectServiceTest {

    private static Document parseXml(String xml) throws Exception {
        SAXBuilder builder = new SAXBuilder();
        return builder.build(new StringReader(xml));
    }

    @Test
    void getParent() throws Exception {
        String xml = """
                <mycoreobject xmlns:xlink="http://www.w3.org/1999/xlink">
                  <structure>
                    <parents>
                      <parent xlink:href="parentId"/>
                    </parents>
                  </structure>
                </mycoreobject>
            """;
        Document doc = parseXml(xml);
        MyCoReObjectService service = new MyCoReObjectService();
        assertEquals("parentId", service.getParent(doc));

        // Kein parent vorhanden
        String xmlNoParent = """
                <mycoreobject xmlns:xlink="http://www.w3.org/1999/xlink">
                  <structure>
                    <parents>
                    </parents>
                  </structure>
                </mycoreobject>
            """;
        Document docNoParent = parseXml(xmlNoParent);
        assertNull(service.getParent(docNoParent));
    }

    @Test
    void setParent() throws Exception {
        MyCoReObjectService service = new MyCoReObjectService();

        // Fall 1: parent existiert
        String xml1 = """
                <mycoreobject xmlns:xlink="http://www.w3.org/1999/xlink">
                  <structure>
                    <parents>
                      <parent xlink:href="oldParent"/>
                    </parents>
                  </structure>
                </mycoreobject>
            """;
        Document doc1 = parseXml(xml1);
        service.setParent(doc1, "newParent");
        assertEquals("newParent", service.getParent(doc1));

        // Fall 2: parents existiert, aber kein parent
        String xml2 = """
                <mycoreobject xmlns:xlink="http://www.w3.org/1999/xlink">
                  <structure>
                    <parents>
                    </parents>
                  </structure>
                </mycoreobject>
            """;
        Document doc2 = parseXml(xml2);
        service.setParent(doc2, "parent2");
        assertEquals("parent2", service.getParent(doc2));

        // Fall 3: structure existiert, aber kein parents
        String xml3 = """
                <mycoreobject xmlns:xlink="http://www.w3.org/1999/xlink">
                  <structure>
                  </structure>
                </mycoreobject>
            """;
        Document doc3 = parseXml(xml3);
        service.setParent(doc3, "parent3");
        assertEquals("parent3", service.getParent(doc3));

        // Fall 4: structure existiert nicht
        String xml4 = """
                <mycoreobject xmlns:xlink="http://www.w3.org/1999/xlink">
                </mycoreobject>
            """;
        Document doc4 = parseXml(xml4);
        service.setParent(doc4, "parent4");
        assertEquals("parent4", service.getParent(doc4));
    }

    @Test
    void addPPNUriIdentifier() throws Exception {
        MyCoReObjectService service = new MyCoReObjectService();
        String xml = """
                <mycoreobject>
                  <metadata>
                    <def.modsContainer>
                      <modsContainer>
                        <mods:mods xmlns:mods="http://www.loc.gov/mods/v3">
                          <mods:titleInfo>
                            <mods:title>Test</mods:title>
                          </mods:titleInfo>
                        </mods:mods>
                      </modsContainer>
                    </def.modsContainer>
                  </metadata>
                </mycoreobject>
            """;

        Document doc = parseXml(xml);
        assertTrue(service.addPPNUriIdentifier(doc, "1970664444"));
        assertFalse(service.addPPNUriIdentifier(doc, "1970664444"));

        String expected = "http://uri.gbv.de/document/gvk:ppn:1970664444";
        assertEquals(expected, doc.getRootElement()
            .getChild("metadata")
            .getChild("def.modsContainer")
            .getChild("modsContainer")
            .getChild("mods", MyCoReObjectService.MODS_NAMESPACE)
            .getChildTextTrim("identifier", MyCoReObjectService.MODS_NAMESPACE));
    }
}
