#!/bin/bash
mkdir -p out
javac -encoding UTF-8 -d out src/simulador/*.java
if [ $? -ne 0 ]; then
  echo "Erro ao compilar o projeto."
  exit 1
fi
java -Dfile.encoding=UTF-8 -cp out simulador.Main
