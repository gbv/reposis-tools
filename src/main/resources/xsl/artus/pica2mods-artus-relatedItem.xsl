<?xml version="1.0"?>
<xsl:stylesheet version="3.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
                xmlns:pica2mods="http://www.mycore.org/pica2mods/xsl/functions"
                xmlns:p="info:srw/schema/5/picaXML-v1.0"
                xmlns:mods="http://www.loc.gov/mods/v3"
                xmlns:xlink="http://www.w3.org/1999/xlink"
                exclude-result-prefixes="mods pica2mods p xlink">

    <xsl:param name="MCR.PICA2MODS.DATABASE" select="'k10plus'" />

  <xsl:template name="modsRelatedItem">
    <xsl:for-each
      select="p:datafield[@tag='039B']
              [p:subfield[@code='t']
               and not(matches(normalize-space(p:subfield[@code='t']),'^(-&gt;|->$)$'))]">
      <xsl:variable name="rtype"
                    select="
          if (p:subfield[@code='i'][contains(., 'Rezension von')]) then 'reviewOf'
          else if (p:subfield[@code='i'][contains(., 'Enthalten in')]) then 'host'
          else 'references'
        "/>
      <mods:relatedItem type="{$rtype}">
        <mods:titleInfo>
          <mods:title>
            <xsl:value-of
              select="normalize-space((p:subfield[@code='t'][1],
                                        p:subfield[@code='i'][1])[1])"/>
          </mods:title>
        </mods:titleInfo>

        <xsl:call-template name="addOriginInfo">
          <xsl:with-param name="df" select="."/>
        </xsl:call-template>

        <xsl:call-template name="addRelatedIdentifiers">
          <xsl:with-param name="df" select="."/>
        </xsl:call-template>

      </mods:relatedItem>
    </xsl:for-each>

    <xsl:for-each select="p:datafield[@tag='036E'][p:subfield[@code='a']]">
      <mods:relatedItem type="series">
        <mods:titleInfo>
          <mods:title>
            <xsl:value-of select="normalize-space(p:subfield[@code='a'][1])"/>
          </mods:title>
        </mods:titleInfo>

        <xsl:if test="p:subfield[@code='l']">
          <mods:part>
            <mods:detail type="volume">
              <mods:number>
                <xsl:value-of select="normalize-space(p:subfield[@code='l'][1])"/>
              </mods:number>
            </mods:detail>
          </mods:part>
        </xsl:if>
      </mods:relatedItem>
    </xsl:for-each>

  </xsl:template>


  <xsl:template name="addOriginInfo">
    <xsl:param name="df"/>

    <xsl:if test="$df/p:subfield[@code=('d','e','f')]">
      <mods:originInfo>

        <xsl:if test="$df/p:subfield[@code='d']">
          <mods:place>
            <mods:placeTerm type="text">
              <xsl:value-of select="normalize-space($df/p:subfield[@code='d'][1])"/>
            </mods:placeTerm>
          </mods:place>
        </xsl:if>

        <xsl:if test="$df/p:subfield[@code='e']">
          <mods:publisher>
            <xsl:value-of select="normalize-space($df/p:subfield[@code='e'][1])"/>
          </mods:publisher>
        </xsl:if>

        <xsl:if test="$df/p:subfield[@code='f']">
          <mods:dateIssued>
            <xsl:value-of select="normalize-space($df/p:subfield[@code='f'][1])"/>
          </mods:dateIssued>
        </xsl:if>

      </mods:originInfo>
    </xsl:if>
  </xsl:template>

  <!-- ========================================================= -->
  <!-- Identifier für relatedItem                                -->
  <!-- ========================================================= -->
  <xsl:template name="addRelatedIdentifiers">
    <xsl:param name="df"/>

    <xsl:for-each
      select="$df/p:subfield[@code='C']
              [following-sibling::p:subfield[@code='6']]">
      <mods:identifier type="{lower-case(normalize-space(.))}">
        <xsl:value-of
          select="normalize-space(following-sibling::p:subfield[@code='6'][1])"/>
      </mods:identifier>
    </xsl:for-each>

    <xsl:for-each select="$df/p:subfield[@code='9']">
      <mods:identifier type="ppn">
        <xsl:value-of select="normalize-space(.)"/>
      </mods:identifier>
    </xsl:for-each>

    <xsl:for-each select="$df/p:subfield[@code='2']">
      <mods:identifier type="isbn">
        <xsl:value-of select="normalize-space(.)"/>
      </mods:identifier>
    </xsl:for-each>
  </xsl:template>


</xsl:stylesheet>
