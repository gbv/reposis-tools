<?xml version="1.0"?>
<xsl:stylesheet version="3.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
                xmlns:pica2mods="http://www.mycore.org/pica2mods/xsl/functions"
                xmlns:p="info:srw/schema/5/picaXML-v1.0"
                xmlns:mods="http://www.loc.gov/mods/v3"
                xmlns:xlink="http://www.w3.org/1999/xlink"
                xmlns:temp="urn:temp-linking"
                exclude-result-prefixes="mods pica2mods p xlink temp">

  <xsl:template name="misc">
    <xsl:param name="record" select="."/>


    <!-- Schlagwort / subject aus 044L -->
    <xsl:for-each select="$record/p:datafield[@tag='044L']/p:subfield[@code='a']">
      <mods:subject xlink:type="simple">
        <mods:topic>
          <xsl:value-of select="normalize-space(.)"/>
        </mods:topic>
      </mods:subject>
    </xsl:for-each>

    <!-- weiteres subject aus 044N -->
    <xsl:for-each select="$record/p:datafield[@tag='044N']/p:subfield[@code='a']">
      <mods:subject xlink:type="simple">
        <mods:topic>
          <xsl:value-of select="normalize-space(.)"/>
        </mods:topic>
      </mods:subject>
    </xsl:for-each>

  </xsl:template>

</xsl:stylesheet>
