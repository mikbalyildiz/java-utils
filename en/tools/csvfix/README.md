# csvfix

[Türkçe](../../../tr/araclar/csvfix/README.md)

Fixes CSV files whose Turkish letters turn into `Ä±`, `Ã¼` or `?` on the way
between Excel and other programs. One Java file, no build and no
dependencies: Java 17 or later runs it straight from the source.

## Why it happens

Turkish Excel saves "CSV" as Windows-1254 with `;` between values, and it
opens UTF-8 files correctly only when they start with a BOM. Most other
tools (databases, Python, web apps) write and expect UTF-8 with `,`. A file
made by one side looks broken on the other.

## Use

```sh
# A file exported from a web app or database, to open in Excel:
java CsvFix.java export.csv              # writes export-excel.csv

# A file saved by Excel, to import into a database or a script:
java CsvFix.java --standard grades.csv   # writes grades-utf8.csv

# Just look:
java CsvFix.java --info grades.csv
# grades.csv: Windows-1254, separator ';', 42 rows, 6 columns
```

| Option | Meaning |
| --- | --- |
| `--excel` | UTF-8 with BOM, `;`, CRLF: for Turkish Excel (default) |
| `--standard` | UTF-8, `,`, LF: for databases and other tools |
| `--info` | report the detected encoding, separator and size only |
| `--trim` | remove spaces around every value |
| `-o FILE` | output file name, `-` for standard output |

The encoding (UTF-8 with or without BOM, or Windows-1254) and the separator
(`,`, `;` or tab) are detected. Quoted values with separators, quotes and
line breaks inside them are kept intact.

## Tests

```sh
sh test/run.sh
```
