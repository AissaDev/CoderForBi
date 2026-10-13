#!/bin/sh
set -eu
U=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.11/apache-maven-3.9.11-bin.zip
D="${MAVEN_USER_HOME:-$HOME/.m2}/wrapper/dists/apache-maven-3.9.11"; M="$D/apache-maven-3.9.11/bin/mvn"
if [ ! -x "$M" ]; then mkdir -p "$D"; if command -v curl >/dev/null; then curl -fsSL "$U" -o "$D/maven.zip"; else wget -q "$U" -O "$D/maven.zip"; fi; unzip -q -o "$D/maven.zip" -d "$D"; rm "$D/maven.zip"; fi
exec "$M" "$@"
