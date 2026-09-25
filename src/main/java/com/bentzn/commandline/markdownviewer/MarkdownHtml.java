package com.bentzn.commandline.markdownviewer;

import java.awt.Font;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.commonmark.Extension;
import org.commonmark.ext.autolink.AutolinkExtension;
import org.commonmark.ext.gfm.strikethrough.Strikethrough;
import org.commonmark.ext.gfm.strikethrough.StrikethroughExtension;
import org.commonmark.ext.gfm.tables.TableBlock;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.ext.task.list.items.TaskListItemMarker;
import org.commonmark.ext.task.list.items.TaskListItemsExtension;
import org.commonmark.node.ListItem;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.NodeRenderer;
import org.commonmark.renderer.html.HtmlNodeRendererContext;
import org.commonmark.renderer.html.HtmlRenderer;

/**
 * Converts GitHub flavoured Markdown to the HTML 3.2 dialect that Swing's
 * HTMLEditorKit understands, with an embedded style sheet.
 * <p>
 * Two GFM constructs are rendered differently from the reference output
 * because Swing does not support the reference form: strikethrough is
 * {@code <s>} instead of {@code <del>}, and task list markers are ballot box
 * characters instead of live {@code <input>} check boxes.
 *
 * @author Claude/bentzn
 */
public final class MarkdownHtml {

    private static final String COLOR_TEXT = "#1f2328";
    private static final String COLOR_MUTED = "#59636e";
    private static final String COLOR_LINK = "#0969da";
    private static final String COLOR_BORDER = "#d1d9e0";
    private static final String COLOR_CODE_BG = "#f6f8fa";
    private static final String COLOR_CODE_TEXT = "#953800";
    private static final String COLOR_HEADING = "#0550ae";

    private final Parser parser;
    private final HtmlRenderer renderer;


    public MarkdownHtml() {
        List<Extension> lstExt = List.of(
                TablesExtension.create(),
                StrikethroughExtension.create(),
                AutolinkExtension.create(),
                TaskListItemsExtension.create());

        parser = Parser.builder().extensions(lstExt).build();

        // Factories added before the extensions win over the extensions' own renderers
        renderer = HtmlRenderer.builder()
                .percentEncodeUrls(true)
                .nodeRendererFactory(StrikeRenderer::new)
                .nodeRendererFactory(TaskMarkerRenderer::new)
                .attributeProviderFactory(ctx -> MarkdownHtml::setAttributes)
                .extensions(lstExt)
                .build();
    }


    /**
     * @param markdown the Markdown source
     * @param fontBase the font body text is set in; headings and code scale
     *                 from its size
     * @return a complete HTML document with an embedded style sheet
     */
    public String toHtml(String markdown, Font fontBase) {
        String body = renderer.render(parser.parse(markdown));
        return "<html><head><style type=\"text/css\">" + css(fontBase) + "</style></head><body>"
                + body + "</body></html>";
    }


    /**
     * Swing ignores CSS cell spacing, so tables get it as HTML 3.2 attributes.
     * Task list items are marked so the viewer paints no bullet for them; the
     * ballot box takes its place.
     */
    private static void setAttributes(Node node, String tagName, Map<String, String> mapAttr) {
        if (node instanceof TableBlock) {
            mapAttr.put("cellspacing", "0");
            mapAttr.put("cellpadding", "6");
        }
        else if (node instanceof ListItem && isTaskItem((ListItem) node))
            mapAttr.put("class", "task");
    }


    private static boolean isTaskItem(ListItem item) {
        Node nodeFirst = item.getFirstChild();
        if (nodeFirst instanceof TaskListItemMarker)
            return true;

        return nodeFirst != null && nodeFirst.getFirstChild() instanceof TaskListItemMarker;
    }


    private static String css(Font fontBase) {
        int sizeBase = fontBase.getSize();
        String family = fontBase.getFamily();
        long indentList = Math.round(sizeBase * 1.8);

        return "body { font-family: '" + family + "'; font-size: " + sizeBase + "pt; color: " + COLOR_TEXT
                + "; background-color: #ffffff; margin: 12px 20px 20px 20px; }"
                + "p { margin-top: 0; margin-bottom: 10px; }"
                + "h1, h2, h3, h4, h5, h6 { color: " + COLOR_HEADING + "; margin-top: 18px; margin-bottom: 8px; }"
                + "h1 { font-size: " + Math.round(sizeBase * 2.0) + "pt; border-bottom: 1px solid " + COLOR_BORDER
                + "; padding-bottom: 4px; }"
                + "h2 { font-size: " + Math.round(sizeBase * 1.5) + "pt; border-bottom: 1px solid " + COLOR_BORDER
                + "; padding-bottom: 4px; }"
                + "h3 { font-size: " + Math.round(sizeBase * 1.25) + "pt; }"
                + "h4 { font-size: " + sizeBase + "pt; }"
                + "h5 { font-size: " + Math.round(sizeBase * 0.875) + "pt; }"
                + "h6 { font-size: " + Math.round(sizeBase * 0.85) + "pt; color: " + COLOR_MUTED + "; }"
                + "a { color: " + COLOR_LINK + "; text-decoration: none; }"
                + "code { font-family: Monospaced; font-size: " + sizeBase + "pt; color: " + COLOR_CODE_TEXT
                + "; background-color: " + COLOR_CODE_BG + "; }"
                + "pre { font-family: Monospaced; font-size: " + sizeBase + "pt; background-color: " + COLOR_CODE_BG
                + "; border: 1px solid " + COLOR_BORDER + "; padding: 10px; margin-top: 0; margin-bottom: 10px; }"
                + "pre code { color: " + COLOR_TEXT + "; }"
                + "blockquote { color: " + COLOR_MUTED + "; border-left: 4px solid " + COLOR_BORDER
                + "; padding-left: 12px; margin: 0 0 10px 0; }"
                + "ul, ol { margin-top: 0; margin-bottom: 10px; margin-left-ltr: " + indentList + "px; margin-left: " + indentList
                + "px; }"
                + "ul { list-style-type: none; }"
                + "li ul, li ol { margin-bottom: 0; }"
                + "li { margin-bottom: 2px; }"
                + "table { margin-bottom: 10px; }"
                + "th { background-color: " + COLOR_CODE_BG + "; font-weight: bold; border: 1px solid "
                + COLOR_BORDER + "; }"
                + "td { border: 1px solid " + COLOR_BORDER + "; }"
                + "hr { color: " + COLOR_BORDER + "; }";
    }


    /**
     * Renders ~~text~~ as {@code <s>}; Swing has no {@code <del>}.
     */
    private static final class StrikeRenderer implements NodeRenderer {

        private final HtmlNodeRendererContext ctx;


        StrikeRenderer(HtmlNodeRendererContext ctx) {
            this.ctx = ctx;
        }


        @Override
        public Set<Class<? extends Node>> getNodeTypes() {
            return Set.of(Strikethrough.class);
        }


        @Override
        public void render(Node node) {
            ctx.getWriter().tag("s", ctx.extendAttributes(node, "s", Map.of()));
            renderChildren(ctx, node);
            ctx.getWriter().tag("/s");
        }
    }


    /**
     * Renders [ ] and [x] as ballot box characters; Swing would otherwise
     * place live, clickable check boxes.
     */
    private static final class TaskMarkerRenderer implements NodeRenderer {

        private final HtmlNodeRendererContext ctx;


        TaskMarkerRenderer(HtmlNodeRendererContext ctx) {
            this.ctx = ctx;
        }


        @Override
        public Set<Class<? extends Node>> getNodeTypes() {
            return Set.of(TaskListItemMarker.class);
        }


        @Override
        public void render(Node node) {
            ctx.getWriter().text(((TaskListItemMarker) node).isChecked() ? "☑ " : "☐ ");
            renderChildren(ctx, node);
        }
    }


    private static void renderChildren(HtmlNodeRendererContext ctx, Node parent) {
        Node node = parent.getFirstChild();
        while (node != null) {
            Node next = node.getNext();
            ctx.render(node);
            node = next;
        }
    }
}
