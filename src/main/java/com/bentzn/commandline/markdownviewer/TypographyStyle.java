package com.bentzn.commandline.markdownviewer;

import java.awt.Color;
import java.util.Properties;

/**
 * The settings of one {@link MdElement} within one {@link Typography}. All
 * lengths are pixels at 100 % UI scaling; the renderer scales them with the
 * scaling the viewer is set to.
 *
 * @author Claude/bentzn
 *         Generated 2026-11-12 07:01:30Z
 */
public final class TypographyStyle {

    /** Font family, or null to keep the family of the surrounding text. */
    private String family;

    /** Font size in points; the document element only. */
    private int sizePt = 12;

    /** Font size as a percentage of the document's font size. */
    private int sizePercent = 100;

    private boolean bold;
    private boolean italic;
    private boolean underline;
    private boolean strike;

    /** Text colour, or null to keep the colour of the surrounding text. */
    private Color colorText;

    /** Background colour, or null for none. */
    private Color colorBack;

    private int marginTop;
    private int marginBottom;
    private int marginLeft;
    private int marginRight;

    private int paddingTop;
    private int paddingBottom;
    private int paddingLeft;
    private int paddingRight;

    /** One of left, center, right, justify, or null for the default. */
    private String align;

    /** First line indent. */
    private int indent;

    /** Extra line spacing as a fraction of the line height; 0 for none. */
    private float lineSpacing;

    private int borderTop;
    private int borderBottom;
    private int borderLeft;
    private int borderRight;
    private Color colorBorder;

    /** Space inside table cells; the table cell element only. */
    private int cellPadding = 6;

    /** The marker of a numbered list; the numbered list element only. */
    private String listType = "decimal";


    public TypographyStyle copy() {
        TypographyStyle style = new TypographyStyle();
        style.family = family;
        style.sizePt = sizePt;
        style.sizePercent = sizePercent;
        style.bold = bold;
        style.italic = italic;
        style.underline = underline;
        style.strike = strike;
        style.colorText = colorText;
        style.colorBack = colorBack;
        style.marginTop = marginTop;
        style.marginBottom = marginBottom;
        style.marginLeft = marginLeft;
        style.marginRight = marginRight;
        style.paddingTop = paddingTop;
        style.paddingBottom = paddingBottom;
        style.paddingLeft = paddingLeft;
        style.paddingRight = paddingRight;
        style.align = align;
        style.indent = indent;
        style.lineSpacing = lineSpacing;
        style.borderTop = borderTop;
        style.borderBottom = borderBottom;
        style.borderLeft = borderLeft;
        style.borderRight = borderRight;
        style.colorBorder = colorBorder;
        style.cellPadding = cellPadding;
        style.listType = listType;

        return style;
    }


    /**
     * @param props  the typography's properties
     * @param prefix the element's key followed by a dot
     */
    void store(Properties props, String prefix) {
        putStr(props, prefix + "family", family);
        props.setProperty(prefix + "size.pt", String.valueOf(sizePt));
        props.setProperty(prefix + "size.percent", String.valueOf(sizePercent));
        props.setProperty(prefix + "bold", String.valueOf(bold));
        props.setProperty(prefix + "italic", String.valueOf(italic));
        props.setProperty(prefix + "underline", String.valueOf(underline));
        props.setProperty(prefix + "strike", String.valueOf(strike));
        putStr(props, prefix + "color.text", toHex(colorText));
        putStr(props, prefix + "color.back", toHex(colorBack));
        props.setProperty(prefix + "margin", marginTop + "," + marginBottom + "," + marginLeft + ","
                + marginRight);
        props.setProperty(prefix + "padding", paddingTop + "," + paddingBottom + "," + paddingLeft + ","
                + paddingRight);
        putStr(props, prefix + "align", align);
        props.setProperty(prefix + "indent", String.valueOf(indent));
        props.setProperty(prefix + "linespacing", String.valueOf(lineSpacing));
        props.setProperty(prefix + "border", borderTop + "," + borderBottom + "," + borderLeft + ","
                + borderRight);
        putStr(props, prefix + "border.color", toHex(colorBorder));
        props.setProperty(prefix + "cellpadding", String.valueOf(cellPadding));
        putStr(props, prefix + "listtype", listType);
    }


    /**
     * Reads the keys that are present and leaves the rest at their current
     * values, so a file written by an older version still loads.
     *
     * @param props  the typography's properties
     * @param prefix the element's key followed by a dot
     */
    void load(Properties props, String prefix) {
        family = emptyToNull(props.getProperty(prefix + "family", family));
        sizePt = toInt(props.getProperty(prefix + "size.pt"), sizePt);
        sizePercent = toInt(props.getProperty(prefix + "size.percent"), sizePercent);
        bold = toBool(props.getProperty(prefix + "bold"), bold);
        italic = toBool(props.getProperty(prefix + "italic"), italic);
        underline = toBool(props.getProperty(prefix + "underline"), underline);
        strike = toBool(props.getProperty(prefix + "strike"), strike);
        colorText = toColor(props.getProperty(prefix + "color.text"), colorText);
        colorBack = toColor(props.getProperty(prefix + "color.back"), colorBack);

        int[] arrMargin = toInts(props.getProperty(prefix + "margin"),
                new int[] {marginTop, marginBottom, marginLeft, marginRight});
        marginTop = arrMargin[0];
        marginBottom = arrMargin[1];
        marginLeft = arrMargin[2];
        marginRight = arrMargin[3];

        int[] arrPadding = toInts(props.getProperty(prefix + "padding"),
                new int[] {paddingTop, paddingBottom, paddingLeft, paddingRight});
        paddingTop = arrPadding[0];
        paddingBottom = arrPadding[1];
        paddingLeft = arrPadding[2];
        paddingRight = arrPadding[3];

        align = emptyToNull(props.getProperty(prefix + "align", align));
        indent = toInt(props.getProperty(prefix + "indent"), indent);
        lineSpacing = toFloat(props.getProperty(prefix + "linespacing"), lineSpacing);

        int[] arrBorder = toInts(props.getProperty(prefix + "border"),
                new int[] {borderTop, borderBottom, borderLeft, borderRight});
        borderTop = arrBorder[0];
        borderBottom = arrBorder[1];
        borderLeft = arrBorder[2];
        borderRight = arrBorder[3];

        colorBorder = toColor(props.getProperty(prefix + "border.color"), colorBorder);
        cellPadding = toInt(props.getProperty(prefix + "cellpadding"), cellPadding);

        String strList = emptyToNull(props.getProperty(prefix + "listtype", listType));
        if (strList != null)
            listType = strList;
    }


    /**
     * @param color the colour, or null
     * @return the colour as {@code #rrggbb}, or null
     */
    static String toHex(Color color) {
        if (color == null)
            return null;

        return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
    }


    private static void putStr(Properties props, String key, String value) {
        props.setProperty(key, value == null ? "" : value);
    }


    private static String emptyToNull(String value) {
        if (value == null)
            return null;

        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }


    private static int toInt(String value, int fallback) {
        try {
            return Integer.parseInt(value.trim());
        }
        catch (NumberFormatException | NullPointerException ex) {
            return fallback;
        }
    }


    private static float toFloat(String value, float fallback) {
        try {
            return Float.parseFloat(value.trim());
        }
        catch (NumberFormatException | NullPointerException ex) {
            return fallback;
        }
    }


    private static boolean toBool(String value, boolean fallback) {
        if (value == null)
            return fallback;

        String trimmed = value.trim();
        if ("true".equalsIgnoreCase(trimmed))
            return true;
        if ("false".equalsIgnoreCase(trimmed))
            return false;

        return fallback;
    }


    private static Color toColor(String value, Color fallback) {
        if (value == null)
            return fallback;

        String trimmed = value.trim();
        if (trimmed.isEmpty())
            return null;

        try {
            return Color.decode(trimmed);
        }
        catch (NumberFormatException ex) {
            return fallback;
        }
    }


    private static int[] toInts(String value, int[] arrFallback) {
        if (value == null)
            return arrFallback;

        String[] arrPart = value.split(",");
        if (arrPart.length != arrFallback.length)
            return arrFallback;

        int[] arrOut = new int[arrPart.length];
        for (int i = 0; i < arrPart.length; i++) {
            arrOut[i] = toInt(arrPart[i], arrFallback[i]);
        }

        return arrOut;
    }


    public String getFamily() {
        return family;
    }


    public void setFamily(String family) {
        this.family = family;
    }


    public int getSizePt() {
        return sizePt;
    }


    public void setSizePt(int sizePt) {
        this.sizePt = sizePt;
    }


    public int getSizePercent() {
        return sizePercent;
    }


    public void setSizePercent(int sizePercent) {
        this.sizePercent = sizePercent;
    }


    public boolean isBold() {
        return bold;
    }


    public void setBold(boolean bold) {
        this.bold = bold;
    }


    public boolean isItalic() {
        return italic;
    }


    public void setItalic(boolean italic) {
        this.italic = italic;
    }


    public boolean isUnderline() {
        return underline;
    }


    public void setUnderline(boolean underline) {
        this.underline = underline;
    }


    public boolean isStrike() {
        return strike;
    }


    public void setStrike(boolean strike) {
        this.strike = strike;
    }


    public Color getColorText() {
        return colorText;
    }


    public void setColorText(Color colorText) {
        this.colorText = colorText;
    }


    public Color getColorBack() {
        return colorBack;
    }


    public void setColorBack(Color colorBack) {
        this.colorBack = colorBack;
    }


    public int getMarginTop() {
        return marginTop;
    }


    public void setMarginTop(int marginTop) {
        this.marginTop = marginTop;
    }


    public int getMarginBottom() {
        return marginBottom;
    }


    public void setMarginBottom(int marginBottom) {
        this.marginBottom = marginBottom;
    }


    public int getMarginLeft() {
        return marginLeft;
    }


    public void setMarginLeft(int marginLeft) {
        this.marginLeft = marginLeft;
    }


    public int getMarginRight() {
        return marginRight;
    }


    public void setMarginRight(int marginRight) {
        this.marginRight = marginRight;
    }


    public int getPaddingTop() {
        return paddingTop;
    }


    public void setPaddingTop(int paddingTop) {
        this.paddingTop = paddingTop;
    }


    public int getPaddingBottom() {
        return paddingBottom;
    }


    public void setPaddingBottom(int paddingBottom) {
        this.paddingBottom = paddingBottom;
    }


    public int getPaddingLeft() {
        return paddingLeft;
    }


    public void setPaddingLeft(int paddingLeft) {
        this.paddingLeft = paddingLeft;
    }


    public int getPaddingRight() {
        return paddingRight;
    }


    public void setPaddingRight(int paddingRight) {
        this.paddingRight = paddingRight;
    }


    public String getAlign() {
        return align;
    }


    public void setAlign(String align) {
        this.align = align;
    }


    public int getIndent() {
        return indent;
    }


    public void setIndent(int indent) {
        this.indent = indent;
    }


    public float getLineSpacing() {
        return lineSpacing;
    }


    public void setLineSpacing(float lineSpacing) {
        this.lineSpacing = lineSpacing;
    }


    public int getBorderTop() {
        return borderTop;
    }


    public void setBorderTop(int borderTop) {
        this.borderTop = borderTop;
    }


    public int getBorderBottom() {
        return borderBottom;
    }


    public void setBorderBottom(int borderBottom) {
        this.borderBottom = borderBottom;
    }


    public int getBorderLeft() {
        return borderLeft;
    }


    public void setBorderLeft(int borderLeft) {
        this.borderLeft = borderLeft;
    }


    public int getBorderRight() {
        return borderRight;
    }


    public void setBorderRight(int borderRight) {
        this.borderRight = borderRight;
    }


    public Color getColorBorder() {
        return colorBorder;
    }


    public void setColorBorder(Color colorBorder) {
        this.colorBorder = colorBorder;
    }


    public int getCellPadding() {
        return cellPadding;
    }


    public void setCellPadding(int cellPadding) {
        this.cellPadding = cellPadding;
    }


    public String getListType() {
        return listType;
    }


    public void setListType(String listType) {
        this.listType = listType;
    }
}
