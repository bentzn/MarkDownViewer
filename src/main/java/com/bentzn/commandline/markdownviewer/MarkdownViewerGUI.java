package com.bentzn.commandline.markdownviewer;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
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
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.Writer;
import java.lang.reflect.Field;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.function.Supplier;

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
import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.event.HyperlinkEvent;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.FontUIResource;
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
import javax.swing.text.html.ParagraphView;

import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.util.UIScale;

/**
 * Read-only Markdown viewer. File &gt; Open file, File &gt; Reload, and an
 * optional command line argument naming the file to show. Typography &gt;
 * Edit chooses and edits the typography the document is set in.
 *
 * @author Claude/bentzn
 */
public class MarkdownViewerGUI extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String APP_NAME = "MarkdownViewer";

    private final transient MarkdownHtml mdHtml = new MarkdownHtml();
    private final JEditorPane paneView = new JEditorPane();
    private final HTMLEditorKit kitHtml = new SafeHtmlKit(this::activeTypography);
    private final JScrollPane scroll = new JScrollPane(paneView);
    private final JMenu menuTypo = new JMenu("Typography");
    private transient FileWatcher watcher;
    private final SearchBar barSearch = new SearchBar(paneView);

    private static final int[] ARR_PERCENT = {50, 67, 75, 80, 90, 100, 110, 125, 150, 175, 200, 250, 300};

    private static final Path PATH_SETTINGS = Path.of(System.getProperty("user.home"), ".markdown-viewer", "settings");
    private static final String KEY_SCALE_PERCENT = "ui.scale.percent";
    /** The key this setting was written under before it covered the whole UI. */
    private static final String KEY_SCALE_OLD = "font.percent";
    private static final String KEY_TYPOGRAPHY = "typography";

    private File fileCurrent;
    private String markdownCurrent;
    private int percentScale = 100;

    private final transient Map<Object, Font> mapFontBase;
    private transient List<Typography> lstTypo;
    private transient Typography typoActive;
    private String nameTypo = TypographyStore.NAME_STANDARD;
    private final transient PdfOptions optionsPdf = new PdfOptions();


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

        mapFontBase = captureFonts();

        setIcon();

        Font fontDefault = UIManager.getFont("Label.font");
        lstTypo = TypographyStore.load(fontDefault.getFamily(), fontDefault.getSize());

        loadSettings();
        typoActive = byName(nameTypo);
        scaleUiFonts();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1500, 1650);
        setLocationRelativeTo(null);

        JMenuItem itemOpen = new JMenuItem("Open file");
        itemOpen.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O,
                Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
        itemOpen.addActionListener(evt -> chooseFile());

        JMenuItem itemReload = new JMenuItem("Reload");
        itemReload.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0));
        itemReload.addActionListener(evt -> reload());

        JMenuItem itemPdf = new JMenuItem("Export to PDF...");
        itemPdf.addActionListener(evt -> exportPdf());

        JMenu menuFile = new JMenu("File");
        menuFile.setMnemonic(KeyEvent.VK_F);
        menuFile.add(itemOpen);
        menuFile.add(itemReload);
        menuFile.addSeparator();
        menuFile.add(itemPdf);

        menuTypo.setMnemonic(KeyEvent.VK_T);
        fillMenuTypography();

        JMenu menuUi = new JMenu("UI");
        menuUi.setMnemonic(KeyEvent.VK_U);
        menuUi.add(menuUiScaling());
        menuUi.add(menuTypo);

        JMenuBar barMenu = new JMenuBar();
        barMenu.add(menuFile);
        barMenu.add(menuUi);
        barMenu.add(menuSearch());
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
        add(scroll, BorderLayout.CENTER);
        add(barSearch, BorderLayout.SOUTH);

        watcher = new FileWatcher(this::onFileChanged);

        if (percentScale != 100)
            SwingUtilities.updateComponentTreeUI(this);
    }


    /**
     * @return radio items setting the scale the whole application is drawn
     *         at: the document and the application's own windows alike
     */
    private JMenu menuUiScaling() {
        JMenu menu = new JMenu("UI scaling");
        menu.setMnemonic(KeyEvent.VK_S);
        ButtonGroup grp = new ButtonGroup();
        for (int percent : ARR_PERCENT) {
            JRadioButtonMenuItem item = new JRadioButtonMenuItem(percent + " %", percent == percentScale);
            item.addActionListener(evt -> {
                percentScale = percent;
                saveSettings();
                rescale();
            });
            grp.add(item);
            menu.add(item);
        }

        return menu;
    }


    /**
     * Asks for the page and where to put the PDF, then writes it on a thread
     * of its own, since rendering a long document takes a moment. The
     * typography and the page settings are copied first, so that changing
     * either while the export runs cannot change what is written.
     */
    private void exportPdf() {
        if (fileCurrent == null) {
            JOptionPane.showMessageDialog(this, "Open a file first", APP_NAME,
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        PdfExportDialog dlg = new PdfExportDialog(this, optionsPdf);
        dlg.setVisible(true);
        if (!dlg.isConfirmed())
            return;

        dlg.fill(optionsPdf);
        saveSettings();

        JFileChooser chooser = new JFileChooser(fileCurrent.getParentFile());
        chooser.setFileFilter(new FileNameExtensionFilter("PDF", "pdf"));
        chooser.setSelectedFile(PdfExporter.suggest(fileCurrent));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
            return;

        File fileChosen = chooser.getSelectedFile();
        if (!fileChosen.getName().toLowerCase(Locale.ROOT).endsWith(".pdf"))
            fileChosen = new File(fileChosen.getPath() + ".pdf");

        if (fileChosen.exists()) {
            int answer = JOptionPane.showConfirmDialog(this,
                    fileChosen.getName() + " already exists.\nOverwrite it?", APP_NAME,
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer != JOptionPane.YES_OPTION)
                return;
        }

        File filePdf = fileChosen;
        File fileMd = fileCurrent;
        String markdown = markdownCurrent;
        Typography typo = typoActive.copy(typoActive.getName());
        PdfOptions options = optionsPdf.copy();

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        Thread thrExport = new Thread(() -> {
            String error = null;
            try {
                PdfExporter.export(markdown, typo, fileMd, filePdf, options);
            }
            catch (IOException | RuntimeException ex) {
                error = String.valueOf(ex);
            }

            String message = error;
            SwingUtilities.invokeLater(() -> {
                setCursor(Cursor.getDefaultCursor());
                if (message == null)
                    JOptionPane.showMessageDialog(this, "Wrote " + filePdf, APP_NAME,
                            JOptionPane.INFORMATION_MESSAGE);
                else
                    JOptionPane.showMessageDialog(this, "Cannot write " + filePdf + "\n" + message,
                            APP_NAME, JOptionPane.ERROR_MESSAGE);
            });
        }, "pdf-export");
        thrExport.setDaemon(true);
        thrExport.start();
    }


    /**
     * @return the items that drive the search bar
     */
    private JMenu menuSearch() {
        JMenuItem itemFind = new JMenuItem("Find...");
        itemFind.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F,
                Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
        itemFind.addActionListener(evt -> barSearch.activate());

        JMenuItem itemNext = new JMenuItem("Find next");
        itemNext.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F3, 0));
        itemNext.addActionListener(evt -> barSearch.step(1));

        JMenuItem itemPrev = new JMenuItem("Find previous");
        itemPrev.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F3, InputEvent.SHIFT_DOWN_MASK));
        itemPrev.addActionListener(evt -> barSearch.step(-1));

        JMenu menu = new JMenu("Search");
        menu.setMnemonic(KeyEvent.VK_R);
        menu.add(itemFind);
        menu.add(itemNext);
        menu.add(itemPrev);

        return menu;
    }


    /**
     * @return the look and feel's fonts as they are before any scaling,
     *         taken once the look and feel is in place
     */
    private static Map<Object, Font> captureFonts() {
        Map<Object, Font> mapFont = new HashMap<>();
        UIDefaults defaults = UIManager.getDefaults();
        for (Object key : new ArrayList<>(defaults.keySet())) {
            Object value = defaults.get(key);
            if (value instanceof Font)
                mapFont.put(key, (Font) value);
        }

        return mapFont;
    }


    /**
     * Puts the look and feel's fonts back in at the current scale. FlatLaf
     * sizes the rest of a component from its font, so this scales menus,
     * dialogs and scroll bars with the text.
     */
    private void scaleUiFonts() {
        for (Map.Entry<Object, Font> entry : mapFontBase.entrySet()) {
            Font font = entry.getValue();
            float size = Math.max(1f, font.getSize2D() * percentScale / 100f);
            UIManager.put(entry.getKey(), new FontUIResource(font.deriveFont(size)));
        }
    }


    /**
     * Applies a new scale to the application's own windows and to the
     * document.
     */
    private void rescale() {
        scaleUiFonts();
        SwingUtilities.updateComponentTreeUI(this);
        paneView.setEditorKit(kitHtml);
        paneView.setBackground(background());
        render(true);
    }


    /**
     * Fills the Typography menu with one radio item per saved typography and
     * the item that opens the editor. Called again whenever the set of
     * typographies changes.
     */
    private void fillMenuTypography() {
        menuTypo.removeAll();
        ButtonGroup grp = new ButtonGroup();
        for (Typography typo : lstTypo) {
            JRadioButtonMenuItem item = new JRadioButtonMenuItem(typo.getName(), typo == typoActive);
            item.addActionListener(evt -> {
                typoActive = typo;
                nameTypo = typo.getName();
                saveSettings();
                render(true);
            });
            grp.add(item);
            menuTypo.add(item);
        }

        menuTypo.addSeparator();
        JMenuItem itemEdit = new JMenuItem("Edit...");
        itemEdit.addActionListener(evt -> editTypography());
        menuTypo.add(itemEdit);
    }


    /**
     * Opens the typography editor. Every change it makes is shown at once;
     * OK saves the typographies, Cancel puts the viewer back the way it was.
     */
    private void editTypography() {
        Typography typoBefore = typoActive;
        TypographyDialog dlg = new TypographyDialog(this, lstTypo, typoActive.getName(), typo -> {
            typoActive = typo;
            render(true);
        });
        dlg.setVisible(true);

        if (dlg.isConfirmed()) {
            lstTypo = dlg.getTypographies();
            nameTypo = dlg.getActiveName();
            typoActive = byName(nameTypo);
            TypographyStore.saveAll(lstTypo);
            saveSettings();
            fillMenuTypography();
        }
        else
            typoActive = typoBefore;

        render(true);
    }


    /**
     * @return the typography the document is rendered in; null until the
     *         typographies have been loaded
     */
    private Typography activeTypography() {
        return typoActive;
    }


    /**
     * @param name a typography name
     * @return the typography of that name, or the first one when the name is
     *         unknown
     */
    private Typography byName(String name) {
        for (Typography typo : lstTypo) {
            if (typo.getName().equals(name))
                return typo;
        }

        nameTypo = lstTypo.get(0).getName();
        return lstTypo.get(0);
    }


    /**
     * Reads {@code ~/.markdown-viewer/settings}. A missing or unreadable file
     * and a font percentage that is not one of the menu's values leave the
     * defaults in place.
     */
    private void loadSettings() {
        if (!Files.isRegularFile(PATH_SETTINGS))
            return;

        Properties props = new Properties();
        try (Reader reader = Files.newBufferedReader(PATH_SETTINGS, StandardCharsets.UTF_8)) {
            props.load(reader);
        }
        catch (IOException | RuntimeException ex) {
            System.out.println("Failed to read " + PATH_SETTINGS + ": " + ex.getMessage());
            return;
        }

        String strPercent = props.getProperty(KEY_SCALE_PERCENT, props.getProperty(KEY_SCALE_OLD, ""))
                .trim();
        for (int percent : ARR_PERCENT) {
            if (String.valueOf(percent).equals(strPercent))
                percentScale = percent;
        }

        String strTypo = props.getProperty(KEY_TYPOGRAPHY, "").trim();
        if (!strTypo.isEmpty())
            nameTypo = strTypo;

        optionsPdf.load(props);
    }


    /**
     * Writes {@code ~/.markdown-viewer/settings}, creating the directory if
     * needed. A failure is logged, not shown; the setting still applies for
     * this run.
     */
    private void saveSettings() {
        Properties props = new Properties();
        props.setProperty(KEY_SCALE_PERCENT, String.valueOf(percentScale));
        props.setProperty(KEY_TYPOGRAPHY, nameTypo);
        optionsPdf.store(props);
        try {
            Files.createDirectories(PATH_SETTINGS.getParent());
            try (Writer writer = Files.newBufferedWriter(PATH_SETTINGS, StandardCharsets.UTF_8)) {
                props.store(writer, APP_NAME);
            }
        }
        catch (IOException | RuntimeException ex) {
            System.out.println("Failed to write " + PATH_SETTINGS + ": " + ex.getMessage());
        }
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
        load(fileMd, false);
    }


    /**
     * Re-reads the current file from disk, keeping the scroll position. Does
     * nothing when no file is open.
     */
    private void reload() {
        if (fileCurrent != null)
            load(fileCurrent, true);
    }


    /**
     * @param fileMd     the Markdown file
     * @param keepScroll true to keep the relative scroll position, false to
     *                   start at the top
     */
    private void load(File fileMd, boolean keepScroll) {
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
        watcher.watch(fileMd);
        render(keepScroll);
    }


    /**
     * Called from the watcher's thread when the file on disk changed. A file
     * that is being replaced rather than written in place can be absent for
     * a moment, so a read that fails is ignored and the next event picks the
     * file up again.
     */
    private void onFileChanged() {
        SwingUtilities.invokeLater(() -> {
            if (fileCurrent != null && fileCurrent.isFile())
                load(fileCurrent, true);
        });
    }


    /**
     * Renders the current file in the current typography at the current
     * scale.
     *
     * @param keepScroll true to keep the relative scroll position, false to
     *                   start at the top
     */
    private void render(boolean keepScroll) {
        if (fileCurrent == null)
            return;

        String html = mdHtml.toHtml(markdownCurrent, typoActive, percentScale / 100f);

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
        paneView.setBackground(background());
        barSearch.refresh();

        SwingUtilities.invokeLater(() -> {
            int rangeNew = barVert.getMaximum() - barVert.getVisibleAmount();
            barVert.setValue((int) Math.round(fracScroll * rangeNew));
        });
    }


    /**
     * @return the colour behind the document, so that the area below a short
     *         document matches the typography
     */
    private Color background() {
        Color color = typoActive.style(MdElement.DOCUMENT).getColorBack();
        return color == null ? Color.WHITE : color;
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
     * @param elem a document element
     * @return the Markdown construct the element belongs to, taken from the
     *         innermost tag that names one
     */
    private static MdElement elementOf(Element elem) {
        Element elemUp = elem;
        while (elemUp != null) {
            Object tag = elemUp.getAttributes().getAttribute(StyleConstants.NameAttribute);
            if (tag == HTML.Tag.H1)
                return MdElement.H1;
            if (tag == HTML.Tag.H2)
                return MdElement.H2;
            if (tag == HTML.Tag.H3)
                return MdElement.H3;
            if (tag == HTML.Tag.H4)
                return MdElement.H4;
            if (tag == HTML.Tag.H5)
                return MdElement.H5;
            if (tag == HTML.Tag.H6)
                return MdElement.H6;
            if (tag == HTML.Tag.LI) {
                return "task".equals(elemUp.getAttributes().getAttribute(HTML.Attribute.CLASS))
                        ? MdElement.TASK_ITEM : MdElement.LIST_ITEM;
            }
            if (tag == HTML.Tag.TH)
                return MdElement.TABLE_HEADER;
            if (tag == HTML.Tag.TD)
                return MdElement.TABLE_CELL;
            if (tag == HTML.Tag.BLOCKQUOTE)
                return MdElement.BLOCKQUOTE;
            if (tag == HTML.Tag.PRE)
                return MdElement.CODE_BLOCK;
            if (tag == HTML.Tag.P)
                return MdElement.PARAGRAPH;

            elemUp = elemUp.getParentElement();
        }

        return MdElement.DOCUMENT;
    }


    private static boolean isInPre(Element elem) {
        Element elemUp = elem;
        while (elemUp != null) {
            if (elemUp.getAttributes().getAttribute(StyleConstants.NameAttribute) == HTML.Tag.PRE)
                return true;

            elemUp = elemUp.getParentElement();
        }

        return false;
    }


    /**
     * HTMLEditorKit that renders {@code <object>} and {@code <applet>} as
     * nothing, paints the bullets of unordered lists itself and applies the
     * typography's line spacing. Swing's ObjectView instantiates any class
     * named in raw HTML, which a Markdown file may contain, and Swing ignores
     * the CSS {@code line-height} property.
     */
    private static final class SafeHtmlKit extends HTMLEditorKit {

        private static final long serialVersionUID = 1L;

        private final transient ViewFactory factory;


        SafeHtmlKit(Supplier<Typography> supTypo) {
            factory = new HTMLFactory() {

                @Override
                public View create(Element elem) {
                    Object tag = elem.getAttributes().getAttribute(StyleConstants.NameAttribute);
                    if (tag == HTML.Tag.UL)
                        return new BulletListView(elem, supTypo);

                    if (tag == HTML.Tag.OBJECT || tag == HTML.Tag.APPLET) {
                        return new ComponentView(elem) {

                            @Override
                            protected Component createComponent() {
                                return null;
                            }
                        };
                    }

                    // Swing lays code blocks out line by line, so their
                    // implied paragraphs must keep the view Swing picks
                    boolean isPara = tag == HTML.Tag.P || tag == HTML.Tag.H1 || tag == HTML.Tag.H2
                            || tag == HTML.Tag.H3 || tag == HTML.Tag.H4 || tag == HTML.Tag.H5
                            || tag == HTML.Tag.H6 || (tag == HTML.Tag.IMPLIED && !isInPre(elem));
                    if (isPara)
                        return new SpacedParagraphView(elem, supTypo);

                    return super.create(elem);
                }
            };
        }


        @Override
        public ViewFactory getViewFactory() {
            return factory;
        }
    }


    /**
     * Paragraph that takes its line spacing from the typography. Spacing of
     * zero on an element falls back on the document's own spacing, so the
     * document element sets the default.
     */
    private static final class SpacedParagraphView extends ParagraphView {

        private final Supplier<Typography> supTypo;


        SpacedParagraphView(Element elem, Supplier<Typography> supTypo) {
            super(elem);
            this.supTypo = supTypo;
        }


        @Override
        protected void setPropertiesFromAttributes() {
            super.setPropertiesFromAttributes();

            Typography typo = supTypo == null ? null : supTypo.get();
            if (typo == null)
                return;

            float spacing = typo.style(elementOf(getElement())).getLineSpacing();
            if (spacing == 0)
                spacing = typo.style(MdElement.DOCUMENT).getLineSpacing();

            setLineSpacing(spacing);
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

        private final Supplier<Typography> supTypo;


        BulletListView(Element elem, Supplier<Typography> supTypo) {
            super(elem);
            this.supTypo = supTypo;
        }


        @Override
        protected void paintChild(Graphics g, Rectangle alloc, int index) {
            super.paintChild(g, alloc, index);

            View viewItem = getView(index);
            AttributeSet attrItem = viewItem.getElement().getAttributes();
            if (attrItem.getAttribute(StyleConstants.NameAttribute) != HTML.Tag.LI
                    || "task".equals(attrItem.getAttribute(HTML.Attribute.CLASS)))
                return;

            Typography typo = supTypo == null ? null : supTypo.get();
            if (typo == null)
                return;

            int level = level();
            String shape = typo.bulletShape(level);
            if ("none".equals(shape))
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
                float diam = Math.max(3f, sizeFont * typo.getBulletPercent() / 100f);
                float x = alloc.x - sizeFont * 0.5f - diam;
                float y = baseline - heightX / 2f - diam / 2f;

                if ("circle".equals(shape)) {
                    g2.setStroke(new BasicStroke(Math.max(1f, sizeFont / 14f)));
                    g2.draw(new Ellipse2D.Float(x, y, diam, diam));
                }
                else if ("square".equals(shape))
                    g2.fill(new Rectangle2D.Float(x, y, diam, diam));
                else
                    g2.fill(new Ellipse2D.Float(x, y, diam, diam));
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
