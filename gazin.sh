#!/bin/bash

set -e

ORDNER="/pfad/zu/Digitales_Textarchiv/MWS/Gazin-Edition/upload"
JAR="target/reposis-tools-0.0.1-SNAPSHOT.jar"
PARENT="repper_mods_00000950"
REMOTE="https://reposis-test.gbv.de/repper/"
USER=""
PASS=""
COOKIES=""

STARTFILE="$1"
SKIP=true
PREVFILE=""

for DATEI in "$ORDNER"/*_KUR.docx; do
  BASENAME=$(basename "$DATEI")
  if [ -z "$STARTFILE" ] || [ "$SKIP" = false ] || [ "$BASENAME" = "$STARTFILE" ]; then
    SKIP=false
    echo "Verarbeite: $DATEI"
    if ! java -jar "$JAR" gazin-tools create-document --doc-file "$DATEI" -P "$PARENT" -r "$REMOTE" -u "$USER" -p "$PASS" -c "$COOKIES"; then
      echo "Fehler bei $DATEI"
      # Finde die nächste Datei
      NEXTFILE=""
      FOUND=false
      for NDATEI in "$ORDNER"/*_KUR.docx; do
        NBASE=$(basename "$NDATEI")
        if [ "$FOUND" = true ]; then
          NEXTFILE="$NBASE"
          break
        fi
        if [ "$NBASE" = "$BASENAME" ]; then
          FOUND=true
        fi
      done
      if [ -n "$NEXTFILE" ]; then
        echo "run './gazin.sh $BASENAME' to try again or './gazin.sh $NEXTFILE' to skip."
      else
        echo "run './gazin.sh $BASENAME' to try again. (Keine weitere Datei zum Überspringen gefunden)"
      fi
      exit 1
    fi
  else
    echo "Überspringe: $DATEI"
  fi
  PREVFILE="$BASENAME"
done