# Changelog

Release notes for this fork (`io.github.vsvyatski` on Maven Central). Versions before **4.0.0** are omitted.

[Paul Warren's Spring Content](https://github.com/paulcwarren/spring-content) stopped active maintenance and the
upstream repository was archived after **3.0.17**. This line begins at **4.0.0** so existing adopters can keep using
the library while migrating applications to **Spring Boot 4**.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

- **Spring Boot 4.2.x** alignment (platform BOMs in the parent POM: Boot **4.2.1**, Spring Cloud **2026.0.0**
  Paddington).
- **Default Surefire** runs only `*Test.java` (matches `AGENTS.md`); REST controller `*Tests.java` harness types stay
  on the `-P tests` integration phase.
- **Fork documentation**: MkDocs site, getting-started snippets, and root `README.md` target **4.2.x** (Boot **4.2.1**,
  BOM **4.2.0**); Maven Central remains on **4.1.1** until **4.2.0** ships.

## [4.1.1] - 2026-12-08

Maintenance patch after **4.1.0**; no library API or behavior changes.

### Changed

- **GitHub source archives** (`git archive` / release “Source code” ZIPs) omit dev-only repository paths (`.github/`,
  `.cursor/`, `.idea/`, `.vscode/`, `documentation/`, agent docs, and related files) via
  `.gitattributes` `export-ignore`.
- **Ignore rules** consolidated at the repository root; redundant per-module `.gitignore` files removed (including
  Eclipse `.apt_generated/` under the root file).

### Removed

- Obsolete **documentation maintenance** PowerShell scripts (getting-started upstream sync, one-off MkDocs fixups,
  legacy 2.x/3.x reference pruning).
- Unused **`scripts/clean-ide-files.sh`** Eclipse cleanup helper.

### Fixed

- **`ContentPropertyToLinkRelMappingContext`** filename casing in `spring-content-rest` for case-sensitive file
  systems.

## [4.1.0] - 2026-12-05

Spring Boot **4.1.x** release after **4.0.2**; see [UPGRADING.md](UPGRADING.md) for breaking changes.

### Added

- **Spring Boot 4.1.x** alignment (platform BOMs in the parent POM).
- **`StorageConfigurer`** and `configureStorageConverters` on storage backends for registering placement
  `Converter` types.
- **`RestConfiguration#ensureContentRestConfigured`** for applying `ContentRestConfigurer` callbacks before mappings
  run.
- **Microsoft SQL Server** JPA blob storage (schema scripts and `SQLServerBlobResource`).
- **`StoreEntityValidation`** helpers for consistent argument checks in custom store implementations.
- **Fork documentation**: MkDocs getting-started guides and 4.1.x reference HTML on GitHub Pages.

### Changed

- Store **`entity` parameters are `@NonNull`** (`ContentStore`, `AssociativeStore`, `ReactiveContentStore`); `null`
  entities fail fast with `IllegalArgumentException`. See [UPGRADING.md](UPGRADING.md).
- JPA binary content table name is **`SPRING_CONTENT_BLOBS`** (rename from legacy `BLOBS` when upgrading existing
  databases).
- **MariaDB** is the supported MySQL-compatible JPA backend (`MariaDbBlobResource`, `schema-mariadb.sql`), replacing
  the former MySQL integration.
- Search SPI types **`AttributeProvider`** and **`FilterQueryProvider`** live under
  `org.springframework.content.commons.search`.
- Solr full-text types renamed around **`SolrIndexer`** (replacing older indexer naming).
- **`UriToStringConverter`** shared from commons for URI-based content IDs.
- Rendition **`convert`** APIs take **`InputStream`** as the first parameter; broader **JSpecify** nullability on public
  APIs.
- Replaced **Ginkgo4J** BDD-style tests with **JUnit Jupiter** and **AssertJ** across the reactor (`@Nested`,
  `@DisplayName` where the old scenario text still matters in reports).

### Removed

- **Ginkgo4J** as a test dependency (build and `-P tests` use JUnit only).
- **Lombok** from library sources and the Maven build (types use explicit Java instead).
- Legacy Maven alias artifacts **`content-*-spring-boot-starter`** (empty forwarding modules). Use
  **`spring-content-*-boot-starter`** coordinates from the BOM instead.
- JPA support for **Oracle** and **MySQL** (vendor SQL, blob resources, and integration coverage).
- Deprecated **`commons.repository`** surface (`Enable*ContentRepositories`, dual store/repository paths, and related
  keyword-search indexer hooks). Use **`org.springframework.content.commons.store`** and backend **`@Enable*Stores`**
  only.

### Fixed

- REST content routing under a configurable **content base URI**, multipart validation before entity save, and many
  storage-backend integration fixes (S3, GCS, Azure, Mongo GridFS, encryption, Solr, Elasticsearch).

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

[Unreleased]: https://github.com/vsvyatski/spring-content/compare/4.1.1...HEAD
[4.1.1]: https://github.com/vsvyatski/spring-content/compare/4.1.0...4.1.1
[4.1.0]: https://github.com/vsvyatski/spring-content/compare/4.0.2...4.1.0
[4.0.2]: https://github.com/vsvyatski/spring-content/compare/4.0.1...4.0.2
[4.0.1]: https://github.com/vsvyatski/spring-content/compare/4.0.0...4.0.1
[4.0.0]: https://github.com/vsvyatski/spring-content/releases/tag/4.0.0
