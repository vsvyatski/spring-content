# Site documentation (MkDocs)

Markdown sources for the public GitHub Pages site. CI builds MkDocs and merges Maven AsciiDoc output, then pushes the
combined tree to the **`gh-pages`** orphan branch (not `docs/` in this repo).

```powershell
pip install -r documentation/requirements.txt

Guide **Java** samples and module `pom.xml` excerpts are vendored under `documentation/docs/snippets/getting-started/`
(Spring Boot **4.1.3**, `io.github.vsvyatski` BOM **4.1.0**, Jakarta Persistence, explicit getters/setters — no Lombok,
no Ginkgo4J or Sonatype snapshot repository). Regenerate with `pwsh ./scripts/Sync-GettingStartedPomSnippets.ps1` and
`pwsh ./scripts/Sync-GettingStartedJavaSnippets.ps1` (latter needs outbound HTTPS to `raw.githubusercontent.com` once). FS
guide static assets live under `documentation/docs/snippets/getting-started/static/` (vendored, not synced from Paul’s tree).
pwsh ./scripts/Publish-AsciiDocRefs.ps1 -BuildType snapshot/release/4.1.0
pwsh ./scripts/Publish-AsciiDocRefs.ps1 -BuildType release/4.1.0
# Prune-LegacyDocumentationRefs runs on local merges only (4.x releases kept)
pwsh ./scripts/Build-MkDocsSite.ps1
# preview: npx --yes serve documentation/site
```

Site URL: [vsvyatski.github.io/spring-content](https://vsvyatski.github.io/spring-content/).

Guides under `documentation/docs/` were adapted from [Paul Warren's spring-content-docs](https://github.com/paulcwarren/spring-content-docs);
coordinates, JDK, and reference links target **this** fork (`io.github.vsvyatski`, JDK 17+, Spring Boot 4.1.x). Sample
Java sources are synced from [spring-content-gettingstarted](https://github.com/paulcwarren/spring-content-gettingstarted)
into local snippet paths for modules shipped in this fork (CMIS and other upstream-only modules are excluded — see
`$excludedGettingStartedModules` in the sync scripts). Swap in the BOM from the site home page when copying `pom.xml`
dependencies.