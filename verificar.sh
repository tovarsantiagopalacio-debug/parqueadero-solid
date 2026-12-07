#!/usr/bin/env bash
# Red de seguridad del taller (guia 10, paso 1 y 6):
# compila, ejecuta Main y compara la salida con la esperada, caracter por caracter.
# Uso: ./verificar.sh [archivo-esperado]
#   por defecto: salida-esperada-parte3.txt (escenario final, con camioneta y Daviplata).
#   Con el escenario de la Parte 2 (hasta el commit de DIP): ./verificar.sh salida-esperada.txt
set -euo pipefail
cd "$(dirname "$0")"
ESPERADA="${1:-salida-esperada-parte3.txt}"
TMP="$(mktemp -d)"
javac -encoding UTF-8 -d "$TMP/classes" $(find src -name '*.java')
java -cp "$TMP/classes" parqueadero.app.Main > "$TMP/salida.txt"
if diff "$TMP/salida.txt" "$ESPERADA" > "$TMP/diff.txt"; then
  echo "OK: la salida es identica a $ESPERADA"
else
  echo "FALLO: la salida difiere de $ESPERADA"; cat "$TMP/diff.txt"; exit 1
fi
