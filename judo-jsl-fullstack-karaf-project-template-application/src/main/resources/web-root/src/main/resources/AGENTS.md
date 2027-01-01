# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/web-root/src/main/resources`

Static web-root content served at `/`: one page, `index.html`, plus vendored minified Bootstrap 4.0.0, bootstrap-table 1.19.1, jQuery 3.2.1 slim and Popper. The vendored files were checked by their headers only.

| File | Purpose |
| --- | --- |
| `bootstrap-table-filter-control.min.js` | Minified filter-control extension of bootstrap-table, `@version v1.19.1` in the header. Loaded by `index.html` after `bootstrap-table.min.js`. Header only read; not compared with upstream. |
| `bootstrap-table.min.css` | Minified bootstrap-table stylesheet, `@version v1.19.1` in the header. Loaded by `index.html`. Header only read; not compared with upstream. |
| `bootstrap-table.min.js` | Minified bootstrap-table core script, `@version v1.19.1` in the header. Loaded by `index.html` after jQuery and Popper. Header only read; not compared with upstream. |
| `bootstrap.min.css` | Minified Bootstrap `v4.0.0` stylesheet; the header says `Bootstrap v4.0.0`. Loaded first by `index.html`. Header only read; not compared with upstream. |
| `bootstrap.min.js` | Minified Bootstrap `v4.0.0` JavaScript, MIT. Loaded after `popper.min.js` in `index.html`. Header only read; not compared with upstream. |
| `index.html` | Single page: a bootstrap-table of applications. On load it fetches `apps/application_list.json`, then `/system/health?tags=` for each `modelName` to fill `overallResult`. `LinkFormatter` and `LinkFormatter2` build HTML from raw row values without escaping. Class `table-stripped` misspells `table-striped`. `<title>` is still `Hello, world!`. |
| `jquery-3.2.1.slim.min.js` | Custom jQuery 3.2.1 slim build. The header lists excluded modules, including `-ajax`, `-effects` and `-event/ajax`, so those APIs are absent. Header only read; not compared with upstream. |
| `popper.min.js` | Minified Popper.js by Federico Zivolo, MIT License per header. The header has no version number. Loaded by `index.html` before `bootstrap.min.js`. Header only read. |
