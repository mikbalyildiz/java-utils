package io.github.mikbalyildiz.klasorduzenle;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

/**
 * Maps file extensions to category folder names.
 *
 * <p>Rules can be overridden with a properties file where each key is a category
 * and each value is a comma separated list of extensions, for example:
 * <pre>
 * Resimler=jpg,jpeg,png,heic
 * Tasarim=psd,fig,sketch
 * </pre>
 * An extension listed in the file replaces its default category.
 */
public final class CategoryRules {

    /** Category used for files whose extension matches no rule. */
    public static final String OTHER = "Diger";

    private final Map<String, String> extensionToCategory;

    private CategoryRules(Map<String, String> extensionToCategory) {
        this.extensionToCategory = extensionToCategory;
    }

    /** Returns the built-in rule set. */
    public static CategoryRules defaults() {
        Map<String, String> map = new LinkedHashMap<>();
        register(map, "Resimler", "jpg,jpeg,png,gif,bmp,webp,svg,heic,tiff,tif,ico,raw");
        register(map, "Belgeler", "pdf,doc,docx,xls,xlsx,ppt,pptx,odt,ods,odp,txt,rtf,csv,md,epub");
        register(map, "Videolar", "mp4,mkv,avi,mov,wmv,flv,webm,m4v,mpeg,mpg");
        register(map, "Muzik", "mp3,wav,flac,aac,ogg,m4a,wma,opus");
        register(map, "Arsivler", "zip,rar,7z,tar,gz,bz2,xz,tgz,iso,dmg");
        register(map, "Kodlar", "java,py,js,ts,c,cpp,h,cs,go,rs,kt,rb,php,html,css,json,xml,yml,yaml,sh,sql");
        return new CategoryRules(map);
    }

    /** Returns the defaults with the entries of the given properties file applied on top. */
    public static CategoryRules withOverrides(Path propertiesFile) throws IOException {
        Properties props = new Properties();
        try (Reader reader = Files.newBufferedReader(propertiesFile, StandardCharsets.UTF_8)) {
            props.load(reader);
        }
        CategoryRules rules = defaults();
        for (String category : props.stringPropertyNames()) {
            register(rules.extensionToCategory, category.trim(), props.getProperty(category));
        }
        return rules;
    }

    private static void register(Map<String, String> map, String category, String extensions) {
        for (String ext : extensions.split(",")) {
            String normalized = normalize(ext);
            if (!normalized.isEmpty()) {
                map.put(normalized, category);
            }
        }
    }

    private static String normalize(String ext) {
        String e = ext.trim().toLowerCase(Locale.ROOT);
        return e.startsWith(".") ? e.substring(1) : e;
    }

    /** Returns the category for a file name, or {@link #OTHER} when nothing matches. */
    public String categoryOf(String fileName) {
        String ext = extensionOf(fileName);
        return ext.isEmpty() ? OTHER : extensionToCategory.getOrDefault(ext, OTHER);
    }

    /** Returns the lower-case extension without the dot, or an empty string. */
    static String extensionOf(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if (dot <= 0 || dot == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    /** Read-only view of the active mapping. */
    public Map<String, String> asMap() {
        return Collections.unmodifiableMap(extensionToCategory);
    }
}
