<?xml version="1.0"?>
<xsl:stylesheet version="3.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
                xmlns:p="info:srw/schema/5/picaXML-v1.0"
                xmlns:mods="http://www.loc.gov/mods/v3"
                xmlns:xlink="http://www.w3.org/1999/xlink"
                xmlns:zs="http://www.loc.gov/zing/srw/"
                exclude-result-prefixes="xsl p xlink zs"
                expand-text="yes">

  <xsl:mode on-no-match="shallow-copy"/>

  <!-- ===================================================== -->
  <!-- IMPORTS                                              -->
  <!-- ===================================================== -->
  <xsl:import href="default/pica2mods-default-titleInfo.xsl"/>
  <xsl:import href="default/pica2mods-default-name.xsl"/>
  <xsl:import href="default/pica2mods-default-identifier.xsl"/>
  <xsl:import href="default/pica2mods-default-language.xsl"/>
  <xsl:import href="default/pica2mods-default-location.xsl"/>
  <xsl:import href="default/pica2mods-default-physicalDescription.xsl"/>
  <xsl:import href="artus/pica2mods-artus-originInfo.xsl"/>
  <xsl:import href="artus/pica2mods-artus-genre.xsl"/>
  <xsl:import href="artus/pica2mods-artus-misc.xsl"/>
  <xsl:import href="artus/pica2mods-artus-identifier.xsl"/>
  <xsl:import href="artus/pica2mods-artus-marcrelator.xsl"/>
  <xsl:import href="default/pica2mods-default-recordInfo.xsl"/>
  <xsl:import href="default/pica2mods-default-abstract.xsl"/>
  <xsl:import href="default/pica2mods-default-subject.xsl"/>
  <xsl:import href="artus/pica2mods-artus-relatedItem.xsl"/>
  <xsl:import href="_common/pica2mods-pica-PREPROCESSING.xsl"/>
  <xsl:import href="_common/pica2mods-functions.xsl"/>
  <xsl:import href="artus/pica2mods-artus-notes.xsl"/>

  <xsl:param name="MCR.PICA2MODS.CONVERTER_VERSION" select="'Pica2Mods 2.5'" />
  <xsl:param name="MCR.PICA2MODS.DATABASE" select="'gvk'" />
  <!-- ===================================================== -->
  <!-- TEMPLATE: COLLECTION → RECORDS                       -->
  <!-- ===================================================== -->
  <xsl:template match="p:collection">
    <xsl:apply-templates select="p:record"/>
  </xsl:template>

  <!-- ===================================================== -->
  <!-- TEMPLATE: RECORD → MODS                              -->
  <!-- ===================================================== -->
  <xsl:template match="p:record">
    <mods:mods>
      <xsl:call-template name="modsTitleInfo"/>
      <xsl:call-template name="modsAbstract"/>
      <xsl:call-template name="modsName"/>
      <xsl:call-template name="modsIdentifier"/>
      <xsl:call-template name="modsLanguage"/>
      <xsl:call-template name="modsPhysicalDescription"/>
      <xsl:call-template name="modsOriginInfo"/>
      <xsl:call-template name="modsGenre"/>
      <xsl:call-template name="modsNotes"/>
      <xsl:call-template name="misc"/>
      <xsl:call-template name="modsLocation"/>
      <xsl:call-template name="modsRecordInfo"/>
      <xsl:call-template name="artus-modsIdentifier"/>
      <xsl:call-template name="modsRelatedItem"/>
      <xsl:call-template name="modsSubject"/>
    </mods:mods>
  </xsl:template>

    <xsl:template match="zs:searchRetrieveResponse">
        <xsl:apply-templates select="//p:record" />
    </xsl:template>

</xsl:stylesheet>
