#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
mkdir -p out
find core jogo testes -name '*.java' -print0 | xargs -0 javac --release 17 -encoding UTF-8 -Xlint:all -d out
java -cp out core.Main "$@"
