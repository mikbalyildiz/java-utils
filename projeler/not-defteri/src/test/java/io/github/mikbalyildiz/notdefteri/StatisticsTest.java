package io.github.mikbalyildiz.notdefteri;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StatisticsTest {

    @Test
    void basicStatistics() {
        List<Double> values = List.of(2.0, 4.0, 4.0, 4.0, 5.0, 5.0, 7.0, 9.0);
        assertEquals(5.0, Statistics.mean(values), 1e-9);
        assertEquals(4.5, Statistics.median(values), 1e-9);
        assertEquals(2.0, Statistics.standardDeviation(values), 1e-9);
        assertEquals(5.0, Statistics.median(List.of(9.0, 1.0, 5.0)), 1e-9);
    }

    @Test
    void classStatisticsFromResults() {
        CsvReader.Table table = CsvReader.parse(
                "no;ad;soyad;vize;final\n1;A;A;90;90\n2;B;B;50;50\n3;C;C;40;40\n");
        Evaluator ev = new Evaluator(Weights.defaults(), GradeScale.defaults(), 50, 50);
        Statistics s = Statistics.of(ev.evaluateAll(table.students()), GradeScale.defaults());

        assertEquals(3, s.count());
        assertEquals(60.0, s.mean(), 1e-9);
        assertEquals(50.0, s.median(), 1e-9);
        assertEquals(90.0, s.highest(), 1e-9);
        assertEquals(40.0, s.lowest(), 1e-9);
        assertEquals(2, s.passedCount());
        assertEquals(200.0 / 3, s.passRate(), 1e-9);
        assertEquals(1, s.letterCounts().get("AA"));
        assertEquals(1, s.letterCounts().get("FD"));
        assertEquals(1, s.letterCounts().get("FF"));
        assertEquals(0, s.letterCounts().get("BB"));
    }

    @Test
    void endToEndRunProducesAllReports(@TempDir Path dir) throws Exception {
        Path input = dir.resolve("sinif.csv");
        Files.writeString(input, "no;ad;soyad;vize;final\n1;Ayşe;Yılmaz;70;80\n2;Ali;Kaya;30;40\n",
                StandardCharsets.UTF_8);
        Path csv = dir.resolve("rapor.csv");
        Path html = dir.resolve("rapor.html");
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);

        int code = Main.run(new String[] {input.toString(), "--cikti", csv.toString(), "--html", html.toString()},
                out, out);

        assertEquals(0, code);
        String console = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(console.contains("Ayşe Yılmaz"));
        assertTrue(console.contains("Harf dağılımı"));
        assertTrue(Files.readString(csv).contains("1;Ayşe;Yılmaz;70;80;76,00;CB;Geçti;"));
        assertTrue(Files.readString(html).contains("<td class=\"text\">Ayşe Yılmaz</td>"));
    }
}
