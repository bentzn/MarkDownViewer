package com.bentzn.commandline.markdownviewer;

import java.util.Locale;
import java.util.Properties;

/**
 * What the export dialog decides: the page, its margins and where the page
 * number goes. Margins are millimetres, as printers and page setups state
 * them.
 *
 * @author Claude/bentzn
 *         Generated 2026-11-12 10:55:00Z
 */
final class PdfOptions {

    /** The papers offered, with their portrait size in millimetres. */
    enum PageSize {

        A3("A3", 297f, 420f),
        A4("A4", 210f, 297f),
        A5("A5", 148f, 210f),
        LETTER("Letter", 215.9f, 279.4f),
        LEGAL("Legal", 215.9f, 355.6f);

        private final String label;
        private final float widthMm;
        private final float heightMm;


        PageSize(String label, float widthMm, float heightMm) {
            this.label = label;
            this.widthMm = widthMm;
            this.heightMm = heightMm;
        }


        @Override
        public String toString() {
            return label;
        }
    }

    /** Where across the page the number sits. */
    enum NumberAlign {

        LEFT("Left", "left"),
        CENTER("Center", "center"),
        RIGHT("Right", "right");

        private final String label;
        private final String box;


        NumberAlign(String label, String box) {
            this.label = label;
            this.box = box;
        }


        @Override
        public String toString() {
            return label;
        }
    }

    /** Which margin the number sits in. */
    enum NumberEdge {

        TOP("Top", "top"),
        BOTTOM("Bottom", "bottom");

        private final String label;
        private final String box;


        NumberEdge(String label, String box) {
            this.label = label;
            this.box = box;
        }


        @Override
        public String toString() {
            return label;
        }
    }

    private PageSize pageSize = PageSize.A4;
    private boolean landscape;

    /**
     * The size body text is set in on the page, in real points. The
     * typography's own size is a screen size and is usually far larger, so
     * the whole typography is scaled to this: every other font size keeps
     * its percentage of it, and every margin, padding and border keeps its
     * proportion to it.
     */
    private int bodyPt = 11;

    private int marginTop = 25;
    private int marginBottom = 25;
    private int marginLeft = 25;
    private int marginRight = 25;

    private boolean numberShown = true;
    private NumberEdge numberEdge = NumberEdge.BOTTOM;
    private NumberAlign numberAlign = NumberAlign.CENTER;


    float widthMm() {
        return landscape ? pageSize.heightMm : pageSize.widthMm;
    }


    float heightMm() {
        return landscape ? pageSize.widthMm : pageSize.heightMm;
    }


    /**
     * @return the name of the CSS page margin box the number goes in, such
     *         as bottom-center
     */
    String marginBox() {
        return numberEdge.box + "-" + numberAlign.box;
    }


    void load(Properties props) {
        pageSize = enumOf(PageSize.class, props.getProperty("pdf.page.size"), pageSize);
        bodyPt = integer(props.getProperty("pdf.body.pt"), bodyPt);
        landscape = bool(props.getProperty("pdf.page.landscape"), landscape);
        marginTop = integer(props.getProperty("pdf.margin.top"), marginTop);
        marginBottom = integer(props.getProperty("pdf.margin.bottom"), marginBottom);
        marginLeft = integer(props.getProperty("pdf.margin.left"), marginLeft);
        marginRight = integer(props.getProperty("pdf.margin.right"), marginRight);
        numberShown = bool(props.getProperty("pdf.number.shown"), numberShown);
        numberEdge = enumOf(NumberEdge.class, props.getProperty("pdf.number.edge"), numberEdge);
        numberAlign = enumOf(NumberAlign.class, props.getProperty("pdf.number.align"), numberAlign);
    }


    void store(Properties props) {
        props.setProperty("pdf.page.size", pageSize.name());
        props.setProperty("pdf.body.pt", String.valueOf(bodyPt));
        props.setProperty("pdf.page.landscape", String.valueOf(landscape));
        props.setProperty("pdf.margin.top", String.valueOf(marginTop));
        props.setProperty("pdf.margin.bottom", String.valueOf(marginBottom));
        props.setProperty("pdf.margin.left", String.valueOf(marginLeft));
        props.setProperty("pdf.margin.right", String.valueOf(marginRight));
        props.setProperty("pdf.number.shown", String.valueOf(numberShown));
        props.setProperty("pdf.number.edge", numberEdge.name());
        props.setProperty("pdf.number.align", numberAlign.name());
    }


    PdfOptions copy() {
        PdfOptions options = new PdfOptions();
        options.pageSize = pageSize;
        options.landscape = landscape;
        options.bodyPt = bodyPt;
        options.marginTop = marginTop;
        options.marginBottom = marginBottom;
        options.marginLeft = marginLeft;
        options.marginRight = marginRight;
        options.numberShown = numberShown;
        options.numberEdge = numberEdge;
        options.numberAlign = numberAlign;

        return options;
    }


    private static <T extends Enum<T>> T enumOf(Class<T> cls, String value, T fallback) {
        if (value == null)
            return fallback;

        try {
            return Enum.valueOf(cls, value.trim().toUpperCase(Locale.ROOT));
        }
        catch (IllegalArgumentException ex) {
            return fallback;
        }
    }


    private static int integer(String value, int fallback) {
        try {
            return Integer.parseInt(value.trim());
        }
        catch (NumberFormatException | NullPointerException ex) {
            return fallback;
        }
    }


    private static boolean bool(String value, boolean fallback) {
        if (value == null)
            return fallback;

        String trimmed = value.trim();
        if ("true".equalsIgnoreCase(trimmed))
            return true;
        if ("false".equalsIgnoreCase(trimmed))
            return false;

        return fallback;
    }


    int getBodyPt() {
        return bodyPt;
    }


    void setBodyPt(int bodyPt) {
        this.bodyPt = bodyPt;
    }


    PageSize getPageSize() {
        return pageSize;
    }


    void setPageSize(PageSize pageSize) {
        this.pageSize = pageSize;
    }


    boolean isLandscape() {
        return landscape;
    }


    void setLandscape(boolean landscape) {
        this.landscape = landscape;
    }


    int getMarginTop() {
        return marginTop;
    }


    void setMarginTop(int marginTop) {
        this.marginTop = marginTop;
    }


    int getMarginBottom() {
        return marginBottom;
    }


    void setMarginBottom(int marginBottom) {
        this.marginBottom = marginBottom;
    }


    int getMarginLeft() {
        return marginLeft;
    }


    void setMarginLeft(int marginLeft) {
        this.marginLeft = marginLeft;
    }


    int getMarginRight() {
        return marginRight;
    }


    void setMarginRight(int marginRight) {
        this.marginRight = marginRight;
    }


    boolean isNumberShown() {
        return numberShown;
    }


    void setNumberShown(boolean numberShown) {
        this.numberShown = numberShown;
    }


    NumberEdge getNumberEdge() {
        return numberEdge;
    }


    void setNumberEdge(NumberEdge numberEdge) {
        this.numberEdge = numberEdge;
    }


    NumberAlign getNumberAlign() {
        return numberAlign;
    }


    void setNumberAlign(NumberAlign numberAlign) {
        this.numberAlign = numberAlign;
    }
}
