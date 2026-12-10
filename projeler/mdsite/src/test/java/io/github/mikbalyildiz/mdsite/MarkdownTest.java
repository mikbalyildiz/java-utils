package io.github.mikbalyildiz.mdsite;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MarkdownTest {

    @Test
    void headingsGetLevelsAndIds() {
        assertEquals("<h1 id=\"merhaba-dunya\">Merhaba Dünya</h1>\n", Markdown.render("# Merhaba Dünya"));
        assertEquals("<h3 id=\"alt\">Alt</h3>\n", Markdown.render("### Alt ###"));
        assertEquals("<p>#etiket</p>\n", Markdown.render("#etiket"));
    }

    @Test
    void paragraphsAreSeparatedByBlankLines() {
        assertEquals("<p>bir\niki</p>\n<p>üç</p>\n", Markdown.render("bir\niki\n\nüç"));
    }

    @Test
    void emphasisAndInlineCode() {
        assertEquals("<p><strong>kalın</strong> <em>eğik</em> <em>alt</em> <code>a*b</code></p>\n",
                Markdown.render("**kalın** *eğik* _alt_ `a*b`"));
        assertEquals("<p><strong><em>ikisi</em></strong></p>\n", Markdown.render("***ikisi***"));
        assertEquals("<p>snake_case_name</p>\n", Markdown.render("snake_case_name"));
        assertEquals("<p>2 * 3 * 4</p>\n", Markdown.render("2 * 3 * 4"));
        assertEquals("<p>*yıldız*</p>\n", Markdown.render("\\*yıldız\\*"));
    }

    @Test
    void linksAndImages() {
        assertEquals("<p><a href=\"https://example.com\">site <strong>adı</strong></a></p>\n",
                Markdown.render("[site **adı**](https://example.com)"));
        assertEquals("<p><img src=\"a.png\" alt=\"Resim\" title=\"Başlık\" loading=\"lazy\"></p>\n",
                Markdown.render("![Resim](a.png \"Başlık\")"));
        assertEquals("<p><a href=\"diger.html#bolum\">diğer</a></p>\n", Markdown.render("[diğer](diger.md#bolum)"));
        assertEquals("<p>[yalnız köşeli]</p>\n", Markdown.render("[yalnız köşeli]"));
    }

    @Test
    void fencedCodeKeepsContentVerbatim() {
        String html = Markdown.render("```java\nif (a < b && c) {\n  **x**;\n}\n```");
        assertEquals("<pre><code class=\"language-java\">if (a &lt; b &amp;&amp; c) {\n  **x**;\n}\n</code></pre>\n", html);
    }

    @Test
    void unorderedOrderedAndNestedLists() {
        assertEquals("<ul>\n<li>a</li>\n<li>b</li>\n</ul>\n", Markdown.render("- a\n- b"));
        assertEquals("<ol start=\"3\">\n<li>üç</li>\n<li>dört</li>\n</ol>\n", Markdown.render("3. üç\n4. dört"));
        String nested = Markdown.render("- meyve\n  - elma\n  - armut\n- sebze");
        assertEquals("<ul>\n<li>meyve\n<ul>\n<li>elma</li>\n<li>armut</li>\n</ul></li>\n<li>sebze</li>\n</ul>\n", nested);
    }

    @Test
    void blockquotesCanContainOtherBlocks() {
        assertEquals("<blockquote>\n<p>alıntı <em>metin</em></p>\n<ul>\n<li>madde</li>\n</ul>\n</blockquote>\n",
                Markdown.render("> alıntı *metin*\n>\n> - madde"));
    }

    @Test
    void tablesSupportAlignment() {
        String html = Markdown.render("| Ad | Puan |\n|:---|---:|\n| Ali | 90 |\n| Ayşe | `100` |");
        assertTrue(html.startsWith("<table>\n<thead>\n<tr><th style=\"text-align:left\">Ad</th>"
                + "<th style=\"text-align:right\">Puan</th></tr>"), html);
        assertTrue(html.contains("<tr><td style=\"text-align:left\">Ayşe</td><td style=\"text-align:right\"><code>100</code></td></tr>"));
    }

    @Test
    void horizontalRules() {
        assertEquals("<p>a</p>\n<hr>\n<p>b</p>\n", Markdown.render("a\n\n---\n\nb"));
        assertEquals("<hr>\n", Markdown.render("* * *"));
    }

    @Test
    void rawHtmlIsEscaped() {
        assertEquals("<p>&lt;script&gt;alert(&quot;x&quot;)&lt;/script&gt; &amp; &#39;</p>\n",
                Markdown.render("<script>alert(\"x\")</script> & '"));
        assertEquals("<p><code>&lt;b&gt;</code></p>\n", Markdown.render("`<b>`"));
    }

    @Test
    void dangerousUrlsAreNeutralised() {
        String html = Markdown.render("[tıkla](javascript:alert(1)) ![x](\"onerror=alert(1))");
        assertFalse(html.contains("javascript:"), html);
        assertFalse(html.contains("src=\"\""), html);
        assertTrue(html.contains("<a href=\"#\">tıkla</a>"), html);
    }

    @Test
    void slugifyHandlesTurkishLetters() {
        assertEquals("cogu-isik-guzel", Html.slugify("Çoğu IŞIK güzel!"));
        assertEquals("sayfa", Html.slugify("!!!"));
    }
}
