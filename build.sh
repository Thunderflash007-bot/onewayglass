#!/bin/bash
mvn clean package
if [ $? -ne 0 ]; then
  echo "Build failed"
  exit 1
fi
cp target/GiveGlass*.jar ./GiveGlass.jar
echo "Build erfolgreich: GiveGlass.jar"
