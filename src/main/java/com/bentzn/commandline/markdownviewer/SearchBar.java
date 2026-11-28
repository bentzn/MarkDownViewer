package com.bentzn.commandline.markdownviewer;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Highlighter;

/**
 * Plain text search over the rendered document: every hit is highlighted,
 * the current one more strongly, and the view scrolls to it. Enter and F3
 * step forward, shift with either steps back, and Escape closes the bar.
 *
 * @author Claude/bentzn
 *         Generated 2026-11-12 09:20:00Z
 */
final class SearchBar extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color COLOR_HIT = new Color(0xfff3a0);
    private static final Color COLOR_CURRENT = new Color(0xffad5c);

    private final transient Highlighter.HighlightPainter paintHit =
            new DefaultHighlighter.DefaultHighlightPainter(COLOR_HIT);
    private final transient Highlighter.HighlightPainter paintCurrent =
            new DefaultHighlighter.DefaultHighlightPainter(COLOR_CURRENT);

    private final JEditorPane pane;
    private final JTextField fldFind = new JTextField(28);
    private final JCheckBox chkCase = new JCheckBox("Match case");
    private final JLabel lblCount = new JLabel();

    private final transient List<Integer> lstHit = new ArrayList<>();
    private int idxCurrent = -1;


    SearchBar(JEditorPane pane) {
        super(new FlowLayout(FlowLayout.LEFT, 6, 4));
        this.pane = pane;

        setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xd1d9e0)));
        setVisible(false);

        JButton btnPrev = new JButton("Previous");
        btnPrev.addActionListener(evt -> step(-1));

        JButton btnNext = new JButton("Next");
        btnNext.addActionListener(evt -> step(1));

        JButton btnClose = new JButton("Close");
        btnClose.addActionListener(evt -> close());

        chkCase.addActionListener(evt -> {
            search(false);
            fldFind.requestFocusInWindow();
        });

        fldFind.getDocument().addDocumentListener(new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent evt) {
                search(false);
            }


            @Override
            public void removeUpdate(DocumentEvent evt) {
                search(false);
            }


            @Override
            public void changedUpdate(DocumentEvent evt) {
                search(false);
            }
        });

        add(new JLabel("Find"));
        add(fldFind);
        add(btnPrev);
        add(btnNext);
        add(chkCase);
        add(lblCount);
        add(btnClose);

        bind(fldFind, KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), () -> step(1));
        bind(fldFind, KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, InputEvent.SHIFT_DOWN_MASK), () -> step(-1));
        bind(this, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), this::close);
    }


    /**
     * Shows the bar and puts the caret in it, with whatever was searched for
     * last selected so that typing replaces it.
     */
    void activate() {
        setVisible(true);
        revalidate();
        fldFind.selectAll();
        fldFind.requestFocusInWindow();
        if (!fldFind.getText().isEmpty())
            search(true);
    }


    void close() {
        setVisible(false);
        clear();
        revalidate();
        pane.requestFocusInWindow();
    }


    /**
     * @param dir 1 for the next hit, -1 for the previous one
     */
    void step(int dir) {
        if (!isVisible()) {
            activate();
            return;
        }

        if (lstHit.isEmpty()) {
            search(false);
            return;
        }

        idxCurrent = (idxCurrent + dir + lstHit.size()) % lstHit.size();
        paint();
        show(lstHit.get(idxCurrent));
        count();
    }


    /**
     * Searches again over the document as it now stands. Called after the
     * document is re-rendered, which drops every highlight.
     */
    void refresh() {
        if (isVisible())
            search(true);
    }


    /**
     * @param keepIndex true to stay on the hit the view is on, as far as the
     *                  new set of hits allows
     */
    private void search(boolean keepIndex) {
        int idxWas = idxCurrent;
        lstHit.clear();
        idxCurrent = -1;

        String find = fldFind.getText();
        if (find.isEmpty()) {
            clear();
            lblCount.setText("");
            return;
        }

        String text;
        try {
            text = pane.getDocument().getText(0, pane.getDocument().getLength());
        }
        catch (BadLocationException ex) {
            clear();
            return;
        }

        String hay = chkCase.isSelected() ? text : text.toLowerCase(Locale.ROOT);
        String needle = chkCase.isSelected() ? find : find.toLowerCase(Locale.ROOT);

        int from = 0;
        while (true) {
            int at = hay.indexOf(needle, from);
            if (at < 0)
                break;

            lstHit.add(at);
            from = at + needle.length();
        }

        if (!lstHit.isEmpty())
            idxCurrent = keepIndex && idxWas >= 0 && idxWas < lstHit.size() ? idxWas : 0;

        paint();
        if (idxCurrent >= 0)
            show(lstHit.get(idxCurrent));

        count();
    }


    private void count() {
        if (fldFind.getText().isEmpty())
            lblCount.setText("");
        else if (lstHit.isEmpty())
            lblCount.setText("not found");
        else
            lblCount.setText((idxCurrent + 1) + " / " + lstHit.size());
    }


    private void paint() {
        clear();

        int len = fldFind.getText().length();
        Highlighter highlighter = pane.getHighlighter();
        for (int i = 0; i < lstHit.size(); i++) {
            int at = lstHit.get(i);
            try {
                highlighter.addHighlight(at, at + len, i == idxCurrent ? paintCurrent : paintHit);
            }
            catch (BadLocationException ex) {
                // the document changed under us; the next search puts it right
            }
        }
    }


    private void clear() {
        pane.getHighlighter().removeAllHighlights();
    }


    /**
     * Scrolls the hit into view with a little of the text around it.
     *
     * @param at where the hit starts
     */
    private void show(int at) {
        try {
            Rectangle2D rect = pane.modelToView2D(at);
            if (rect == null)
                return;

            Rectangle rectShow = rect.getBounds();
            rectShow.grow(0, rectShow.height * 4);
            pane.scrollRectToVisible(rectShow);
        }
        catch (BadLocationException ex) {
            // out of range after a re-render; the next search puts it right
        }
    }


    private static void bind(JComponent comp, KeyStroke stroke, Runnable run) {
        Object key = stroke.toString();
        comp.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(stroke, key);
        comp.getActionMap().put(key, new AbstractAction() {

            private static final long serialVersionUID = 1L;


            @Override
            public void actionPerformed(ActionEvent evt) {
                run.run();
            }
        });
    }
}
