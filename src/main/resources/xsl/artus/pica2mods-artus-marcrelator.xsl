<xsl:stylesheet version="3.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
                xmlns:p="info:srw/schema/5/picaXML-v1.0"
                xmlns:mods="http://www.loc.gov/mods/v3"
                exclude-result-prefixes="p">

  <!-- Pica Template wird überschrieben -->
  <xsl:template name="COMMON_PersonalName_ROLES">
    <xsl:param name="datafield"/>

    <xsl:choose>


      <xsl:when test="$datafield/p:subfield[@code='4']">
        <xsl:for-each select="$datafield/p:subfield[@code='4']">
          <mods:role>


            <xsl:if test="preceding-sibling::p:subfield[@code='B']">
              <mods:roleTerm type="text" authority="GBV">
                <xsl:value-of
                  select="preceding-sibling::p:subfield[@code='B'][1]"/>
              </mods:roleTerm>
            </xsl:if>

            <!-- Code-Rolle (HIER Mapping angepasst) -->
            <mods:roleTerm type="code" authority="marcrelator">
              <xsl:choose>
                <xsl:when test="normalize-space(.) = 'com'">mdc</xsl:when>
                <xsl:when test="normalize-space(.) = 'aui'">aut</xsl:when>
                <xsl:when test="normalize-space(.) = 'waw'">aut</xsl:when>


                <xsl:otherwise>
                  <xsl:value-of select="normalize-space(.)"/>
                </xsl:otherwise>
              </xsl:choose>
            </mods:roleTerm>

          </mods:role>
        </xsl:for-each>
      </xsl:when>


      <xsl:when test="$datafield/p:subfield[@code='B']">
        <mods:role>
          <mods:roleTerm type="code" authority="marcrelator">
            <xsl:choose>
              <xsl:when test="$datafield/p:subfield[@code='B']='Bearb.'">ctb</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='Begr.'">org</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='Hrsg.'">edt</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='Ill.'">ill</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='Komp.'">cmp</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='Mitarb.'">ctb</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='Red.'">red</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='Adressat'">rcp</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='angebl. Hrsg.'">edt</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='mutmaßl. Hrsg.'">edt</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='Komm.'">ann</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='Stecher'">egr</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='angebl. Übers.'">trl</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='mutmaßl. Übers.'">trl</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='angebl. Verf.'">dub</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='mutmaßl. Verf.'">dub</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='Verstorb.'">oth</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='Zeichner'">drm</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='Präses'">pra</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='Resp.'">rsp</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='Widmungsempfänger'">dto</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='Zensor'">cns</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='Beiträger'">ctb</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='Beiträger k.'">ctb</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='Beiträger m.'">ctb</xsl:when>
              <xsl:when test="$datafield/p:subfield[@code='B']='Interpr.'">prf</xsl:when>
              <xsl:otherwise>oth</xsl:otherwise>
            </xsl:choose>
          </mods:roleTerm>

          <mods:roleTerm type="text" authority="GBV">
            <xsl:value-of select="$datafield/p:subfield[@code='B']"/>
          </mods:roleTerm>
        </mods:role>
      </xsl:when>




      <xsl:when test="@tag='028A' or @tag='028B'">
        <mods:role>
          <mods:roleTerm type="code" authority="marcrelator">aut</mods:roleTerm>
          <mods:roleTerm type="text" authority="GBV">Verfasser</mods:roleTerm>
        </mods:role>
      </xsl:when>

      <xsl:when test="@tag='033J'">
        <mods:role>
          <mods:roleTerm type="text" authority="GBV">DruckerIn</mods:roleTerm>
          <mods:roleTerm type="code" authority="marcrelator">prt</mods:roleTerm>
        </mods:role>
      </xsl:when>

      <xsl:otherwise>
        <mods:role>
          <mods:roleTerm type="code" authority="marcrelator">oth</mods:roleTerm>
        </mods:role>
      </xsl:otherwise>

    </xsl:choose>
  </xsl:template>

</xsl:stylesheet>
