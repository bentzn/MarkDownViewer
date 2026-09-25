package com.bentzn.commandline.markdownviewer;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.lang.reflect.Field;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JEditorPane;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.HyperlinkEvent;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.ComponentView;
import javax.swing.text.Element;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import javax.swing.text.View;
import javax.swing.text.ViewFactory;
import javax.swing.text.html.FormSubmitEvent;
import javax.swing.text.html.HTML;
import javax.swing.text.html.HTMLDocument;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.ListView;

import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.util.UIScale;

/**
 * Read-only Markdown viewer. One menu item, File &gt; Open file, and an
 * optional command line argument naming the file to show.
 *
 * @author Claude/bentzn
 */
public class MarkdownViewerGUI extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String APP_NAME = "MarkdownViewer";

    private final transient MarkdownHtml mdHtml = new MarkdownHtml();
    private final JEditorPane paneView = new JEditorPane();
    private final HTMLEditorKit kitHtml = new SafeHtmlKit();
    private final JScrollPane scroll = new JScrollPane(paneView);

    private static final int[] ARR_PERCENT = {50, 67, 75, 80, 90, 100, 110, 125, 150, 175, 200, 250, 300};

    private File fileCurrent;
    private String markdownCurrent;
    private int percentFont = 100;


    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> {
            MarkdownViewerGUI gui = new MarkdownViewerGUI();
            gui.setVisible(true);
            if (args.length > 0)
                gui.open(new File(args[0]).getAbsoluteFile());
        });
    }


    public MarkdownViewerGUI() {
        super(APP_NAME);

        setIcon();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 1100);
        setLocationRelativeTo(null);

        JMenuItem itemOpen = new JMenuItem("Open file");
        itemOpen.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O,
                Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
        itemOpen.addActionListener(evt -> chooseFile());

        JMenu menuFile = new JMenu("File");
        menuFile.setMnemonic(KeyEvent.VK_F);
        menuFile.add(itemOpen);

        JMenuBar barMenu = new JMenuBar();
        barMenu.add(menuFile);
        barMenu.add(menuFontSize());
        setJMenuBar(barMenu);

        kitHtml.setAutoFormSubmission(false);
        paneView.setEditorKit(kitHtml);
        paneView.setBorder(null);
        paneView.setEditable(false);
        paneView.setBackground(Color.WHITE);
        paneView.addHyperlinkListener(this::onHyperlink);

        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(UIScale.scale(16));
        scroll.getHorizontalScrollBar().setUnitIncrement(UIScale.scale(16));
        add(scroll);
    }


    /**
     * @return radio items setting the font size as a percentage of the
     *         look and feel's default font size
     */
    private JMenu menuFontSize() {
        JMenu menu = new JMenu("Font size");
        menu.setMnemonic(KeyEvent.VK_S);
        ButtonGroup grp = new ButtonGroup();
        for (int percent : ARR_PERCENT) {
            JRadioButtonMenuItem item = new JRadioButtonMenuItem(percent + " %", percent == percentFont);
            item.addActionListener(evt -> {
                percentFont = percent;
                render(true);
            });
            grp.add(item);
            menu.add(item);
        }

        return menu;
    }


    private void chooseFile() {
        File dirStart = fileCurrent != null ? fileCurrent.getParentFile() : new File(System.getProperty("user.dir"));
        JFileChooser chooser = new JFileChooser(dirStart);
        chooser.setFileFilter(new FileNameExtensionFilter("Markdown", "md", "markdown", "mdown", "mkd", "txt"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
            open(chooser.getSelectedFile());
    }


    /**
     * Reads the file as UTF-8 and shows it. Relative image and link targets
     * resolve against the file's directory.
     *
     * @param fileMd the Markdown file
     */
    void open(File fileMd) {
        String markdown;
        try {
            markdown = Files.readString(fileMd.toPath(), StandardCharsets.UTF_8);
        }
        catch (IOException | RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Cannot read " + fileMd + "\n" + ex, APP_NAME,
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        fileCurrent = fileMd;
        markdownCurrent = markdown;
        setTitle(fileMd.getName() + " - " + APP_NAME);
        render(false);
    }


    /**
     * Renders the current file at the current font size.
     *
     * @param keepScroll true to keep the relative scroll position, false to
     *                   start at the top
     */
    private void render(boolean keepScroll) {
        if (fileCurrent == null)
            return;

        Font fontDefault = UIManager.getFont("Label.font");
        Font fontBase = fontDefault.deriveFont(Math.max(1f, fontDefault.getSize2D() * percentFont / 100f));
        String html = mdHtml.toHtml(markdownCurrent, fontBase);

        HTMLDocument doc = (HTMLDocument) kitHtml.createDefaultDocument();
        try {
            doc.setBase(fileCurrent.getParentFile().toURI().toURL());
            kitHtml.read(new StringReader(html), doc, 0);
        }
        catch (IOException | BadLocationException ex) {
            JOptionPane.showMessageDialog(this, "Cannot render " + fileCurrent + "\n" + ex, APP_NAME,
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        JScrollBar barVert = scroll.getVerticalScrollBar();
        int rangeOld = barVert.getMaximum() - barVert.getVisibleAmount();
        double fracScroll = keepScroll && rangeOld > 0 ? (double) barVert.getValue() / rangeOld : 0;

        paneView.setDocument(doc);

        SwingUtilities.invokeLater(() -> {
            int rangeNew = barVert.getMaximum() - barVert.getVisibleAmount();
            barVert.setValue((int) Math.round(fracScroll * rangeNew));
        });
    }


    /**
     * Markdown files open in this viewer; anything else goes to the desktop's
     * default handler. Form submissions from raw HTML are ignored.
     */
    private void onHyperlink(HyperlinkEvent evt) {
        if (evt.getEventType() != HyperlinkEvent.EventType.ACTIVATED || evt instanceof FormSubmitEvent)
            return;

        URL url = evt.getURL();
        if (url == null)
            return;

        URI uri;
        try {
            uri = url.toURI();
        }
        catch (Exception ex) {
            return;
        }

        if ("file".equals(uri.getScheme()) && isMarkdown(uri.getPath())) {
            open(new File(uri.getPath()));
            return;
        }

        if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            JOptionPane.showMessageDialog(this, "No desktop browser available for\n" + uri, APP_NAME,
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Thread thrBrowse = new Thread(() -> {
            try {
                Desktop.getDesktop().browse(uri);
            }
            catch (Exception ex) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this,
                        "Cannot open " + uri + "\n" + ex, APP_NAME, JOptionPane.ERROR_MESSAGE));
            }
        }, "browse");
        thrBrowse.setDaemon(true);
        thrBrowse.start();
    }


    private static boolean isMarkdown(String path) {
        if (path == null)
            return false;

        String pathLower = path.toLowerCase(Locale.ROOT);
        return pathLower.endsWith(".md") || pathLower.endsWith(".markdown") || pathLower.endsWith(".mdown")
                || pathLower.endsWith(".mkd");
    }


    private void setIcon() {
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/icon.png"));
            Image image = icon.getImage();
            List<Image> lstIcons = new ArrayList<>();
            lstIcons.add(image);
            lstIcons.add(image.getScaledInstance(16, 16, Image.SCALE_SMOOTH));
            lstIcons.add(image.getScaledInstance(32, 32, Image.SCALE_SMOOTH));
            lstIcons.add(image.getScaledInstance(64, 64, Image.SCALE_SMOOTH));
            setIconImages(lstIcons);
        }
        catch (Exception ex) {
            System.out.println("Failed to load icon from classpath: " + ex.getMessage());
        }

        try {
            Toolkit toolkit = Toolkit.getDefaultToolkit();
            Field fldClass = toolkit.getClass().getDeclaredField("awtAppClassName");
            fldClass.setAccessible(true);
            fldClass.set(toolkit, APP_NAME);
        }
        catch (Exception ex) {
            System.out.println("Failed to set WM_CLASS: " + ex.getMessage());
        }
    }


    /**
     * HTMLEditorKit that renders {@code <object>} and {@code <applet>} as
     * nothing. Swing's ObjectView instantiates any class named in raw HTML,
     * which a Markdown file may contain.
     */
    private static final class SafeHtmlKit extends HTMLEditorKit {

        private static final long serialVersionUID = 1L;

        private static final ViewFactory FACTORY = new HTMLFactory() {

            @Override
            public View create(Element elem) {
                Object tag = elem.getAttributes().getAttribute(StyleConstants.NameAttribute);
                if (tag == HTML.Tag.UL)
                    return new BulletListView(elem);

                if (tag == HTML.Tag.OBJECT || tag == HTML.Tag.APPLET) {
                    return new ComponentView(elem) {

                        @Override
                        protected Component createComponent() {
                            return null;
                        }
                    };
                }

                return super.create(elem);
            }
        };


        @Override
        public ViewFactory getViewFactory() {
            return FACTORY;
        }
    }


    /**
     * Unordered list that paints its own bullets. Swing's ListPainter places
     * the bullet's top edge at the middle of the first line, so it sits low;
     * this one centres it on the x-height of the first line. The style sheet
     * sets list-style-type none on ul so Swing paints nothing itself. Task
     * list items (class "task") get no bullet.
     */
    private static final class BulletListView extends ListView {

        BulletListView(Element elem) {
            super(elem);
        }


        @Override
        protected void paintChild(Graphics g, Rectangle alloc, int index) {
            super.paintChild(g, alloc, index);

            View viewItem = getView(index);
            AttributeSet attrItem = viewItem.getElement().getAttributes();
            if (attrItem.getAttribute(StyleConstants.NameAttribute) != HTML.Tag.LI
                    || "task".equals(attrItem.getAttribute(HTML.Attribute.CLASS)))
                return;

            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Font font = ((StyledDocument) getDocument()).getFont(viewItem.getAttributes());
                g2.setFont(font);
                g2.setColor(((HTMLDocument) getDocument()).getStyleSheet().getForeground(viewItem.getAttributes()));

                float baseline = alloc.y + g2.getFontMetrics().getAscent();
                if (viewItem.getViewCount() > 0) {
                    View viewPara = viewItem.getView(0);
                    Shape shpPara = viewItem.getChildAllocation(0, alloc);
                    if (shpPara != null && viewPara.getViewCount() > 0) {
                        Shape shpRow = viewPara.getChildAllocation(0, shpPara);
                        if (shpRow != null) {
                            Rectangle rectRow = shpRow.getBounds();
                            baseline = rectRow.y + viewPara.getView(0).getAlignment(View.Y_AXIS) * rectRow.height;
                        }
                    }
                }

                float heightX = (float) font.createGlyphVector(g2.getFontRenderContext(), "x").getVisualBounds()
                        .getHeight();
                float sizeFont = font.getSize2D();
                float diam = Math.max(4f, sizeFont * 0.36f);
                float x = alloc.x - sizeFont * 0.5f - diam;
                float y = baseline - heightX / 2f - diam / 2f;

                int level = level();
                if (level == 0)
                    g2.fill(new Ellipse2D.Float(x, y, diam, diam));
                else if (level == 1) {
                    g2.setStroke(new BasicStroke(Math.max(1f, sizeFont / 14f)));
                    g2.draw(new Ellipse2D.Float(x, y, diam, diam));
                }
                else
                    g2.fill(new Rectangle2D.Float(x, y, diam, diam));
            }
            finally {
                g2.dispose();
            }
        }


        /**
         * @return how many lists this list is nested in
         */
        private int level() {
            int level = 0;
            Element elem = getElement().getParentElement();
            while (elem != null) {
                Object tag = elem.getAttributes().getAttribute(StyleConstants.NameAttribute);
                if (tag == HTML.Tag.UL || tag == HTML.Tag.OL)
                    level++;
                elem = elem.getParentElement();
            }

            return level;
        }
    }
}
