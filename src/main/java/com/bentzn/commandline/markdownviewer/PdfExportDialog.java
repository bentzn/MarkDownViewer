package com.bentzn.commandline.markdownviewer;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

/**
 * Asks for the page, its margins and the page number before the document is
 * written to PDF.
 *
 * @author Claude/bentzn
 *         Generated 2026-11-12 10:55:00Z
 */
final class PdfExportDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final JComboBox<PdfOptions.PageSize> cmbSize =
            new JComboBox<>(PdfOptions.PageSize.values());
    private final JComboBox<String> cmbOrientation = new JComboBox<>(new String[] {"Portrait",
            "Landscape"});

    private final JSpinner spnBody = new JSpinner(new SpinnerNumberModel(11, 4, 96, 1));
    private final JSpinner spnTop = spinner();
    private final JSpinner spnBottom = spinner();
    private final JSpinner spnLeft = spinner();
    private final JSpinner spnRight = spinner();

    private final JCheckBox chkNumber = new JCheckBox("Show page number");
    private final JComboBox<PdfOptions.NumberEdge> cmbEdge =
            new JComboBox<>(PdfOptions.NumberEdge.values());
    private final JComboBox<PdfOptions.NumberAlign> cmbAlign =
            new JComboBox<>(PdfOptions.NumberAlign.values());

    private boolean confirmed;


    /**
     * @param owner   the viewer
     * @param options the settings to start from; they are not changed unless
     *                the dialog is confirmed
     */
    PdfExportDialog(Window owner, PdfOptions options) {
        super(owner, "Export to PDF", ModalityType.APPLICATION_MODAL);

        cmbSize.setSelectedItem(options.getPageSize());
        cmbOrientation.setSelectedIndex(options.isLandscape() ? 1 : 0);
        spnBody.setValue(options.getBodyPt());
        JComponent editorBody = spnBody.getEditor();
        editorBody.setPreferredSize(new Dimension(62, editorBody.getPreferredSize().height));
        spnTop.setValue(options.getMarginTop());
        spnBottom.setValue(options.getMarginBottom());
        spnLeft.setValue(options.getMarginLeft());
        spnRight.setValue(options.getMarginRight());
        chkNumber.setSelected(options.isNumberShown());
        cmbEdge.setSelectedItem(options.getNumberEdge());
        cmbAlign.setSelectedItem(options.getNumberAlign());

        chkNumber.addActionListener(evt -> enableNumber());
        enableNumber();

        add(buildForm(), BorderLayout.CENTER);
        add(buildButtons(), BorderLayout.SOUTH);

        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }


    boolean isConfirmed() {
        return confirmed;
    }


    /**
     * Writes what the dialog shows into the given settings.
     *
     * @param options the settings to fill in
     */
    void fill(PdfOptions options) {
        options.setPageSize((PdfOptions.PageSize) cmbSize.getSelectedItem());
        options.setLandscape(cmbOrientation.getSelectedIndex() == 1);
        options.setBodyPt(intOf(spnBody));
        options.setMarginTop(intOf(spnTop));
        options.setMarginBottom(intOf(spnBottom));
        options.setMarginLeft(intOf(spnLeft));
        options.setMarginRight(intOf(spnRight));
        options.setNumberShown(chkNumber.isSelected());
        options.setNumberEdge((PdfOptions.NumberEdge) cmbEdge.getSelectedItem());
        options.setNumberAlign((PdfOptions.NumberAlign) cmbAlign.getSelectedItem());
    }


    private JComponent buildForm() {
        JPanel pnlPage = new JPanel(new GridBagLayout());
        pnlPage.setBorder(BorderFactory.createTitledBorder("Page"));
        row(pnlPage, 0, "Format", flow(cmbSize, cmbOrientation));
        row(pnlPage, 1, "Body text, pt", flow(spnBody));

        JPanel pnlMargin = new JPanel(new GridBagLayout());
        pnlMargin.setBorder(BorderFactory.createTitledBorder("Margins, mm"));
        row(pnlMargin, 0, "Top", flow(spnTop));
        row(pnlMargin, 1, "Bottom", flow(spnBottom));
        row(pnlMargin, 2, "Left", flow(spnLeft));
        row(pnlMargin, 3, "Right", flow(spnRight));

        JPanel pnlNumber = new JPanel(new GridBagLayout());
        pnlNumber.setBorder(BorderFactory.createTitledBorder("Page number"));
        wideRow(pnlNumber, 0, chkNumber);
        row(pnlNumber, 1, "Position", flow(cmbEdge, cmbAlign));

        JPanel pnl = new JPanel(new GridBagLayout());
        pnl.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.insets = new Insets(0, 0, 6, 0);
        gbc.gridy = 0;
        pnl.add(pnlPage, gbc);
        gbc.gridy = 1;
        pnl.add(pnlMargin, gbc);
        gbc.gridy = 2;
        pnl.add(pnlNumber, gbc);

        return pnl;
    }


    private JComponent buildButtons() {
        JButton btnOk = new JButton("Export...");
        btnOk.addActionListener(evt -> {
            confirmed = true;
            dispose();
        });

        JButton btnCancel = new JButton("Cancel");
        btnCancel.addActionListener(evt -> dispose());

        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnl.add(btnOk);
        pnl.add(btnCancel);
        getRootPane().setDefaultButton(btnOk);

        return pnl;
    }


    private void enableNumber() {
        cmbEdge.setEnabled(chkNumber.isSelected());
        cmbAlign.setEnabled(chkNumber.isSelected());
    }


    private static JSpinner spinner() {
        JSpinner spn = new JSpinner(new SpinnerNumberModel(25, 0, 100, 1));
        JComponent editor = spn.getEditor();
        editor.setPreferredSize(new Dimension(62, editor.getPreferredSize().height));

        return spn;
    }


    private static int intOf(JSpinner spn) {
        return ((Number) spn.getValue()).intValue();
    }


    private static JPanel flow(JComponent... arrComp) {
        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        for (JComponent comp : arrComp) {
            pnl.add(comp);
        }

        return pnl;
    }


    /**
     * Adds a component across both columns, for one that needs no label.
     */
    private static void wideRow(JPanel pnl, int y, JComponent comp) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = y;
        gbc.gridwidth = 3;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(2, 4, 2, 4);
        pnl.add(comp, gbc);
    }


    private static void row(JPanel pnl, int y, String label, JComponent comp) {
        GridBagConstraints gbcLabel = new GridBagConstraints();
        gbcLabel.gridx = 0;
        gbcLabel.gridy = y;
        gbcLabel.anchor = GridBagConstraints.WEST;
        gbcLabel.insets = new Insets(2, 4, 2, 8);
        pnl.add(new JLabel(label), gbcLabel);

        GridBagConstraints gbcComp = new GridBagConstraints();
        gbcComp.gridx = 1;
        gbcComp.gridy = y;
        gbcComp.anchor = GridBagConstraints.WEST;
        gbcComp.insets = new Insets(2, 0, 2, 4);
        pnl.add(comp, gbcComp);

        GridBagConstraints gbcFill = new GridBagConstraints();
        gbcFill.gridx = 2;
        gbcFill.gridy = y;
        gbcFill.weightx = 1;
        gbcFill.fill = GridBagConstraints.HORIZONTAL;
        pnl.add(Box.createHorizontalGlue(), gbcFill);
    }
}
