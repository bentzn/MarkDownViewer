package com.bentzn.commandline.markdownviewer;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.openhtmltopdf.outputdevice.helper.BaseRendererBuilder.FontStyle;
import com.openhtmltopdf.outputdevice.helper.BaseRendererBuilder.PageSizeUnits;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;

/**
 * Writes the current document to PDF in the typography it is shown in. The
 * PDF is rendered by a CSS engine rather than by Swing, so the text stays
 * text: it can be selected, searched and copied, and line spacing, list
 * markers and table padding are rendered properly rather than approximated.
 * <p>
 * The engine parses the document as XML. Markdown may carry raw HTML
 * through, which need not be well formed, so unclosed void elements are
 * closed first and, if the document still will not parse, it is rendered
 * again with its raw HTML shown as text rather than obeyed.
 *
 * @author Claude/bentzn
 *         Generated 2026-11-12 10:40:00Z
 */
final class PdfExporter {

    /**
     * A void element with its attributes. The attribute part takes quoted
     * values whole, so that a {@code >} inside one is not mistaken for the
     * end of the tag.
     */
    private static final Pattern PAT_VOID = Pattern.compile(
            "<(br|hr|img|input|meta|link|col|area|base|embed|param|source|track|wbr)"
                    + "((?:[^<>\"']|\"[^\"]*\"|'[^']*')*?)/?>",
            Pattern.CASE_INSENSITIVE);


    private PdfExporter() {
    }


    /**
     * @param markdown the Markdown source
     * @param typo     the typography the document is set in
     * @param fileMd   the Markdown file, so that its images and links
     *                 resolve
     * @param filePdf  where to write
     * @param options  the page, its margins and the page number
     * @throws IOException when the document cannot be rendered or written
     */
    static void export(String markdown, Typography typo, File fileMd, File filePdf,
            PdfOptions options) throws IOException {
        // Its own converter: the viewer's runs on the event dispatch thread
        MarkdownHtml mdHtml = new MarkdownHtml();
        String baseUri = fileMd.getAbsoluteFile().getParentFile().toURI().toString();
        Path pathTemp = Files.createTempFile("markdown-viewer", ".pdf");

        try {
            try {
                render(closeVoidTags(mdHtml.toPrintHtml(markdown, typo, options, false)), typo, options,
                        baseUri, pathTemp);
            }
            catch (IOException | RuntimeException ex) {
                // Raw HTML in the file is not well formed; show it as text
                System.out.println("Rendering with raw HTML failed, escaping it: " + ex.getMessage());
                render(mdHtml.toPrintHtml(markdown, typo, options, true), typo, options, baseUri, pathTemp);
            }

            Files.createDirectories(filePdf.getAbsoluteFile().toPath().getParent());
            Files.move(pathTemp, filePdf.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        finally {
            Files.deleteIfExists(pathTemp);
        }
    }


    private static void render(String html, Typography typo, PdfOptions options, String baseUri,
            Path pathOut) throws IOException {
        PdfRendererBuilder builder = new PdfRendererBuilder();
        builder.useDefaultPageSize(options.widthMm(), options.heightMm(), PageSizeUnits.MM);
        embedFonts(builder, typo);
        builder.withHtmlContent(html, baseUri);

        try (OutputStream out = Files.newOutputStream(pathOut)) {
            builder.toStream(out);
            builder.run();
        }
    }


    /**
     * Hands the renderer the font files of every family the typography
     * names. A family that is not installed as a TrueType file is left to
     * the style sheet's generic family.
     */
    private static void embedFonts(PdfRendererBuilder builder, Typography typo) {
        for (String family : typo.familiesToEmbed()) {
            List<FontFinder.Face> lstFace = FontFinder.find(family);
            if (lstFace.isEmpty()) {
                System.out.println("No font file found for " + family + "; using a generic family");
                continue;
            }

            for (FontFinder.Face face : lstFace) {
                builder.useFont(face.getFile(), family, face.getWeight(),
                        face.isItalic() ? FontStyle.ITALIC : FontStyle.NORMAL, true);
            }
        }
    }


    /**
     * @param html the rendered document
     * @return the same with every void element closed, so that raw HTML
     *         such as {@code <br>} does not stop the XML parser
     */
    static String closeVoidTags(String html) {
        Matcher matcher = PAT_VOID.matcher(html);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            String attr = matcher.group(2) == null ? "" : matcher.group(2);
            matcher.appendReplacement(sb,
                    Matcher.quoteReplacement("<" + matcher.group(1) + attr + "/>"));
        }
        matcher.appendTail(sb);

        return sb.toString();
    }


    /**
     * @param fileMd the Markdown file
     * @return the PDF file to offer for it, beside it and with its name
     */
    static File suggest(File fileMd) {
        String name = fileMd.getName();
        int dot = name.lastIndexOf('.');
        if (dot > 0)
            name = name.substring(0, dot);

        return new File(fileMd.getAbsoluteFile().getParentFile(), name + ".pdf");
    }
}
