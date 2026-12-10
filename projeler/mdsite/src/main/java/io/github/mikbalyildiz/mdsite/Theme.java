package io.github.mikbalyildiz.mdsite;

/** The built-in stylesheet and the page layout shared by every generated file. */
final class Theme {

    private Theme() {
    }

    static final String CSS = """
            :root {
              --bg: #ffffff; --fg: #1f2328; --muted: #656d76; --accent: #0969da;
              --surface: #f6f8fa; --border: #d0d7de;
              color-scheme: light;
            }
            @media (prefers-color-scheme: dark) {
              :root:not([data-theme="light"]) {
                --bg: #0d1117; --fg: #e6edf3; --muted: #8d96a0; --accent: #4493f8;
                --surface: #161b22; --border: #30363d;
                color-scheme: dark;
              }
            }
            :root[data-theme="dark"] {
              --bg: #0d1117; --fg: #e6edf3; --muted: #8d96a0; --accent: #4493f8;
              --surface: #161b22; --border: #30363d;
              color-scheme: dark;
            }
            * { box-sizing: border-box; }
            body {
              margin: 0; background: var(--bg); color: var(--fg);
              font: 17px/1.65 system-ui, -apple-system, "Segoe UI", Roboto, sans-serif;
            }
            a { color: var(--accent); text-decoration: none; }
            a:hover { text-decoration: underline; }
            header.site {
              border-bottom: 1px solid var(--border); background: var(--surface);
            }
            header.site .inner, main, footer {
              max-width: 46rem; margin: 0 auto; padding: 0 1.25rem;
            }
            header.site .inner {
              display: flex; flex-wrap: wrap; align-items: center; gap: .5rem 1.25rem; padding-block: .9rem;
            }
            .brand { font-weight: 700; font-size: 1.15rem; color: var(--fg); margin-right: auto; }
            nav a { margin-right: 1rem; }
            nav a:last-child { margin-right: 0; }
            #theme-toggle {
              border: 1px solid var(--border); background: var(--bg); color: var(--fg);
              border-radius: 6px; padding: .2rem .6rem; cursor: pointer; font: inherit;
            }
            main { padding-block: 2rem; }
            h1, h2, h3, h4, h5, h6 { line-height: 1.25; margin: 1.8em 0 .6em; }
            h1 { margin-top: 0; font-size: 2rem; }
            .meta { color: var(--muted); font-size: .9rem; margin: -.3rem 0 1.5rem; }
            .tag {
              display: inline-block; padding: 0 .55rem; margin: 0 .3rem .3rem 0;
              border: 1px solid var(--border); border-radius: 999px; font-size: .85rem;
            }
            code {
              font: .9em ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
              background: var(--surface); padding: .1em .35em; border-radius: 4px;
            }
            pre {
              background: var(--surface); border: 1px solid var(--border); border-radius: 6px;
              padding: 1rem; overflow-x: auto; line-height: 1.45;
            }
            pre code { background: none; padding: 0; }
            blockquote {
              margin: 1rem 0; padding: .2rem 1rem; color: var(--muted); border-left: 4px solid var(--border);
            }
            img { max-width: 100%; height: auto; }
            hr { border: 0; border-top: 1px solid var(--border); margin: 2rem 0; }
            table { border-collapse: collapse; width: 100%; display: block; overflow-x: auto; }
            th, td { border: 1px solid var(--border); padding: .4rem .75rem; }
            th { background: var(--surface); }
            ul.posts { list-style: none; padding: 0; }
            ul.posts li { padding: .6rem 0; border-bottom: 1px solid var(--border); }
            ul.posts time { color: var(--muted); font-size: .9rem; display: block; }
            footer { color: var(--muted); font-size: .85rem; padding-block: 2rem; border-top: 1px solid var(--border); }
            @media (max-width: 600px) {
              body { font-size: 16px; }
              h1 { font-size: 1.6rem; }
            }
            """;

    /** Applies the stored theme before first paint and wires up the toggle button. */
    private static final String SCRIPT = """
            <script>
            (function () {
              var root = document.documentElement, saved = localStorage.getItem("mdsite-theme");
              if (saved) root.setAttribute("data-theme", saved);
              document.addEventListener("DOMContentLoaded", function () {
                var button = document.getElementById("theme-toggle");
                if (!button) return;
                button.addEventListener("click", function () {
                  var dark = root.getAttribute("data-theme") === "dark" ||
                    (!root.getAttribute("data-theme") && matchMedia("(prefers-color-scheme: dark)").matches);
                  var next = dark ? "light" : "dark";
                  root.setAttribute("data-theme", next);
                  localStorage.setItem("mdsite-theme", next);
                });
              });
            })();
            </script>
            """;

    /**
     * Wraps rendered content into a full HTML document.
     *
     * @param root relative prefix that leads back to the site root, such as {@code ""} or {@code "../"}
     * @param nav  pre-rendered navigation links, already relative to {@code root}
     */
    static String layout(String siteTitle, String pageTitle, String root, String nav, String content) {
        String fullTitle = pageTitle.equals(siteTitle) ? siteTitle : pageTitle + " | " + siteTitle;
        return "<!DOCTYPE html>\n<html lang=\"tr\">\n<head>\n<meta charset=\"utf-8\">\n"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\n"
                + "<title>" + Html.escape(fullTitle) + "</title>\n"
                + "<link rel=\"stylesheet\" href=\"" + root + "style.css\">\n"
                + SCRIPT
                + "</head>\n<body>\n<header class=\"site\"><div class=\"inner\">\n"
                + "<a class=\"brand\" href=\"" + root + "index.html\">" + Html.escape(siteTitle) + "</a>\n"
                + "<nav>" + nav + "</nav>\n"
                + "<button id=\"theme-toggle\" type=\"button\" aria-label=\"Temayı değiştir\">◐</button>\n"
                + "</div></header>\n<main>\n" + content + "</main>\n"
                + "<footer>" + Html.escape(siteTitle) + " · mdsite ile oluşturuldu</footer>\n"
                + "</body>\n</html>\n";
    }
}
