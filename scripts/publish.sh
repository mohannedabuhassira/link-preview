#!/usr/bin/env bash
# Releases link-preview to Maven Central as io.github.mohannedabuhassira:link-preview:<version>:
# tests, signs and uploads it, then commits the version and tags it. Nothing is pushed.
# Needs mavenCentralUsername, mavenCentralPassword and the signingInMemoryKey* properties in
# ~/.gradle/gradle.properties.
set -euo pipefail

cd "$(dirname "$0")/.."

version=${1:?"Usage: scripts/publish.sh <version>, e.g. 0.1.0"}

if [[ -n $(git status --porcelain) ]]; then
  echo "Commit or stash your changes first."
  exit 1
fi
if git rev-parse -q --verify "refs/tags/v$version" > /dev/null; then
  echo "v$version is already tagged."
  exit 1
fi

# Puts the files back as they were if the release fails.
trap 'git checkout -- gradle.properties README.md' ERR

sed -i '' "s/^VERSION_NAME=.*/VERSION_NAME=$version/" gradle.properties
sed -i '' -E "s/(implementation\(\"io\.github\.mohannedabuhassira:link-preview:)[^\"]*/\1$version/" README.md
sed -i '' "/^It isn't published yet/,/^$/d" README.md

./gradlew :link-preview:test :link-preview:publishAndReleaseToMavenCentral

trap - ERR
git commit -q -am "Release $version"
git tag "v$version"

echo "Released io.github.mohannedabuhassira:link-preview:$version. It shows up on Maven Central"
echo "within about 30 minutes. Push the release with: git push origin main v$version"
