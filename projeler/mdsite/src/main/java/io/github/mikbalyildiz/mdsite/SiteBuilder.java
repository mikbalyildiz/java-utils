package io.github.mikbalyildiz.mdsite;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * Turns a source folder of Markdown files into a static HTML site.
 *
 * <p>Pages with a {@code date} become posts and are listed on the home page, newest first.
 * Pages without a date are linked from the navigation menu. An optional {@code index.md}
 * provides the introduction shown above the post list, and {@code mdsite.properties}
 * may set the site {@code title}. Every other file is copied unchanged.
 */
public final class SiteBuilder {

    /** Name of the optional configuration file in the source folder. */
    public static final String CONFIG_FILE = "mdsite.properties";

    private static final DateTimeFormatter DISPLAY_DATE =
            DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("tr"));

    /** Summary of a finished build. */
    public record Result(int pages, int posts, int tags, int copiedFiles) {
    }

    private final Path source;
    private final Path target;

    public SiteBuilder(Path source, Path target) {
        this.source = source.toAbsolutePath().normalize();
        this.target = target.toAbsolutePath().normalize();
    }

    public Result build() throws IOException {
        if (!Files.isDirectory(source)) {
            throw new IOException("Kaynak klasör bulunamadı: " + source);
        }
        if (target.startsWith(source)) {
            throw new IOException("Hedef klasör kaynak klasörün içinde olamaz: " + target);
        }
        String siteTitle = readSiteTitle();

        List<Page> pages = new ArrayList<>();
        Page intro = null;
        int copied = 0;
        try (Stream<Path> walk = Files.walk(source)) {
            for (Path file : walk.filter(Files::isRegularFile).sorted().toList()) {
                String rel = source.relativize(file).toString().replace('\\', '/');
                if (rel.equals(CONFIG_FILE) || rel.startsWith(".") || rel.contains("/.")) {
                    continue;
                }
                if (rel.endsWith(".md")) {
                    Page page = Page.parse(rel.substring(0, rel.length() - 3) + ".html",
                            Files.readString(file, StandardCharsets.UTF_8));
                    if (rel.equals("index.md")) {
                        intro = page;
                    } else {
                        pages.add(page);
                    }
                } else {
                    Path out = target.resolve(rel);
                    Files.createDirectories(out.getParent());
                    Files.copy(file, out, StandardCopyOption.REPLACE_EXISTING);
                    copied++;
                }
            }
        }

        List<Page> posts = pages.stream().filter(Page::isPost)
                .sorted(Comparator.comparing(Page::date).reversed().thenComparing(Page::title))
                .toList();
        List<Page> staticPages = pages.stream().filter(p -> !p.isPost())
                .sorted(Comparator.comparing(Page::title)).toList();
        Map<String, List<Page>> byTag = new TreeMap<>();
        for (Page post : posts) {
            for (String tag : post.tags()) {
                byTag.computeIfAbsent(tag, k -> new ArrayList<>()).add(post);
            }
        }
        for (Page page : staticPages) {
            for (String tag : page.tags()) {
                byTag.computeIfAbsent(tag, k -> new ArrayList<>()).add(page);
            }
        }

        Files.createDirectories(target);
        write("style.css", Theme.CSS);
        for (Page page : pages) {
            write(page.path(), renderPage(siteTitle, staticPages, page));
        }
        write("index.html", renderIndex(siteTitle, staticPages, intro, posts));
        write("tags/index.html", renderTagIndex(siteTitle, staticPages, byTag));
        for (Map.Entry<String, List<Page>> entry : byTag.entrySet()) {
            write(tagPath(entry.getKey()), renderTag(siteTitle, staticPages, entry.getKey(), entry.getValue()));
        }
        return new Result(pages.size() + (intro == null ? 0 : 1), posts.size(), byTag.size(), copied);
    }

    private String readSiteTitle() throws IOException {
        Path config = source.resolve(CONFIG_FILE);
        if (Files.isRegularFile(config)) {
            Properties props = new Properties();
            try (Reader reader = Files.newBufferedReader(config, StandardCharsets.UTF_8)) {
                props.load(reader);
            }
            String title = props.getProperty("title", "").strip();
            if (!title.isEmpty()) {
                return title;
            }
        }
        return "Benim Sitem";
    }

    private String renderPage(String siteTitle, List<Page> staticPages, Page page) {
        String root = rootPrefix(page.path());
        StringBuilder meta = new StringBuilder();
        if (page.date() != null) {
            meta.append(dateTag(page));
        }
        if (!page.tags().isEmpty()) {
            meta.append(meta.length() > 0 ? " · " : "").append(tagLinks(page.tags(), root));
        }
        String metaHtml = meta.length() == 0 ? "" : "<p class=\"meta\">" + meta + "</p>\n";

        String html = Markdown.render(page.body());
        StringBuilder content = new StringBuilder("<article>\n");
        int titleEnd = html.startsWith("<h1") ? html.indexOf("</h1>\n") : -1;
        if (titleEnd >= 0) {
            // The body brings its own title; keep it and slip the metadata in right below.
            int split = titleEnd + "</h1>\n".length();
            content.append(html, 0, split).append(metaHtml).append(html.substring(split));
        } else {
            content.append("<h1>").append(Html.escape(page.title())).append("</h1>\n").append(metaHtml).append(html);
        }
        content.append("</article>\n");
        return Theme.layout(siteTitle, page.title(), root, nav(staticPages, root), content.toString());
    }

    private String renderIndex(String siteTitle, List<Page> staticPages, Page intro, List<Page> posts) {
        StringBuilder content = new StringBuilder();
        if (intro != null) {
            content.append(Markdown.render(intro.body()));
        } else {
            content.append("<h1>").append(Html.escape(siteTitle)).append("</h1>\n");
        }
        content.append("<h2>Yazılar</h2>\n");
        content.append(postList(posts, ""));
        return Theme.layout(siteTitle, siteTitle, "", nav(staticPages, ""), content.toString());
    }

    private String renderTagIndex(String siteTitle, List<Page> staticPages, Map<String, List<Page>> byTag) {
        StringBuilder content = new StringBuilder("<h1>Etiketler</h1>\n");
        if (byTag.isEmpty()) {
            content.append("<p>Henüz etiket yok.</p>\n");
        } else {
            content.append("<p>\n");
            for (Map.Entry<String, List<Page>> entry : byTag.entrySet()) {
                content.append("<a class=\"tag\" href=\"").append(Html.slugify(entry.getKey())).append(".html\">")
                        .append(Html.escape(entry.getKey())).append(" (").append(entry.getValue().size())
                        .append(")</a>\n");
            }
            content.append("</p>\n");
        }
        return Theme.layout(siteTitle, "Etiketler", "../", nav(staticPages, "../"), content.toString());
    }

    private String renderTag(String siteTitle, List<Page> staticPages, String tag, List<Page> tagged) {
        String content = "<h1>Etiket: " + Html.escape(tag) + "</h1>\n" + postList(tagged, "../")
                + "<p><a href=\"index.html\">← Tüm etiketler</a></p>\n";
        return Theme.layout(siteTitle, "Etiket: " + tag, "../", nav(staticPages, "../"), content);
    }

    private static String postList(List<Page> posts, String root) {
        if (posts.isEmpty()) {
            return "<p>Henüz yazı yok.</p>\n";
        }
        StringBuilder out = new StringBuilder("<ul class=\"posts\">\n");
        for (Page post : posts) {
            out.append("<li>");
            if (post.date() != null) {
                out.append(dateTag(post));
            }
            out.append("<a href=\"").append(Html.escape(root + post.path())).append("\">")
                    .append(Html.escape(post.title())).append("</a></li>\n");
        }
        return out.append("</ul>\n").toString();
    }

    private static String nav(List<Page> staticPages, String root) {
        StringBuilder out = new StringBuilder("<a href=\"" + root + "index.html\">Ana Sayfa</a>");
        for (Page page : staticPages) {
            out.append("<a href=\"").append(Html.escape(root + page.path())).append("\">")
                    .append(Html.escape(page.title())).append("</a>");
        }
        return out.append("<a href=\"").append(root).append("tags/index.html\">Etiketler</a>").toString();
    }

    private static String tagLinks(List<String> tags, String root) {
        StringBuilder out = new StringBuilder();
        for (String tag : tags) {
            out.append("<a class=\"tag\" href=\"").append(root).append(tagPath(tag)).append("\">")
                    .append(Html.escape(tag)).append("</a>");
        }
        return out.toString();
    }

    private static String dateTag(Page page) {
        return "<time datetime=\"" + page.date() + "\">" + DISPLAY_DATE.format(page.date()) + "</time>";
    }

    static String tagPath(String tag) {
        return "tags/" + Html.slugify(tag) + ".html";
    }

    /** Returns the "../" prefix that leads from a page back to the site root. */
    static String rootPrefix(String path) {
        return "../".repeat((int) path.chars().filter(c -> c == '/').count());
    }

    private void write(String relative, String content) throws IOException {
        Path out = target.resolve(relative);
        Files.createDirectories(out.getParent());
        Files.writeString(out, content, StandardCharsets.UTF_8);
    }
}
