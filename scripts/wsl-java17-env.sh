#!/bin/bash
# Source from AlmaLinux WSL before ./mvnw (JDK 21 toolchain; artifacts stay Java 17-compatible via Maven release 17).
# Usage: source scripts/wsl-java17-env.sh  (from repo root)
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
