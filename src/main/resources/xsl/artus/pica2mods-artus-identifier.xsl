<?xml version="1.0"?>
<xsl:stylesheet version="3.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
                xmlns:pica2mods="http://www.mycore.org/pica2mods/xsl/functions"
                xmlns:p="info:srw/schema/5/picaXML-v1.0"
                xmlns:mods="http://www.loc.gov/mods/v3"
                xmlns:xlink="http://www.w3.org/1999/xlink"
                xmlns:temp="urn:temp-linking"
                exclude-result-prefixes="mods pica2mods p xlink temp">

  <!-- ========================================================= -->
  <!-- Identifier: DOI / URL                                   -->
  <!-- ========================================================= -->
  <xsl:template name="artus-modsIdentifier">
    <xsl:param name="record" as="element(p:record)" select="."/>

    <!-- 1. Alle URLs übernehmen -->
    <xsl:for-each select="$record/p:datafield[@tag='017D']/p:subfield[@code='u']">
      <mods:location>
        <mods:url>
          <xsl:value-of select="normalize-space(.)"/>
        </mods:url>
      </mods:location>
    </xsl:for-each>

    <!-- 2. DOI übernehmen, nur eindeutige -->
    <xsl:for-each select="distinct-values($record/p:datafield[@tag='004W']/p:subfield[@code='0']/normalize-space(.))">
      <mods:identifier type="doi">
        <xsl:value-of select="."/>
      </mods:identifier>
    </xsl:for-each>
  </xsl:template>

</xsl:stylesheet>
