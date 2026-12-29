# Spring Content

Cloud-Native Content Services for Spring.

Spring Content provides modules for managing content in JPA, MongoDB's GridFS, S3 or file system storage. When combined
with Spring Data/REST it allows content to be associated with Spring Data Entities. The Solr module provides an
integration with Apache Solr for fulltext indexing and search capabilities. The Renditions module provides a pluggable
renditions framework and several out-of-the-box renderers that can render stored content in several different formats.

This repository is a personal fork of
[Paul Warren's Spring Content](https://github.com/paulcwarren/spring-content). I keep it working for my own projects and
publish occasional releases to Maven Central, but I am not actively developing or maintaining it as a product. There is
no roadmap, no chat, no issue triage, and no feature requests. If the code or artifacts help you, use them under the
license.

## Maven Central

Stable artifacts are on [Maven Central](https://central.sonatype.com/) under `io.github.vsvyatski`. The latest release
is **4.1.1** (**4.1.x** / **4.0.x** remain available). **`develop`** targets **4.2.0** (Spring Boot **4.2.x**) at
`${revision}` **4.2.0-SNAPSHOT** until that line ships.

Import the BOM (set `${spring-content.version}` to the release you use, for example **4.1.1** on Central today or
**4.2.0** when published):

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>io.github.vsvyatski</groupId>
            <artifactId>spring-content-bom</artifactId>
            <version>${spring-content.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

Then add module artifacts (for example `spring-content-jpa-boot-starter`) without a version. Browse coordinates on
[Central](https://central.sonatype.com/search?q=g:io.github.vsvyatski).

## Getting help

There is no support channel for this fork. Useful starting points:

* Build reference documentation locally (`-P docs`; see below) or read module sources under `*/src/main/asciidoc/`.
* Learn the Spring basics — Spring Content builds on many other Spring projects; the [spring.io](https://spring.io)
  website has reference documentation. If you are new to Spring, try the [spring.io guides](https://spring.io/guides).
* If you are upgrading, read [UPGRADING.md](UPGRADING.md) and [CHANGELOG.md](CHANGELOG.md) (releases from 4.0.0).

Published reference HTML for this fork is on [GitHub Pages](https://vsvyatski.github.io/spring-content/) (`mvn -P docs`
locally). Tagged releases use `refs/release/<version>`; **`develop`** snapshots use `refs/snapshot/main/`. Upgrade notes
from older lines are in [UPGRADING.md](UPGRADING.md).

## Building from Source

You do not need to build from source for released versions on Maven Central (see above). To work from this tree, build
with the [Maven wrapper](https://github.com/takari/maven-wrapper). You need JDK 17 or higher to build.

```
$ [AWS_REGION=us-west-1] ./mvnw [-P tests] clean install
```

where:

- `AWS_REGION` is set in the
  [devcontainer](https://github.com/vsvyatski/spring-content/blob/main/.devcontainer/devcontainer.json) when developing
  in a container.
- the optional `-P tests` profile runs integration tests (`*IT.java`) as well as unit tests (default).

If you want to build with the regular `mvn` command, you will need
[Maven v3.10.0 or above](https://maven.apache.org/run-maven/index.html).

#### Building reference documentation

The reference documentation can be included in the build by specifying the `docs` profile.

```
$ [AWS_REGION=us-west-1] ./mvnw -P docs clean install 
```

TIP: The generated documentation is available from `spring-content/target/generated-docs/refs/dev/`

## Guides

Upstream step-by-step guides (may not match this fork exactly):

* [Getting Started with Spring Content](https://paulcwarren.github.io/spring-content/spring-content-fs-docs/)
* [Getting Started with Spring Content REST](https://paulcwarren.github.io/spring-content/spring-content-rest-docs/)

## License

Spring Content is Open Source software released under the
[Apache 2.0 license](http://www.apache.org/licenses/LICENSE-2.0.html).
