#!/bin/sh
# 하자로그 실행 (macOS / Linux). Java 17 이상 필요.
cd "$(dirname "$0")"
if [ -f hajalog.jar ]; then
  exec java -jar hajalog.jar
elif [ -f build/libs/hajalog.jar ]; then
  exec java -jar build/libs/hajalog.jar
else
  exec ./gradlew run
fi
