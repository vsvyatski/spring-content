# Contributing to Spring Content

Spring Content is released under the Apache 2.0 license.

This is a personal fork. I do not actively develop or maintain it as a product, and I do not monitor GitHub issues or
chat for support. **I may occasionally accept a pull request** when it is small, clearly scoped, and easy to review
(for example a targeted bug fix or a compatibility update). There is no guarantee of response time or merge.

If you want to change the code for your own needs, fork the repository and use or publish under the license. The notes
below help when you send a PR I might merge.

## Code of Conduct

This project adheres to the Contributor Covenant [code of conduct](CODE_OF_CONDUCT.md). By participating, you are
expected to uphold this code. Report unacceptable behavior as described in that document's Reporting an Issue section.

## Pull requests (not issues)

Do not open GitHub issues for usage questions, feature requests, or bug reports — they are not triaged here.

Send a **pull request** if you have a concrete change you think fits this fork. Include a short description, tests when
behavior changes, and a minimal repro or test case when fixing a bug. I may merge it when it is straightforward; I may
also leave it open or close it without comment.

## Reporting Security Vulnerabilities

If you think you have found a security vulnerability in Spring Content please *DO NOT* disclose it publicly until
we've had a chance to fix it. Please don't report security vulnerabilities using GitHub issues, instead report
it directly to the Authors via email.

## Sign the Contributor License Agreement

Non-trivial pull requests may need extra confirmation that you license your contribution under the project's Apache 2.0
terms. Signing
[the upstream Contributor License Agreement](https://cla-assistant.io/paulcwarren/spring-content) may still be required
for larger changes inherited from the original project; ask in the PR if you are unsure. Merging a PR does not grant
commit access to this repository.

## Code Conventions and Housekeeping

None of these is essential for a pull request, but they will all help. They can also be added after the original
pull request but before a merge.

* Use the Spring Framework code format conventions. This fork is developed with **IntelliJ IDEA Community Edition**;
  enable EditorConfig (`Settings` → `Editor` → `Code Style` → tick *Enable EditorConfig support*) so `.editorconfig`
  applies. Match surrounding style in the file you edit (tabs vs spaces included).
* Make sure all new `.java` files have a simple Javadoc class comment with at least an `@author` tag identifying
  you, and preferably at least a paragraph on what the class is for.
* Add the ASF license header comment to all new `.java` files (copy from existing files in the project)
* Add yourself as an `@author` to the `.java` files that you modify substantially (more than cosmetic changes).
* Add some Javadocs.
* A few unit tests would help a lot as well -- someone has to do it. Tests use JUnit Jupiter
  (`org.junit.jupiter.api.Test`, `@BeforeEach`) and AssertJ (`org.assertj.core.api.Assertions.assertThat`).
  Do not add Hamcrest matchers. MockMvc's `status()` and `jsonPath()` still take Hamcrest
  matchers because that is the Spring API.
* If no-one else is using your branch, rebase against the branch you are targeting (for example `main` or
  `release/4.1.0`).
* When writing a commit message, please follow
  [these conventions](http://tbaggery.com/2008/04/19/a-note-about-git-commit-messages.html).

## Working with the Code

Development on this fork uses [IntelliJ IDEA Community Edition](https://www.jetbrains.com/idea/download/). Other JVM IDEs
work as long as they import the Maven reactor.

### Building from Source

To build the source you will need [Apache Maven](https://maven.apache.org/run-maven/index.html) v3.10.0 or above and JDK
17 or higher.

#### Default Build

The project can be built from the root directory using the standard maven command:

```shell
$ BUILD_TYPE=dev ./mvnw clean install
```

### IntelliJ IDEA Community Edition

1. Install IDEA Community with JDK 17 or higher configured under `Settings` → `Build, Execution, Deployment` →
   `Build Tools` → `Maven` → `Importing` (use the same JDK for the language level).
2. `File` → `Open` → select the repository root `pom.xml` → **Open as Project**. IDEA imports the multi-module
   reactor via Maven.
3. Enable EditorConfig (see *Code Conventions* above). Run tests from the Maven tool window or with
   `.\mvnw.cmd` on Windows / `./mvnw` elsewhere.

Other IDEs: open the root POM as a Maven project and refer to vendor docs.

## Cloning the git repository on Windows

Some files in the git repository may exceed the Windows maximum file path (260 characters), depending on where you
clone the repository. If you get `Filename too long` errors, set the `core.longPaths=true` git option:

```shell
git clone -c core.longPaths=true https://github.com/vsvyatski/spring-content
```
