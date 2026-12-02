# Site documentation (MkDocs)

Markdown sources for the public GitHub Pages site. CI builds MkDocs and merges Maven AsciiDoc output, then pushes the
combined tree to the **`gh-pages`** orphan branch (not `docs/` in this repo).

```powershell
pip install -r documentation/requirements.txt
pwsh ./scripts/Build-MkDocsSite.ps1
pwsh ./scripts/Publish-AsciiDocRefs.ps1
# preview: npx --yes serve documentation/site
```

Site URL: [vsvyatski.github.io/spring-content](https://vsvyatski.github.io/spring-content/).

Upstream sources were adapted from [paulcwarren/spring-content-docs](https://github.com/paulcwarren/spring-content-docs).