#!/bin/bash
./gradlew --stop
rm -rf ~/.gradle/caches/
rm -rf .gradle
rm -rf build
rm -rf app/build
./gradlew clean