# Changelog

Release notes for this fork (`io.github.vsvyatski` on Maven Central). Versions before **4.0.0** are omitted.

[Paul Warren's Spring Content](https://github.com/paulcwarren/spring-content) stopped active maintenance and the
upstream repository was archived after **3.0.17**. This line begins at **4.0.0** so existing adopters can keep using
the library while migrating applications to **Spring Boot 4**.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

Work in progress toward **4.1.0**. See [UPGRADING.md](UPGRADING.md) for migration notes on the current snapshot.

## [4.0.2] - 2026-03-13

### Changed

- Auto-generated content IDs in JPA, file system, and GCS stores use time-ordered UUIDs (UUID version 7) instead of
  `UUID.randomUUID()`.
- Internal file-system configuration types use consistent `FileSystem*` naming (formerly mixed `Filesystem*` spellings).

### Fixed

- Follow-up fixes from the file-system type renames.

## [4.0.1] - 2026-03-12

Patch release after 4.0.0.

### Changed

- Build uses the Maven Compiler Plugin `release` property instead of separate `source` / `target`.
- Dependency alignment and small build-tool updates (including Lombok usable on JDK 25).

## [4.0.0] - 2026-03-10

First release of this fork: Boot 4 support where upstream development had ended.

### Added

- **Spring Boot 4.0** compatibility for this fork line.

### Changed

- Refreshed the codebase during the Boot 4 port to use **Java 17** language and library features more consistently
  (`record`, pattern matching, `java.time`, and related idioms, plus **Jakarta** APIs). The compiler **release** stays
  **17** (the same baseline as upstream **3.0.17**).
- Maven **groupId** is `io.github.vsvyatski` instead of `com.github.paulcwarren`. Update dependencies and BOM imports;
  **Java package names stay** `org.springframework.content.*` (same imports as upstream).

[Unreleased]: https://github.com/vsvyatski/spring-content/compare/4.0.2...HEAD
[4.0.2]: https://github.com/vsvyatski/spring-content/compare/4.0.1...4.0.2
[4.0.1]: https://github.com/vsvyatski/spring-content/compare/4.0.0...4.0.1
[4.0.0]: https://github.com/vsvyatski/spring-content/releases/tag/4.0.0