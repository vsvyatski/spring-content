# Site documentation (MkDocs)

Markdown sources for the public GitHub Pages site. CI builds MkDocs and merges Maven AsciiDoc output, then pushes the
combined tree to the **`gh-pages`** orphan branch (not `docs/` in this repo).

```powershell
pip install -r documentation/requirements.txt

MkDocs pulls guide **Java** (and other) samples from Paul Warren's getting-started repo via `pymdownx.snippets`
(`url_download`); the build machine needs outbound HTTPS to `raw.githubusercontent.com`. Module `pom.xml` excerpts are
vendored under `documentation/docs/snippets/getting-started/` at **0.1.0-SNAPSHOT** (refresh with
`pwsh ./scripts/Sync-GettingStartedPomSnippets.ps1`).
pwsh ./scripts/Publish-AsciiDocRefs.ps1 -BuildType snapshot/release/4.1.0
pwsh ./scripts/Publish-AsciiDocRefs.ps1 -BuildType release/4.1.0
# Prune-LegacyDocumentationRefs runs on local merges only (4.x releases kept)
pwsh ./scripts/Build-MkDocsSite.ps1
# preview: npx --yes serve documentation/site
```

Site URL: [vsvyatski.github.io/spring-content](https://vsvyatski.github.io/spring-content/).

Guides under `documentation/docs/` were adapted from [Paul Warren's spring-content-docs](https://github.com/paulcwarren/spring-content-docs);
coordinates, JDK, and reference links target **this** fork (`io.github.vsvyatski`, JDK 17+, Spring Boot 4.1.x). Sample
trees still come from [spring-content-gettingstarted](https://github.com/paulcwarren/spring-content-gettingstarted) with
remote includes via `pymdownx.snippets` — swap in the BOM from the site home page when copying `pom.xml` dependencies.