<?xml version="1.0"?>
<xsl:stylesheet version="3.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
                xmlns:p="info:srw/schema/5/picaXML-v1.0"
                xmlns:mods="http://www.loc.gov/mods/v3"
                xmlns:xlink="http://www.w3.org/1999/xlink"
                exclude-result-prefixes="p"
                expand-text="yes">

  <!-- ===================================================== -->
  <!-- TEMPLATE: MODS NOTES + CLASSIFICATIONS              -->
  <!-- ===================================================== -->
  <xsl:template name="modsNotes">
    <xsl:param name="record" select="."/>
    <xsl:variable name="text" select="normalize-space(.)"/>
    <!-- 037A: Gutachter vs. Content + Classification -->
    <xsl:for-each select="$record/p:datafield[@tag='037A']/p:subfield[@code='a']">
      <!-- Notes -->
      <xsl:choose>
        <xsl:when test="starts-with(., 'GutachterInnen:')">
          <mods:note type="referee">
            <xsl:value-of select="substring-after(., 'GutachterInnen: ')"/>
          </mods:note>
        </xsl:when>

        <xsl:when test="
    not(contains($text, 'Critical and Historical Studies')
        or contains($text, 'Texts, Translations and Adaptations')
        or contains($text, 'Unpublished Doctoral Dissertations')
        )">
          <mods:note type="content" xlink:type="simple">
            <xsl:value-of select="normalize-space(.)"/>
          </mods:note>
        </xsl:when>
      </xsl:choose>

      <!-- artus parts -->
      <xsl:choose>
        <xsl:when test="contains(., 'Texts, Translations and Adaptations')">
          <mods:classification
            authorityURI="https://arthurianbibliography.info/classifications/artus_parts"
            displayLabel="artus_parts"
            valueURI="https://arthurianbibliography.info/classifications/artus_parts#TTA"/>
        </xsl:when>
        <xsl:when test="contains(., 'Critical and Historical Studies')">
          <mods:classification
            authorityURI="https://arthurianbibliography.info/classifications/artus_parts"
            displayLabel="artus_parts"
            valueURI="https://arthurianbibliography.info/classifications/artus_parts#CHS"/>
        </xsl:when>
      </xsl:choose>
    </xsl:for-each>

  </xsl:template>

</xsl:stylesheet>
