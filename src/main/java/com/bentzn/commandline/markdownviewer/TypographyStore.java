package com.bentzn.commandline.markdownviewer;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;

/**
 * Reads and writes the typographies in
 * {@code ~/.markdown-viewer/typographies}, one properties file per
 * typography. A failure is logged, not shown; the viewer falls back on the
 * standard typography.
 *
 * @author Claude/bentzn
 *         Generated 2026-11-12 07:01:30Z
 */
public final class TypographyStore {

    /** The name of the typography that reproduces the built in look. */
    public static final String NAME_STANDARD = "Standard";

    private static final Path PATH_DIR = Path.of(System.getProperty("user.home"), ".markdown-viewer",
            "typographies");


    private TypographyStore() {
    }


    /**
     * @param family the font family to fall back on
     * @param sizePt the font size to fall back on
     * @return every stored typography, the standard one first and the rest by
     *         name; the standard one is added when no file holds it
     */
    public static List<Typography> load(String family, int sizePt) {
        List<Typography> lstTypo = new ArrayList<>();
        if (Files.isDirectory(PATH_DIR)) {
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(PATH_DIR, "*.properties")) {
                for (Path path : stream) {
                    Typography typo = read(path, family, sizePt);
                    if (typo != null)
                        lstTypo.add(typo);
                }
            }
            catch (IOException | RuntimeException ex) {
                System.out.println("Failed to list " + PATH_DIR + ": " + ex.getMessage());
            }
        }

        lstTypo.sort((a, b) -> {
            if (a.isStandard() != b.isStandard())
                return a.isStandard() ? -1 : 1;

            return a.getName().compareToIgnoreCase(b.getName());
        });

        if (lstTypo.isEmpty() || !lstTypo.get(0).isStandard())
            lstTypo.add(0, Typography.standard(family, sizePt));

        return lstTypo;
    }


    /**
     * Writes every typography and removes the files of the ones that are
     * gone.
     *
     * @param lstTypo the typographies to keep
     */
    public static void saveAll(List<Typography> lstTypo) {
        try {
            Files.createDirectories(PATH_DIR);
        }
        catch (IOException | RuntimeException ex) {
            System.out.println("Failed to create " + PATH_DIR + ": " + ex.getMessage());
            return;
        }

        Set<String> setKeep = new HashSet<>();
        for (Typography typo : lstTypo) {
            String fileName = slug(typo.getName()) + ".properties";
            setKeep.add(fileName);
            Path path = PATH_DIR.resolve(fileName);
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                typo.toProperties().store(writer, "MarkdownViewer typography");
            }
            catch (IOException | RuntimeException ex) {
                System.out.println("Failed to write " + path + ": " + ex.getMessage());
            }
        }

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(PATH_DIR, "*.properties")) {
            for (Path path : stream) {
                if (!setKeep.contains(path.getFileName().toString()))
                    Files.deleteIfExists(path);
            }
        }
        catch (IOException | RuntimeException ex) {
            System.out.println("Failed to clean " + PATH_DIR + ": " + ex.getMessage());
        }
    }


    private static Typography read(Path path, String family, int sizePt) {
        Properties props = new Properties();
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            props.load(reader);
        }
        catch (IOException | RuntimeException ex) {
            System.out.println("Failed to read " + path + ": " + ex.getMessage());
            return null;
        }

        return Typography.fromProperties(props, family, sizePt);
    }


    /**
     * @param name a typography name
     * @return the name reduced to the characters a file name may hold
     */
    private static String slug(String name) {
        StringBuilder sb = new StringBuilder();
        String lower = name.toLowerCase(Locale.ROOT);
        for (int i = 0; i < lower.length(); i++) {
            char chr = lower.charAt(i);
            sb.append(Character.isLetterOrDigit(chr) ? chr : '_');
        }

        String slug = sb.toString();
        return slug.isEmpty() ? "typography" : slug;
    }
}
