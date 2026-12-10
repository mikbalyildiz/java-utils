package io.github.mikbalyildiz.sinavhazirla;

import java.util.List;

/** Renders booklets and answer keys as standalone, print-friendly HTML pages. */
public final class HtmlRenderer {

    private static final String STYLE = """
            <style>
              @page { size: A4; margin: 15mm; }
              * { box-sizing: border-box; }
              body { font-family: "Segoe UI", "DejaVu Sans", Arial, sans-serif; font-size: 11pt;
                     color: #111; max-width: 190mm; margin: 0 auto; padding: 8mm 0; line-height: 1.35; }
              header { border: 1.5px solid #111; padding: 8px 12px; margin-bottom: 14px; }
              header h1 { font-size: 15pt; margin: 0 0 4px; text-align: center; }
              header h2 { font-size: 12pt; margin: 0 0 8px; text-align: center; font-weight: normal; }
              .fields { display: grid; grid-template-columns: 2fr 1fr 1fr; gap: 6px 16px; }
              .field { border-bottom: 1px dotted #555; padding-top: 6px; }
              .field b { font-weight: 600; }
              .booklet { float: right; font-size: 20pt; font-weight: bold; border: 2px solid #111;
                         padding: 0 10px; margin-left: 10px; }
              ol.questions { padding-left: 1.6em; margin: 0; }
              ol.questions > li { margin-bottom: 12px; break-inside: avoid; page-break-inside: avoid; }
              .stem { white-space: pre-wrap; }
              .points { color: #555; font-size: 9pt; }
              ol.options { list-style: upper-alpha; padding-left: 1.6em; margin: 4px 0 0; }
              table { border-collapse: collapse; width: 100%; margin-bottom: 18px; }
              th, td { border: 1px solid #333; padding: 3px 6px; text-align: center; }
              th { background: #eee; }
              .note { font-size: 9pt; color: #444; }
              @media print { body { padding: 0; } }
            </style>
            """;

    private final ExamInfo info;

    public HtmlRenderer(ExamInfo info) {
        this.info = info;
    }

    public String renderBooklet(Booklet booklet) {
        StringBuilder html = new StringBuilder(8192);
        openDocument(html, info.course() + " - Kitapçık " + booklet.letter());
        html.append("<header>\n")
            .append("  <div class=\"booklet\">").append(booklet.letter()).append("</div>\n")
            .append("  <h1>").append(escape(info.school())).append("</h1>\n")
            .append("  <h2>").append(escape(info.course())).append(" Sınavı</h2>\n")
            .append("  <div class=\"fields\">\n")
            .append("    <div class=\"field\"><b>Adı Soyadı:</b></div>\n")
            .append("    <div class=\"field\"><b>Numara:</b></div>\n")
            .append("    <div class=\"field\"><b>Sınıf:</b></div>\n")
            .append("    <div class=\"field\"><b>Tarih:</b> ").append(escape(info.date())).append("</div>\n")
            .append("    <div class=\"field\"><b>Soru sayısı:</b> ").append(booklet.questions().size())
            .append("</div>\n")
            .append("    <div class=\"field\"><b>Puan:</b></div>\n")
            .append("  </div>\n")
            .append("</header>\n")
            .append("<ol class=\"questions\">\n");

        for (Booklet.Item item : booklet.questions()) {
            html.append("  <li><div class=\"stem\">").append(escape(item.source().text()))
                .append(" <span class=\"points\">(").append(formatPoints(item.source().points()))
                .append(" puan)</span></div>\n")
                .append("    <ol class=\"options\">\n");
            for (String option : item.options()) {
                html.append("      <li>").append(escape(option)).append("</li>\n");
            }
            html.append("    </ol>\n  </li>\n");
        }
        html.append("</ol>\n");
        closeDocument(html);
        return html.toString();
    }

    public String renderAnswerKey(List<Booklet> booklets, long seed) {
        StringBuilder html = new StringBuilder(4096);
        openDocument(html, info.course() + " - Cevap Anahtarı");
        html.append("<header>\n")
            .append("  <h1>").append(escape(info.school())).append("</h1>\n")
            .append("  <h2>").append(escape(info.course())).append(" Sınavı - Cevap Anahtarı</h2>\n")
            .append("  <p class=\"note\">Tarih: ").append(escape(info.date()))
            .append(" &middot; Tohum: ").append(seed)
            .append(" &middot; Aynı tohumla kitapçıklar birebir yeniden üretilebilir.</p>\n")
            .append("</header>\n");

        for (Booklet booklet : booklets) {
            html.append("<h3>Kitapçık ").append(booklet.letter()).append("</h3>\n<table>\n")
                .append("  <tr><th>Soru</th><th>Cevap</th><th>Puan</th><th>Bankadaki no</th>")
                .append("<th>Konu</th></tr>\n");
            List<Booklet.Item> items = booklet.questions();
            for (int i = 0; i < items.size(); i++) {
                Booklet.Item item = items.get(i);
                String topic = item.source().topic();
                html.append("  <tr><td>").append(i + 1)
                    .append("</td><td><b>").append(item.correctLetter())
                    .append("</b></td><td>").append(formatPoints(item.source().points()))
                    .append("</td><td>").append(item.source().number())
                    .append("</td><td>").append(topic == null ? "" : escape(topic))
                    .append("</td></tr>\n");
            }
            html.append("</table>\n");
        }
        closeDocument(html);
        return html.toString();
    }

    static String formatPoints(double points) {
        return points == Math.rint(points)
                ? Long.toString((long) points)
                : Double.toString(points).replace('.', ',');
    }

    static String escape(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        for (char c : text.toCharArray()) {
            switch (c) {
                case '<' -> sb.append("&lt;");
                case '>' -> sb.append("&gt;");
                case '&' -> sb.append("&amp;");
                case '"' -> sb.append("&quot;");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    private static void openDocument(StringBuilder html, String title) {
        html.append("<!DOCTYPE html>\n<html lang=\"tr\">\n<head>\n<meta charset=\"UTF-8\">\n")
            .append("<title>").append(escape(title)).append("</title>\n")
            .append(STYLE)
            .append("</head>\n<body>\n");
    }

    private static void closeDocument(StringBuilder html) {
        html.append("</body>\n</html>\n");
    }
}
