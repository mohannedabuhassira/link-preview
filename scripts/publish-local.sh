#!/usr/bin/env bash
# Tests link-preview and publishes it to the local Maven repository (~/.m2), where apps
# that list mavenLocal() pick it up as io.github.mohannedabuhassira2:link-preview:<VERSION_NAME>.
set -euo pipefail

cd "$(dirname "$0")/.."

./gradlew :link-preview:test :link-preview:publishToMavenLocal

version=$(grep '^VERSION_NAME=' gradle.properties | cut -d= -f2)
echo "Published io.github.mohannedabuhassira2:link-preview:$version to ~/.m2/repository"
