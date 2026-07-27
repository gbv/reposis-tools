<?xml version="1.0"?>
<xsl:stylesheet version="3.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
                xmlns:pica2mods="http://www.mycore.org/pica2mods/xsl/functions"
                xmlns:p="info:srw/schema/5/picaXML-v1.0"
                xmlns:mods="http://www.loc.gov/mods/v3"
                xmlns:xlink="http://www.w3.org/1999/xlink"
                exclude-result-prefixes="mods pica2mods p xlink"
                expand-text="yes">


    <xsl:param name="MCR.PICA2MODS.DATABASE" select="'k10plus'" />



    <xsl:template name="modsGenre">
      <xsl:variable name="code" select="normalize-space(./p:datafield[@tag='002@']/p:subfield[@code='0'])"/>

      <xsl:variable name="genreID">
        <xsl:choose>

          <!--  Dissertation -->
          <xsl:when test="$code = 'Aau' and
                    ./p:datafield[@tag='037A']/p:subfield[@code='a' and
                    contains(., 'Unpublished Doctoral Dissertations /Higher Degree Theses')]">
            <xsl:text>dissertation</xsl:text>
          </xsl:when>

          <!--  Monographien  -->
          <xsl:when test="
        starts-with($code,'Aa') or
        starts-with($code,'Oa') or
        starts-with($code,'Af') or
        starts-with($code,'AF') or
        starts-with($code,'Of') or
        starts-with($code,'OF') or
        starts-with($code,'Ac') or
        starts-with($code,'Oc')
    ">
            <xsl:text>monograph</xsl:text>
          </xsl:when>

          <!-- Zeitschriften -->
          <xsl:when test="starts-with($code,'Ab') or starts-with($code,'Ob')">
            <xsl:text>journal</xsl:text>
          </xsl:when>

          <!-- Serien -->
          <xsl:when test="starts-with($code,'Ad')">
            <xsl:text>series</xsl:text>
          </xsl:when>

          <!-- article  -->
          <xsl:when test="$code = 'Asu'">
            <xsl:text>article</xsl:text>
          </xsl:when>

          <xsl:otherwise>
            <xsl:message>
              WARNING: no genre found for <xsl:value-of select="$code"/>
            </xsl:message>
          </xsl:otherwise>
        </xsl:choose>
      </xsl:variable>

      <xsl:if test="string-length($genreID) &gt; 0">
            <mods:genre type="intern"
                        authorityURI="http://www.mycore.org/classifications/mir_genres"
                        valueURI="http://www.mycore.org/classifications/mir_genres#{$genreID}"/>
        </xsl:if>


    </xsl:template>


</xsl:stylesheet>
