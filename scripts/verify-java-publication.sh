#!/bin/sh
set -eu

repository=$(mktemp -d)
trap 'rm -rf "$repository"' EXIT

artifact_version=$(node -p "require('./package.json').version")

./gradlew build publishToMavenLocal "-Pversion=$artifact_version" "-Dmaven.repo.local=$repository"
./gradlew -p tests/java-consumer clean compileJava "-Pversion=$artifact_version" "-Dmaven.repo.local=$repository"
