package com.bentzn.commandline.markdownviewer;

import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Finds the TrueType files of a font family, so that the PDF exporter can
 * embed the font the typography actually names instead of falling back on
 * one of the fonts every PDF reader has.
 * <p>
 * Java gives no way to ask for the file a font was loaded from, so the font
 * directories are searched by file name first and the candidates are then
 * confirmed by reading the family out of the file itself. A family that is
 * not found simply is not embedded.
 *
 * @author Claude/bentzn
 *         Generated 2026-11-12 10:40:00Z
 */
final class FontFinder {

    /** One file of a family: the file and the weight and slant it holds. */
    static final class Face {

        private final File file;
        private final int weight;
        private final boolean italic;


        Face(File file, int weight, boolean italic) {
            this.file = file;
            this.weight = weight;
            this.italic = italic;
        }


        File getFile() {
            return file;
        }


        int getWeight() {
            return weight;
        }


        boolean isItalic() {
            return italic;
        }
    }

    private static final Map<String, List<Face>> MAP_CACHE = new HashMap<>();


    private FontFinder() {
    }


    /**
     * @param family the family as the typography names it
     * @return its files, at most one per weight and slant; empty when the
     *         family is not installed as a TrueType file
     */
    static synchronized List<Face> find(String family) {
        List<Face> lstCached = MAP_CACHE.get(family);
        if (lstCached != null)
            return lstCached;

        List<Face> lstFace = search(family);
        MAP_CACHE.put(family, lstFace);

        return lstFace;
    }


    private static List<Face> search(String family) {
        String keyFamily = key(family);
        List<Face> lstFace = new ArrayList<>();
        boolean hasRegular = false;
        boolean hasBold = false;
        boolean hasItalic = false;
        boolean hasBoldItalic = false;

        for (Path dir : directories()) {
            if (!Files.isDirectory(dir))
                continue;

            try (Stream<Path> stream = Files.walk(dir, 6)) {
                for (Path path : stream.filter(FontFinder::isTrueType).toList()) {
                    String name = path.getFileName().toString();
                    String keyName = key(name.substring(0, name.lastIndexOf('.')));
                    if (!keyName.startsWith(keyFamily))
                        continue;

                    if (!isFamily(path.toFile(), family))
                        continue;

                    String tail = keyName.substring(keyFamily.length());
                    boolean italic = tail.contains("italic") || tail.contains("oblique");
                    boolean bold = tail.contains("bold") || tail.contains("black")
                            || tail.contains("heavy");

                    if (bold && italic && !hasBoldItalic) {
                        lstFace.add(new Face(path.toFile(), 700, true));
                        hasBoldItalic = true;
                    }
                    else if (bold && !italic && !hasBold) {
                        lstFace.add(new Face(path.toFile(), 700, false));
                        hasBold = true;
                    }
                    else if (italic && !bold && !hasItalic) {
                        lstFace.add(new Face(path.toFile(), 400, true));
                        hasItalic = true;
                    }
                    else if (!bold && !italic && !hasRegular && isPlain(tail)) {
                        lstFace.add(new Face(path.toFile(), 400, false));
                        hasRegular = true;
                    }
                }
            }
            catch (IOException | RuntimeException ex) {
                System.out.println("Failed to search " + dir + ": " + ex.getMessage());
            }
        }

        return lstFace;
    }


    /**
     * @param tail what follows the family in the file name
     * @return true when it names no variant worth skipping, so that
     *         Condensed or Narrow cuts are not taken for the regular one
     */
    private static boolean isPlain(String tail) {
        return tail.isEmpty() || "regular".equals(tail) || "book".equals(tail) || "roman".equals(tail);
    }


    private static boolean isTrueType(Path path) {
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        return name.endsWith(".ttf") && Files.isRegularFile(path);
    }


    /**
     * @param file   a font file
     * @param family the family it is expected to hold
     * @return true when the file really is that family; the file name alone
     *         is not evidence
     */
    private static boolean isFamily(File file, String family) {
        try {
            return Font.createFont(Font.TRUETYPE_FONT, file).getFamily(Locale.ROOT)
                    .equalsIgnoreCase(family);
        }
        catch (Exception ex) {
            return false;
        }
    }


    private static List<Path> directories() {
        String home = System.getProperty("user.home");
        List<Path> lstDir = new ArrayList<>();
        lstDir.add(Path.of(home, ".fonts"));
        lstDir.add(Path.of(home, ".local", "share", "fonts"));
        lstDir.add(Path.of("/usr/share/fonts"));
        lstDir.add(Path.of("/usr/local/share/fonts"));

        String java = System.getProperty("java.home");
        if (java != null)
            lstDir.add(Path.of(java, "lib", "fonts"));

        return lstDir;
    }


    /**
     * @param name a family or file name
     * @return it in lower case with everything but letters and digits taken
     *         out, so that "Liberation Sans" matches LiberationSans-Bold
     */
    private static String key(String name) {
        StringBuilder sb = new StringBuilder();
        String lower = name.toLowerCase(Locale.ROOT);
        for (int i = 0; i < lower.length(); i++) {
            char chr = lower.charAt(i);
            if (Character.isLetterOrDigit(chr))
                sb.append(chr);
        }

        return sb.toString();
    }
}
