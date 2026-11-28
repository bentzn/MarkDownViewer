package com.bentzn.commandline.markdownviewer;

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
 * HTMLEditorKit understands, with the style sheet of the {@link Typography}
 * it is given.
 * <p>
 * Two GFM constructs are rendered differently from the reference output
 * because Swing does not support the reference form: strikethrough is
 * {@code <s>} instead of {@code <del>}, and task list markers are ballot box
 * characters instead of live {@code <input>} check boxes.
 *
 * @author Claude/bentzn
 */
public final class MarkdownHtml {

    private final List<Extension> lstExt;
    private final Parser parser;
    private final HtmlRenderer renderer;

    /** Built the first time the PDF exporter needs raw HTML shown as text. */
    private HtmlRenderer rendererEscaped;

    /** The cell padding of the table the renderer is working on. */
    private int cellPadding;


    public MarkdownHtml() {
        lstExt = List.of(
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
                .attributeProviderFactory(ctx -> this::setAttributes)
                .extensions(lstExt)
                .build();
    }


    /**
     * @param markdown the Markdown source
     * @param typo     the typography the document is set in
     * @param scale    the UI scaling the viewer is set to, 1.0 for 100 %
     * @return a complete HTML document with an embedded style sheet
     */
    public String toHtml(String markdown, Typography typo, float scale) {
        cellPadding = typo.cellPadding(scale);
        String body = renderer.render(parser.parse(markdown));

        return "<html><head><style type=\"text/css\">" + typo.toCss(scale)
                + "</style></head><body>" + body + "</body></html>";
    }


    /**
     * The same document as well formed XHTML with the typography expressed
     * as CSS 2.1, for the PDF exporter. Cell padding goes in as CSS there,
     * so the HTML attribute is set to zero.
     *
     * @param markdown  the Markdown source
     * @param typo      the typography the document is set in
     * @param options   the page, its margins and the page number
     * @param escapeRaw true to show raw HTML in the file as text instead of
     *                  passing it through, for a file whose raw HTML is not
     *                  well formed
     * @return a complete XHTML document with an embedded style sheet
     */
    public String toPrintHtml(String markdown, Typography typo, PdfOptions options,
            boolean escapeRaw) {
        cellPadding = 0;
        String body = (escapeRaw ? rendererEscaped() : renderer).render(parser.parse(markdown));

        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                + "<html xmlns=\"http://www.w3.org/1999/xhtml\"><head>"
                + "<meta http-equiv=\"Content-Type\" content=\"text/html; charset=UTF-8\"/>"
                + "<style type=\"text/css\">" + typo.toPrintCss(options) + "</style></head><body>"
                + body + "</body></html>";
    }


    /**
     * @return a renderer that writes raw HTML out as text, so that a file
     *         whose raw HTML is not well formed can still be rendered
     */
    private HtmlRenderer rendererEscaped() {
        if (rendererEscaped == null) {
            rendererEscaped = HtmlRenderer.builder()
                    .percentEncodeUrls(true)
                    .escapeHtml(true)
                    .nodeRendererFactory(StrikeRenderer::new)
                    .nodeRendererFactory(TaskMarkerRenderer::new)
                    .attributeProviderFactory(ctx -> this::setAttributes)
                    .extensions(lstExt)
                    .build();
        }

        return rendererEscaped;
    }


    /**
     * Swing ignores CSS cell spacing and cell padding, so tables get them as
     * HTML 3.2 attributes. Task list items are marked so the viewer paints no
     * bullet for them; the ballot box takes its place.
     */
    private void setAttributes(Node node, String tagName, Map<String, String> mapAttr) {
        if (node instanceof TableBlock) {
            mapAttr.put("cellspacing", "0");
            mapAttr.put("cellpadding", String.valueOf(cellPadding));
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
