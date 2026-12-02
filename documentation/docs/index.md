# Content Services for Spring

Cloud-native content management extensions for Spring.

For creating cloud-native, horizontally scaling content management services that manage unstructured data and rich
content such as documents, images, and movies.

## Features

- Standardized access to content no matter where it is stored
- Associate content with Spring Data entities
- Reactive content access (S3)
- Full-text search (Solr and Elasticsearch)
- Content rendition and transformation
- Pessimistic versioning or auto-versioning
- REST endpoints (CMIS lived in upstream Spring Content; this fork does not ship a CMIS module)

## Videos

- [An overview of Spring Content](https://www.youtube.com/watch?v=pbDaONWWT3s)
- [SpringOne 2016 - Persistence arrives on Cloud Foundry](https://www.youtube.com/watch?v=VisP5ebZoWw)
- [SpringOne 2017 - A guided tour from code base to platform (11:28–21:58)](https://www.youtube.com/watch?v=YtNvHTwHhRY&t=688s)
- [SpringOne 2018 - From content management to content services](https://www.youtube.com/watch?v=qyIMHWR40eA)

## Modules

| Area | Maven artifacts (via BOM) |
|------|---------------------------|
| Commons | Core concepts shared by every store |
| Storage | `spring-content-fs`, `spring-content-jpa`, `spring-content-mongo`, `spring-content-s3`, `spring-content-gcs`, `spring-content-azure-storage` (+ boot starters where published) |
| Renditions | `spring-content-renditions-boot-starter` |
| Search | `spring-content-solr-boot-starter`, `spring-content-elasticsearch-boot-starter` |
| Versions | `spring-versions-jpa-boot-starter` |
| REST | `spring-content-rest-boot-starter` |
| Encryption | `spring-content-encryption` (no boot starter) |

Browse coordinates on [Maven Central](https://central.sonatype.com/search?q=g:io.github.vsvyatski).

## Overview

<div markdown="1" style="text-align: center">

![spring-content-arch](spring-content-arch.jpg)

</div>
<p style="text-align: center"><em>Figure 1. How Spring Content fits into the Spring ecosystem</em></p>

## Quick start

Import the BOM, then add a starter (example: filesystem store on **4.1.0**):

```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>io.github.vsvyatski</groupId>
      <artifactId>spring-content-bom</artifactId>
      <version>4.1.0</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>

<dependency>
  <groupId>io.github.vsvyatski</groupId>
  <artifactId>spring-content-fs-boot-starter</artifactId>
</dependency>
```

Requires **JDK 17+** and **Maven 3.10+** (or the Maven wrapper in this repository).

A minimal JPA entity with content metadata:

```java
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import org.springframework.content.commons.annotations.ContentId;
import org.springframework.content.commons.annotations.ContentLength;

@Entity
public class Document {

    @Id
    @GeneratedValue
    private Long id;

    private String title;

    @ContentId
    private String contentId;

    @ContentLength
    private long contentLength;

    // getters and setters
}
```

Declare a store typed to the entity and id:

```java
import org.springframework.content.commons.store.ContentStore;

public interface DocumentContentStore extends ContentStore<Document, Long> {
}
```

Enable stores from a `@SpringBootApplication` class:

```java
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.content.fs.config.EnableFileSystemStores;

@SpringBootApplication
@EnableFileSystemStores
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

With `spring-content-fs-boot-starter` and JPA on the classpath, Spring Boot auto-configuration provides `setContent`,
`getContent`, and `unsetContent` on the store.

For a full walkthrough, see the [Getting started with Spring Content](spring-content-fs-docs.md) guide. Historical
talks: [2016](https://bit.ly/springone-vid), [2017 @11 min](https://www.youtube.com/watch?v=YtNvHTwHhRY&t=688s),
[2018](https://www.youtube.com/watch?v=qyIMHWR40eA&t=52s).

## Reference documentation

AsciiDoc module references are generated from this repository (`mvn -P docs generate-resources`) and published under
`refs/` on GitHub Pages. Only **4.1.x and later** (`release/4.1.0`, newer `4.*` tags, and matching snapshots) are
published here. Tagged releases use `refs/release/<tag>`; branch builds use
`refs/snapshot/<branch>` (for example `snapshot/release/4.1.0` on the release branch, `snapshot/main` on `develop`).

| Module | Release (4.1.0) | Snapshot (`release/4.1.0` branch) |
|--------|-----------------|-------------------------------------|
| S3 | [4.1.0](refs/release/4.1.0/s3-index.html) | [snapshot](refs/snapshot/release/4.1.0/s3-index.html) |
| GCS | [4.1.0](refs/release/4.1.0/gcs-index.html) | [snapshot](refs/snapshot/release/4.1.0/gcs-index.html) |
| Azure Storage | [4.1.0](refs/release/4.1.0/azure-index.html) | [snapshot](refs/snapshot/release/4.1.0/azure-index.html) |
| Filesystem | [4.1.0](refs/release/4.1.0/fs-index.html) | [snapshot](refs/snapshot/release/4.1.0/fs-index.html) |
| Mongo (GridFS) | [4.1.0](refs/release/4.1.0/mongo-index.html) | [snapshot](refs/snapshot/release/4.1.0/mongo-index.html) |
| JPA | [4.1.0](refs/release/4.1.0/jpa-index.html) | [snapshot](refs/snapshot/release/4.1.0/jpa-index.html) |
| Renditions | [4.1.0](refs/release/4.1.0/renditions-index.html) | [snapshot](refs/snapshot/release/4.1.0/renditions-index.html) |
| Versions (JPA) | [4.1.0](refs/release/4.1.0/jpaversions-index.html) | [snapshot](refs/snapshot/release/4.1.0/jpaversions-index.html) |
| Solr | [4.1.0](refs/release/4.1.0/solr-index.html) | [snapshot](refs/snapshot/release/4.1.0/solr-index.html) |
| Elasticsearch | [4.1.0](refs/release/4.1.0/elasticsearch-index.html) | [snapshot](refs/snapshot/release/4.1.0/elasticsearch-index.html) |
| REST | [4.1.0](refs/release/4.1.0/rest-index.html) | [snapshot](refs/snapshot/release/4.1.0/rest-index.html) |
| Encryption | [4.1.0](refs/release/4.1.0/enc-index.html) | [snapshot](refs/snapshot/release/4.1.0/enc-index.html) |
| Content repositories (concept) | [4.1.0](refs/release/4.1.0/content-repositories.html) | [snapshot](refs/snapshot/release/4.1.0/content-repositories.html) |

Release links appear after the `4.1.0` tag is published to `gh-pages`; until then use the snapshot column. Builds from
`develop` also publish under `refs/snapshot/main/` (same 4.1.x sources).