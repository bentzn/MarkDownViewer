package com.bentzn.commandline.markdownviewer;

import java.util.EnumSet;
import java.util.Set;

/**
 * The Markdown constructs a typography can style, in the order they are
 * offered in the typography dialog. Each one names the CSS selector it is
 * rendered through and the settings that have an effect on it; Swing's
 * HTMLEditorKit honours only a subset of CSS, and the capability sets keep
 * the dialog from offering settings that would do nothing.
 *
 * @author Claude/bentzn
 *         Generated 2026-11-12 07:01:30Z
 */
public enum MdElement {

    DOCUMENT("Document", "body", "document", Caps.DOCUMENT),
    PARAGRAPH("Paragraph", "p", "paragraph", Caps.BLOCK),
    H1("Heading 1", "h1", "h1", Caps.BLOCK),
    H2("Heading 2", "h2", "h2", Caps.BLOCK),
    H3("Heading 3", "h3", "h3", Caps.BLOCK),
    H4("Heading 4", "h4", "h4", Caps.BLOCK),
    H5("Heading 5", "h5", "h5", Caps.BLOCK),
    H6("Heading 6", "h6", "h6", Caps.BLOCK),
    LINK("Link", "a", "link", Caps.INLINE),
    EMPHASIS("Emphasis", "em", "emphasis", Caps.INLINE),
    STRONG("Strong", "strong", "strong", Caps.INLINE),
    STRIKETHROUGH("Strikethrough", "s", "strikethrough", Caps.INLINE),
    CODE_INLINE("Inline code", "code", "code_inline", Caps.INLINE),
    CODE_BLOCK("Code block", "pre", "code_block", Caps.CODE_BLOCK),
    BLOCKQUOTE("Blockquote", "blockquote", "blockquote", Caps.BLOCK),
    LIST_BULLET("Bullet list", "ul", "list_bullet", Caps.LIST_BULLET),
    LIST_NUMBERED("Numbered list", "ol", "list_numbered", Caps.LIST_NUMBERED),
    LIST_ITEM("List item", "li", "list_item", Caps.LIST_ITEM),
    TASK_ITEM("Task item", "li.task", "task_item", Caps.LIST_ITEM),
    TABLE_HEADER("Table header", "th", "table_header", Caps.TABLE_HEADER),
    TABLE_CELL("Table cell", "td", "table_cell", Caps.TABLE_CELL),
    RULE("Rule", "hr", "rule", Caps.RULE);

    /** A setting that has an effect on an element. */
    public enum Cap {

        /** Font family, size, weight, slant and decoration. */
        FONT,

        /** Text and background colour. */
        COLOR,

        /** Margins, padding and first line indent. */
        BOX,

        /** Horizontal text alignment. */
        ALIGN,

        /** Extra space between the wrapped lines of a paragraph. */
        LINE_SPACING,

        /** Border width per side and border colour. */
        BORDER,

        /** Space inside table cells; applies to the whole table. */
        CELL_PADDING,

        /** The marker of a numbered list. */
        LIST_TYPE,

        /** The marker of a bullet list, painted by the viewer itself. */
        BULLETS;
    }

    private final String label;
    private final String selector;
    private final String key;
    private final Set<Cap> setCap;


    MdElement(String label, String selector, String key, Set<Cap> setCap) {
        this.label = label;
        this.selector = selector;
        this.key = key;
        this.setCap = setCap;
    }


    /**
     * @param key the key a typography file stores this element under
     * @return the element, or null when the key is unknown
     */
    public static MdElement byKey(String key) {
        for (MdElement elem : values()) {
            if (elem.key.equals(key))
                return elem;
        }

        return null;
    }


    /**
     * @return true when the element is rendered inside a line of text, so a
     *         font size of its own would override the size of the heading or
     *         paragraph it sits in
     */
    public boolean isInline() {
        return this == LINK || this == EMPHASIS || this == STRONG || this == STRIKETHROUGH
                || this == CODE_INLINE;
    }


    public boolean has(Cap cap) {
        return setCap.contains(cap);
    }


    public String getLabel() {
        return label;
    }


    public String getSelector() {
        return selector;
    }


    public String getKey() {
        return key;
    }


    @Override
    public String toString() {
        return label;
    }


    /**
     * Holder for the capability sets. Enum constants are initialised before
     * the enum's own static fields, so the sets cannot live in MdElement
     * itself.
     */
    private static final class Caps {

        static final Set<Cap> DOCUMENT = EnumSet.of(Cap.FONT, Cap.COLOR, Cap.BOX, Cap.LINE_SPACING);

        static final Set<Cap> BLOCK = EnumSet.of(Cap.FONT, Cap.COLOR, Cap.BOX, Cap.ALIGN, Cap.LINE_SPACING,
                Cap.BORDER);

        static final Set<Cap> INLINE = EnumSet.of(Cap.FONT, Cap.COLOR);

        /**
         * Code blocks are laid out line by line, so Swing applies no line
         * spacing to them.
         */
        static final Set<Cap> CODE_BLOCK = EnumSet.of(Cap.FONT, Cap.COLOR, Cap.BOX, Cap.BORDER);

        static final Set<Cap> LIST_BULLET = EnumSet.of(Cap.FONT, Cap.COLOR, Cap.BOX, Cap.BULLETS);

        static final Set<Cap> LIST_NUMBERED = EnumSet.of(Cap.FONT, Cap.COLOR, Cap.BOX, Cap.LIST_TYPE);

        static final Set<Cap> LIST_ITEM = EnumSet.of(Cap.FONT, Cap.COLOR, Cap.BOX, Cap.ALIGN,
                Cap.LINE_SPACING);

        /** Swing ignores CSS margins and padding on table cells. */
        static final Set<Cap> TABLE_HEADER = EnumSet.of(Cap.FONT, Cap.COLOR, Cap.ALIGN, Cap.LINE_SPACING,
                Cap.BORDER);

        static final Set<Cap> TABLE_CELL = EnumSet.of(Cap.FONT, Cap.COLOR, Cap.ALIGN, Cap.LINE_SPACING,
                Cap.BORDER, Cap.CELL_PADDING);

        static final Set<Cap> RULE = EnumSet.of(Cap.COLOR, Cap.BOX);


        private Caps() {
        }
    }
}
