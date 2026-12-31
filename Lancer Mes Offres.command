#!/bin/bash
# Double-clic : démarre le programme puis ouvre la page dans le navigateur.
cd "$(dirname "$0")" || exit 1
ADRESSE="http://127.0.0.1:8099"

if curl -s -o /dev/null --max-time 2 "$ADRESSE"; then
  echo "Le programme est déjà ouvert."
  open "$ADRESSE"
  exit 0
fi

JAVA_DIR=$(/usr/libexec/java_home -v 17+ 2>/dev/null)
if [ -z "$JAVA_DIR" ]; then
  echo "Java 17 est introuvable sur ce Mac."
  read -r -p "Appuie sur Entrée pour fermer."
  exit 1
fi

( for _ in $(seq 1 60); do
    if curl -s -o /dev/null --max-time 2 "$ADRESSE"; then open "$ADRESSE"; exit 0; fi
    sleep 1
  done ) &

echo "Garde cette fenêtre ouverte pendant que tu utilises le programme."
echo "Pour l'arrêter : Ctrl+C, ou ferme la fenêtre."
"$JAVA_DIR/bin/java" -jar mes-offres.jar
