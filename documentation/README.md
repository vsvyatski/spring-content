# Site documentation (MkDocs)

Markdown sources for the GitHub Pages site shell (`docs/` at the repo root). Reference guides under
`docs/refs/` come from Maven AsciiDoc (`scripts/Publish-AsciiDocRefs.ps1`), not from this tree.

```powershell
pip install mkdocs mkdocs-bootstrap4
pwsh ./scripts/Build-MkDocsSite.ps1
```

Upstream sources were adapted from [paulcwarren/spring-content-docs](https://github.com/paulcwarren/spring-content-docs).