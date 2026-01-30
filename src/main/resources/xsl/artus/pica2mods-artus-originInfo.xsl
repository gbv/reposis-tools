<xsl:stylesheet version="3.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
                xmlns:p="info:srw/schema/5/picaXML-v1.0"
                xmlns:mods="http://www.loc.gov/mods/v3"
                exclude-result-prefixes="p">


  <xsl:import href="default/pica2mods-default-originInfo.xsl"/>
  <!-- Überschreibe und passe an pica2mods template-->
  <xsl:template name="modsOriginInfo">
    <xsl:param name="record" select="."/>


    <mods:originInfo>
      <!-- Prüfen auf 'University' in 033A $n -->
      <xsl:choose>
        <xsl:when test="$record/p:datafield[@tag='033A']/p:subfield[@code='n'][contains
        ($record/p:datafield[@tag='033A']/p:subfield[@code='n'], 'University')
        or contains($record/p:datafield[@tag='033A']/p:subfield[@code='n'], 'Université')
        or contains($record/p:datafield[@tag='033A']/p:subfield[@code='n'], 'Universidad')
        or contains($record/p:datafield[@tag='033A']/p:subfield[@code='n'], 'College')
        or contains($record/p:datafield[@tag='033A']/p:subfield[@code='n'], 'Universität')
        or contains($record/p:datafield[@tag='033A']/p:subfield[@code='n'], 'Graduate Institute')
        and not(contains($record/p:datafield[@tag='033A']/p:subfield[@code='n'], 'Press'))]">
          <xsl:attribute name="eventType">creation</xsl:attribute>

          <xsl:call-template name="common_date_created">
            <xsl:with-param name="datafield" select="$record/p:datafield[@tag='011@']"/>
          </xsl:call-template>
        </xsl:when>
        <xsl:otherwise>
          <!-- Originalverhalten aus pica2mods-->
          <xsl:choose>
            <xsl:when test="$record/p:datafield[@tag='033F']">
              <xsl:attribute name="eventType">production</xsl:attribute>
              <xsl:call-template name="common_date_created">
                <xsl:with-param name="datafield" select="$record/p:datafield[@tag='011@']"/>
              </xsl:call-template>
            </xsl:when>
            <xsl:otherwise>
              <xsl:attribute name="eventType">publication</xsl:attribute>
              <xsl:call-template name="common_date_issued">
                <xsl:with-param name="datafield" select="$record/p:datafield[@tag='011@']"/>
              </xsl:call-template>
            </xsl:otherwise>
          </xsl:choose>
        </xsl:otherwise>
      </xsl:choose>


      <xsl:for-each select="$record/p:datafield[@tag='033F' or @tag='033A']">
        <xsl:call-template name="common_publisher_name_place_with_university_place_expansion">
          <xsl:with-param name="datafield" select="."/>
        </xsl:call-template>
      </xsl:for-each>

      <xsl:call-template name="common_norm_place">
        <xsl:with-param name="record" select="$record"/>
      </xsl:call-template>

      <xsl:call-template name="common_edition">
        <xsl:with-param name="record" select="$record"/>
      </xsl:call-template>

      <xsl:call-template name="common_issuance">
        <xsl:with-param name="record" select="$record"/>
      </xsl:call-template>

    </mods:originInfo>
  </xsl:template>

</xsl:stylesheet>
