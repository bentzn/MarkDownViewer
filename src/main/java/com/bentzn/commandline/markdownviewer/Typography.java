package com.bentzn.commandline.markdownviewer;

import java.awt.Color;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/**
 * A named set of {@link TypographyStyle}s, one per {@link MdElement}, and the
 * style sheet it renders to.
 * <p>
 * Lengths are stored for 100 % UI scaling and multiplied by the scale the
 * viewer is set to, so the whole document keeps its proportions when the
 * scaling changes. Line spacing and the markers of bullet lists are not part of
 * the style sheet: Swing ignores {@code line-height}, and the viewer paints
 * bullets itself.
 *
 * @author Claude/bentzn
 *         Generated 2026-11-12 07:01:30Z
 */
public final class Typography {

    static final String COLOR_TEXT = "#1f2328";
    static final String COLOR_MUTED = "#59636e";
    static final String COLOR_LINK = "#0969da";
    static final String COLOR_BORDER = "#d1d9e0";
    static final String COLOR_CODE_BG = "#f6f8fa";
    static final String COLOR_CODE_TEXT = "#953800";
    static final String COLOR_HEADING = "#0550ae";

    /** The bullet shapes a typography can paint, outermost level first. */
    public static final String[] ARR_BULLET_SHAPE = {"disc", "circle", "square", "none"};

    /** The markers a numbered list can be rendered with. */
    public static final String[] ARR_LIST_TYPE = {"decimal", "lower-alpha", "upper-alpha", "lower-roman",
            "upper-roman", "none"};

    private String name;
    private final Map<MdElement, TypographyStyle> mapStyle = new EnumMap<>(MdElement.class);

    /** Bullet shape per nesting level; the last entry covers deeper levels. */
    private final String[] arrBullet = {"disc", "circle", "square"};

    /** Bullet diameter as a percentage of the list item's font size. */
    private int bulletPercent = 36;


    private Typography(String name) {
        this.name = name;
        for (MdElement elem : MdElement.values()) {
            mapStyle.put(elem, new TypographyStyle());
        }
    }


    /**
     * @param family the font family body text is set in
     * @param sizePt the font size body text is set in
     * @return the typography that reproduces the viewer's built in look
     */
    public static Typography standard(String family, int sizePt) {
        Typography typo = new Typography(TypographyStore.NAME_STANDARD);

        TypographyStyle styleDoc = typo.style(MdElement.DOCUMENT);
        styleDoc.setFamily(family);
        styleDoc.setSizePt(sizePt);
        styleDoc.setColorText(Color.decode(COLOR_TEXT));
        styleDoc.setColorBack(Color.WHITE);
        styleDoc.setMarginTop(12);
        styleDoc.setMarginBottom(20);
        styleDoc.setMarginLeft(20);
        styleDoc.setMarginRight(20);

        TypographyStyle stylePara = typo.style(MdElement.PARAGRAPH);
        stylePara.setMarginBottom(10);

        int[] arrPercent = {200, 150, 125, 100, 88, 85};
        MdElement[] arrHead = {MdElement.H1, MdElement.H2, MdElement.H3, MdElement.H4, MdElement.H5,
                MdElement.H6};
        for (int i = 0; i < arrHead.length; i++) {
            TypographyStyle styleHead = typo.style(arrHead[i]);
            styleHead.setSizePercent(arrPercent[i]);
            styleHead.setBold(true);
            styleHead.setColorText(Color.decode(i == 5 ? COLOR_MUTED : COLOR_HEADING));
            styleHead.setMarginTop(18);
            styleHead.setMarginBottom(8);
            styleHead.setColorBorder(Color.decode(COLOR_BORDER));
            if (i < 2) {
                styleHead.setBorderBottom(1);
                styleHead.setPaddingBottom(4);
            }
        }

        typo.style(MdElement.LINK).setColorText(Color.decode(COLOR_LINK));
        typo.style(MdElement.EMPHASIS).setItalic(true);
        typo.style(MdElement.STRONG).setBold(true);
        typo.style(MdElement.STRIKETHROUGH).setStrike(true);

        TypographyStyle styleCode = typo.style(MdElement.CODE_INLINE);
        styleCode.setFamily("Monospaced");
        styleCode.setColorText(Color.decode(COLOR_CODE_TEXT));
        styleCode.setColorBack(Color.decode(COLOR_CODE_BG));

        TypographyStyle styleBlock = typo.style(MdElement.CODE_BLOCK);
        styleBlock.setFamily("Monospaced");
        styleBlock.setColorText(Color.decode(COLOR_TEXT));
        styleBlock.setColorBack(Color.decode(COLOR_CODE_BG));
        styleBlock.setMarginBottom(10);
        styleBlock.setPaddingTop(10);
        styleBlock.setPaddingBottom(10);
        styleBlock.setPaddingLeft(10);
        styleBlock.setPaddingRight(10);
        styleBlock.setBorderTop(1);
        styleBlock.setBorderBottom(1);
        styleBlock.setBorderLeft(1);
        styleBlock.setBorderRight(1);
        styleBlock.setColorBorder(Color.decode(COLOR_BORDER));

        TypographyStyle styleQuote = typo.style(MdElement.BLOCKQUOTE);
        styleQuote.setColorText(Color.decode(COLOR_MUTED));
        styleQuote.setMarginBottom(10);
        styleQuote.setBorderLeft(4);
        styleQuote.setColorBorder(Color.decode(COLOR_BORDER));
        styleQuote.setPaddingLeft(12);

        int indentList = Math.round(sizePt * 1.8f);
        for (MdElement elem : new MdElement[] {MdElement.LIST_BULLET, MdElement.LIST_NUMBERED}) {
            TypographyStyle styleList = typo.style(elem);
            styleList.setMarginBottom(10);
            styleList.setMarginLeft(indentList);
        }

        typo.style(MdElement.LIST_ITEM).setMarginBottom(2);
        typo.style(MdElement.TASK_ITEM).setMarginBottom(2);

        TypographyStyle styleTh = typo.style(MdElement.TABLE_HEADER);
        styleTh.setBold(true);
        styleTh.setColorBack(Color.decode(COLOR_CODE_BG));
        styleTh.setBorderTop(1);
        styleTh.setBorderBottom(1);
        styleTh.setBorderLeft(1);
        styleTh.setBorderRight(1);
        styleTh.setColorBorder(Color.decode(COLOR_BORDER));

        TypographyStyle styleTd = typo.style(MdElement.TABLE_CELL);
        styleTd.setBorderTop(1);
        styleTd.setBorderBottom(1);
        styleTd.setBorderLeft(1);
        styleTd.setBorderRight(1);
        styleTd.setColorBorder(Color.decode(COLOR_BORDER));
        styleTd.setCellPadding(6);

        typo.style(MdElement.RULE).setColorText(Color.decode(COLOR_BORDER));

        return typo;
    }


    /**
     * @param nameNew the name of the copy
     * @return an independent copy under the new name
     */
    public Typography copy(String nameNew) {
        Typography typo = new Typography(nameNew);
        for (MdElement elem : MdElement.values()) {
            typo.mapStyle.put(elem, style(elem).copy());
        }
        System.arraycopy(arrBullet, 0, typo.arrBullet, 0, arrBullet.length);
        typo.bulletPercent = bulletPercent;

        return typo;
    }


    public TypographyStyle style(MdElement elem) {
        return mapStyle.get(elem);
    }


    /**
     * @param scale the UI scaling the viewer is set to, 1.0 for 100 %
     * @return the style sheet, without the surrounding style element
     */
    public String toCss(float scale) {
        int sizeDoc = Math.max(1, Math.round(style(MdElement.DOCUMENT).getSizePt() * scale));
        StringBuilder sb = new StringBuilder();
        for (MdElement elem : MdElement.values()) {
            String decl = declarations(elem, sizeDoc, scale);
            if (!decl.isEmpty())
                sb.append(elem.getSelector()).append(" { ").append(decl).append("}");
        }

        // The viewer paints the bullets itself
        sb.append("ul { list-style-type: none; }");
        sb.append("table { margin-bottom: ").append(px(style(MdElement.PARAGRAPH).getMarginBottom(), scale))
                .append("px; }");
        sb.append("li ul, li ol { margin-bottom: 0; }");

        // Code inside a code block keeps the code block's own colours
        TypographyStyle styleBlock = style(MdElement.CODE_BLOCK);
        sb.append("pre code { font-size: ")
                .append(Math.max(1, Math.round(sizeDoc * styleBlock.getSizePercent() / 100f)))
                .append("pt; background-color: ")
                .append(styleBlock.getColorBack() == null ? "transparent"
                        : TypographyStyle.toHex(styleBlock.getColorBack()))
                .append("; ");
        if (styleBlock.getColorText() != null)
            sb.append("color: ").append(TypographyStyle.toHex(styleBlock.getColorText())).append("; ");
        sb.append("}");

        return sb.toString();
    }


    /**
     * The same typography expressed as CSS 2.1 for the PDF exporter, which
     * renders through a real CSS engine rather than Swing. Three things are
     * therefore said differently here: line spacing is a real
     * {@code line-height}, bullets are real list markers instead of the
     * shapes the viewer paints itself, and cell padding is real padding
     * instead of an HTML attribute.
     * <p>
     * The units differ too, and not in the way one would guess. Swing sets
     * {@code 27pt} in a font of size 27, which is 27 pixels on screen and
     * so 20.25 real points at 96 dpi, while it scales a CSS pixel by 4/3,
     * which makes a stored pixel one real point. The typography's font
     * sizes are therefore screen sizes and its lengths are already points.
     * <p>
     * A size that reads well on screen is not a size that prints well, so
     * the whole typography is scaled to the body size the export asks for:
     * every other font size keeps its percentage of the body, and every
     * length keeps its proportion to it.
     *
     * @param options the page, its margins and where the page number goes
     * @return the style sheet, without the surrounding style element
     */
    public String toPrintCss(PdfOptions options) {
        int bodyPt = Math.max(1, options.getBodyPt());
        float factor = bodyPt / Math.max(1f, style(MdElement.DOCUMENT).getSizePt() * 0.75f);
        StringBuilder sb = new StringBuilder();

        sb.append("@page { margin: ").append(options.getMarginTop()).append("mm ")
                .append(options.getMarginRight()).append("mm ").append(options.getMarginBottom())
                .append("mm ").append(options.getMarginLeft()).append("mm; ");
        if (options.isNumberShown()) {
            TypographyStyle styleDoc = style(MdElement.DOCUMENT);
            String family = styleDoc.getFamily();
            sb.append("@").append(options.marginBox()).append(" { content: counter(page); ");
            if (family != null) {
                String generic = cssFamily(family);
                sb.append("font-family: ")
                        .append(generic != null ? generic : "'" + family + "', sans-serif").append("; ");
            }
            sb.append("font-size: ").append(Math.max(6, Math.round(bodyPt * 0.85f))).append("pt; ");
            if (styleDoc.getColorText() != null)
                sb.append("color: ").append(TypographyStyle.toHex(styleDoc.getColorText())).append("; ");
            sb.append("} ");
        }
        sb.append("}\n");

        for (MdElement elem : MdElement.values()) {
            String decl = printDeclarations(elem, bodyPt, factor);
            if (!decl.isEmpty())
                sb.append(elem.getSelector()).append(" { ").append(decl).append("}\n");
        }

        // Real list markers, one per nesting level
        sb.append("ul { list-style-type: ").append(bulletShape(0)).append("; }\n");
        sb.append("ul ul { list-style-type: ").append(bulletShape(1)).append("; }\n");
        sb.append("ul ul ul { list-style-type: ").append(bulletShape(2)).append("; }\n");
        sb.append("li.task { list-style-type: none; }\n");

        TypographyStyle styleCell = style(MdElement.TABLE_CELL);
        sb.append("table { border-collapse: collapse; margin-bottom: ")
                .append(len(style(MdElement.PARAGRAPH).getMarginBottom(), factor)).append("pt; }\n");
        sb.append("th, td { padding: ").append(len(styleCell.getCellPadding(), factor))
                .append("pt; }\n");

        // Code blocks wrap instead of running off the page
        sb.append("pre { white-space: pre-wrap; word-wrap: break-word; }\n");
        TypographyStyle styleBlock = style(MdElement.CODE_BLOCK);
        sb.append("pre code { font-size: ")
                .append(Math.max(1, Math.round(bodyPt * styleBlock.getSizePercent() / 100f)))
                .append("pt; background-color: transparent; ");
        if (styleBlock.getColorText() != null)
            sb.append("color: ").append(TypographyStyle.toHex(styleBlock.getColorText())).append("; ");
        sb.append("}\n");

        sb.append("img { max-width: 100%; }\n");
        sb.append("h1, h2, h3, h4, h5, h6 { page-break-after: avoid; }\n");
        sb.append("pre, blockquote, table, li { page-break-inside: avoid; }\n");

        return sb.toString();
    }


    /**
     * @return every font family the typography names, logical families such
     *         as SansSerif left out; those map to a CSS generic family and
     *         need no font file
     */
    public Set<String> familiesToEmbed() {
        Set<String> setFamily = new LinkedHashSet<>();
        for (MdElement elem : MdElement.values()) {
            String family = style(elem).getFamily();
            if (family != null && cssFamily(family) == null)
                setFamily.add(family);
        }

        return setFamily;
    }


    /**
     * @param family a font family
     * @return the CSS generic family a logical Java family stands for, or
     *         null when the family names a real font
     */
    static String cssFamily(String family) {
        if ("SansSerif".equals(family) || "Dialog".equals(family))
            return "sans-serif";
        if ("Serif".equals(family))
            return "serif";
        if ("Monospaced".equals(family) || "DialogInput".equals(family))
            return "monospace";

        return null;
    }


    private String printDeclarations(MdElement elem, int bodyPt, float factor) {
        TypographyStyle style = style(elem);
        StringBuilder sb = new StringBuilder();

        if (elem.has(MdElement.Cap.FONT)) {
            String family = style.getFamily();
            if (family != null) {
                String generic = cssFamily(family);
                sb.append("font-family: ")
                        .append(generic != null ? generic : "'" + family + "', sans-serif").append("; ");
            }

            if (!elem.isInline() || style.getSizePercent() != 100 || elem == MdElement.CODE_INLINE) {
                int size = elem == MdElement.DOCUMENT ? bodyPt
                        : Math.max(1, Math.round(bodyPt * style.getSizePercent() / 100f));
                sb.append("font-size: ").append(size).append("pt; ");
            }

            sb.append("font-weight: ").append(style.isBold() ? "bold" : "normal").append("; ");
            sb.append("font-style: ").append(style.isItalic() ? "italic" : "normal").append("; ");
            sb.append("text-decoration: ")
                    .append(style.isUnderline() ? "underline" : style.isStrike() ? "line-through" : "none")
                    .append("; ");
        }

        if (elem.has(MdElement.Cap.COLOR)) {
            if (style.getColorText() != null)
                sb.append("color: ").append(TypographyStyle.toHex(style.getColorText())).append("; ");

            if (style.getColorBack() != null)
                sb.append("background-color: ").append(TypographyStyle.toHex(style.getColorBack()))
                        .append("; ");
        }

        if (elem == MdElement.DOCUMENT) {
            // The page margin does this job in print
            sb.append("margin: 0; padding: 0; ");
        }
        else if (elem.has(MdElement.Cap.BOX)) {
            boolean isList = elem == MdElement.LIST_BULLET || elem == MdElement.LIST_NUMBERED;
            sb.append("margin-top: ").append(len(style.getMarginTop(), factor)).append("pt; ");
            sb.append("margin-bottom: ").append(len(style.getMarginBottom(), factor)).append("pt; ");
            // A list's indent has to be padding, or its markers fall outside
            sb.append("margin-left: ").append(isList ? 0 : len(style.getMarginLeft(), factor))
                    .append("pt; ");
            sb.append("margin-right: ").append(len(style.getMarginRight(), factor)).append("pt; ");
            sb.append("padding-top: ").append(len(style.getPaddingTop(), factor)).append("pt; ");
            sb.append("padding-bottom: ").append(len(style.getPaddingBottom(), factor)).append("pt; ");
            sb.append("padding-left: ")
                    .append(len(isList ? style.getMarginLeft() + style.getPaddingLeft()
                            : style.getPaddingLeft(), factor))
                    .append("pt; ");
            sb.append("padding-right: ").append(len(style.getPaddingRight(), factor)).append("pt; ");
            if (style.getIndent() != 0)
                sb.append("text-indent: ").append(len(style.getIndent(), factor)).append("pt; ");
        }

        if (elem.has(MdElement.Cap.ALIGN) && style.getAlign() != null)
            sb.append("text-align: ").append(style.getAlign()).append("; ");

        if (elem.has(MdElement.Cap.LINE_SPACING))
            sb.append("line-height: ").append(String.format(Locale.ROOT, "%.2f",
                    1.2f * (1f + style.getLineSpacing()))).append("; ");

        if (elem.has(MdElement.Cap.BORDER)) {
            String hex = style.getColorBorder() == null ? "#000000"
                    : TypographyStyle.toHex(style.getColorBorder());
            printBorder(sb, "top", style.getBorderTop(), hex, factor);
            printBorder(sb, "bottom", style.getBorderBottom(), hex, factor);
            printBorder(sb, "left", style.getBorderLeft(), hex, factor);
            printBorder(sb, "right", style.getBorderRight(), hex, factor);
        }

        if (elem.has(MdElement.Cap.LIST_TYPE))
            sb.append("list-style-type: ").append(style.getListType()).append("; ");

        if (elem == MdElement.RULE) {
            String hex = style.getColorText() == null ? "#000000"
                    : TypographyStyle.toHex(style.getColorText());
            sb.append("border: none; border-top: 1pt solid ").append(hex).append("; height: 0; ");
        }

        return sb.toString();
    }


    private static void printBorder(StringBuilder sb, String side, int width, String hex,
            float factor) {
        if (width <= 0)
            return;

        sb.append("border-").append(side).append(": ").append(Math.max(1, len(width, factor)))
                .append("pt solid ").append(hex).append("; ");
    }


    /**
     * @param px     a length as the typography stores it, which Swing scales
     *               by 4/3, making it a point already
     * @param factor how much the typography is scaled to reach the body size
     *               the export asks for
     * @return the length in points on the page
     */
    private static int len(int px, float factor) {
        return Math.round(px * factor);
    }


    /**
     * @param scale the UI scaling the viewer is set to, 1.0 for 100 %
     * @return the cell padding tables are rendered with; Swing ignores CSS
     *         padding on table cells, so it goes in as an HTML attribute
     */
    public int cellPadding(float scale) {
        return px(style(MdElement.TABLE_CELL).getCellPadding(), scale);
    }


    /**
     * @param level the number of lists the list is nested in
     * @return one of disc, circle, square or none
     */
    public String bulletShape(int level) {
        return arrBullet[Math.min(Math.max(level, 0), arrBullet.length - 1)];
    }


    public void setBulletShape(int level, String shape) {
        arrBullet[Math.min(Math.max(level, 0), arrBullet.length - 1)] = shape;
    }


    public int getBulletLevels() {
        return arrBullet.length;
    }


    public int getBulletPercent() {
        return bulletPercent;
    }


    public void setBulletPercent(int bulletPercent) {
        this.bulletPercent = bulletPercent;
    }


    public String getName() {
        return name;
    }


    public void setName(String name) {
        this.name = name;
    }


    public boolean isStandard() {
        return TypographyStore.NAME_STANDARD.equals(name);
    }


    @Override
    public String toString() {
        return name;
    }


    public Properties toProperties() {
        Properties props = new Properties();
        props.setProperty("name", name);
        props.setProperty("bullet.shapes", String.join(",", arrBullet));
        props.setProperty("bullet.percent", String.valueOf(bulletPercent));
        for (MdElement elem : MdElement.values()) {
            style(elem).store(props, elem.getKey() + ".");
        }

        return props;
    }


    /**
     * Starts from the standard typography and applies whatever the file
     * holds, so a file written by an older version still loads.
     *
     * @param props  the file's contents
     * @param family the font family to fall back on
     * @param sizePt the font size to fall back on
     * @return the typography
     */
    public static Typography fromProperties(Properties props, String family, int sizePt) {
        Typography typo = standard(family, sizePt);

        String nameRead = props.getProperty("name", "").trim();
        if (!nameRead.isEmpty())
            typo.name = nameRead;

        String strShapes = props.getProperty("bullet.shapes", "").trim();
        if (!strShapes.isEmpty()) {
            String[] arrPart = strShapes.split(",");
            for (int i = 0; i < typo.arrBullet.length && i < arrPart.length; i++) {
                typo.arrBullet[i] = arrPart[i].trim();
            }
        }

        try {
            typo.bulletPercent = Integer.parseInt(props.getProperty("bullet.percent", "").trim());
        }
        catch (NumberFormatException ex) {
            // keeps the standard value
        }

        for (MdElement elem : MdElement.values()) {
            typo.style(elem).load(props, elem.getKey() + ".");
        }

        return typo;
    }


    private String declarations(MdElement elem, int sizeDoc, float scale) {
        TypographyStyle style = style(elem);
        StringBuilder sb = new StringBuilder();

        if (elem.has(MdElement.Cap.FONT)) {
            if (style.getFamily() != null)
                sb.append("font-family: '").append(style.getFamily()).append("'; ");

            if (!elem.isInline() || style.getSizePercent() != 100 || elem == MdElement.CODE_INLINE) {
                int size = elem == MdElement.DOCUMENT ? sizeDoc
                        : Math.max(1, Math.round(sizeDoc * style.getSizePercent() / 100f));
                sb.append("font-size: ").append(size).append("pt; ");
            }

            sb.append("font-weight: ").append(style.isBold() ? "bold" : "normal").append("; ");
            sb.append("font-style: ").append(style.isItalic() ? "italic" : "normal").append("; ");
            sb.append("text-decoration: ")
                    .append(style.isUnderline() ? "underline" : style.isStrike() ? "line-through" : "none")
                    .append("; ");
        }

        if (elem.has(MdElement.Cap.COLOR)) {
            if (style.getColorText() != null)
                sb.append("color: ").append(TypographyStyle.toHex(style.getColorText())).append("; ");

            if (style.getColorBack() != null)
                sb.append("background-color: ").append(TypographyStyle.toHex(style.getColorBack()))
                        .append("; ");
        }

        if (elem.has(MdElement.Cap.BOX)) {
            sb.append("margin-top: ").append(px(style.getMarginTop(), scale)).append("px; ");
            sb.append("margin-bottom: ").append(px(style.getMarginBottom(), scale)).append("px; ");
            // Swing's own style sheet indents lists through margin-left-ltr,
            // which wins over margin-left
            sb.append("margin-left-ltr: ").append(px(style.getMarginLeft(), scale)).append("px; ");
            sb.append("margin-left: ").append(px(style.getMarginLeft(), scale)).append("px; ");
            sb.append("margin-right: ").append(px(style.getMarginRight(), scale)).append("px; ");
            sb.append("padding-top: ").append(px(style.getPaddingTop(), scale)).append("px; ");
            sb.append("padding-bottom: ").append(px(style.getPaddingBottom(), scale)).append("px; ");
            sb.append("padding-left: ").append(px(style.getPaddingLeft(), scale)).append("px; ");
            sb.append("padding-right: ").append(px(style.getPaddingRight(), scale)).append("px; ");
            if (style.getIndent() != 0)
                sb.append("text-indent: ").append(px(style.getIndent(), scale)).append("px; ");
        }

        if (elem.has(MdElement.Cap.ALIGN) && style.getAlign() != null)
            sb.append("text-align: ").append(style.getAlign()).append("; ");

        if (elem.has(MdElement.Cap.BORDER)) {
            String hex = style.getColorBorder() == null ? "#000000"
                    : TypographyStyle.toHex(style.getColorBorder());
            border(sb, "top", style.getBorderTop(), hex, scale);
            border(sb, "bottom", style.getBorderBottom(), hex, scale);
            border(sb, "left", style.getBorderLeft(), hex, scale);
            border(sb, "right", style.getBorderRight(), hex, scale);
        }

        if (elem.has(MdElement.Cap.LIST_TYPE))
            sb.append("list-style-type: ").append(style.getListType()).append("; ");

        return sb.toString();
    }


    private static void border(StringBuilder sb, String side, int width, String hex, float scale) {
        if (width <= 0)
            return;

        sb.append("border-").append(side).append(": ").append(Math.max(1, px(width, scale)))
                .append("px solid ").append(hex).append("; ");
    }


    private static int px(int value, float scale) {
        return Math.round(value * scale);
    }
}
