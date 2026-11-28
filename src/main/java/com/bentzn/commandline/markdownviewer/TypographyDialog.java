package com.bentzn.commandline.markdownviewer;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.Window;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;

/**
 * Edits the saved typographies: the typographies on the left, the elements of
 * the selected typography in the middle, and the font and paragraph settings
 * of the selected element on the right. Apply shows the selected typography
 * in the viewer, OK shows it and saves, Cancel saves nothing and puts the
 * viewer back the way it was.
 *
 * @author Claude/bentzn
 *         Generated 2026-11-12 07:01:30Z
 */
public final class TypographyDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private static final String NAME_DEFAULT = "Default";
    private static final String[] ARR_ALIGN = {NAME_DEFAULT, "left", "center", "right", "justify"};

    private final transient List<Typography> lstTypo = new ArrayList<>();
    private final DefaultListModel<Typography> modelTypo = new DefaultListModel<>();
    private final JList<Typography> listTypo = new JList<>(modelTypo);
    private final JList<MdElement> listElem = new JList<>(MdElement.values());
    private final transient Consumer<Typography> consPreview;

    private final JComboBox<String> cmbFamily = new JComboBox<>(families());
    private final JSpinner spnSizePt = spinner(4, 200);
    private final JSpinner spnSizePercent = spinner(10, 500);
    private final JLabel lblSize = new JLabel("Size, pt");
    private final JCheckBox chkBold = new JCheckBox("Bold");
    private final JCheckBox chkItalic = new JCheckBox("Italic");
    private final JCheckBox chkUnderline = new JCheckBox("Underline");
    private final JCheckBox chkStrike = new JCheckBox("Strikethrough");
    private final ColorField fldColorText = new ColorField("Text colour");
    private final ColorField fldColorBack = new ColorField("Background");

    private final JSpinner spnMarginTop = spinner(0, 400);
    private final JSpinner spnMarginBottom = spinner(0, 400);
    private final JSpinner spnMarginLeft = spinner(0, 400);
    private final JSpinner spnMarginRight = spinner(0, 400);
    private final JSpinner spnPaddingTop = spinner(0, 400);
    private final JSpinner spnPaddingBottom = spinner(0, 400);
    private final JSpinner spnPaddingLeft = spinner(0, 400);
    private final JSpinner spnPaddingRight = spinner(0, 400);
    private final JSpinner spnIndent = spinner(0, 400);

    private final JComboBox<String> cmbAlign = new JComboBox<>(ARR_ALIGN);
    private final JSpinner spnLineSpacing = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 3.0, 0.1));

    private final JSpinner spnBorderTop = spinner(0, 40);
    private final JSpinner spnBorderBottom = spinner(0, 40);
    private final JSpinner spnBorderLeft = spinner(0, 40);
    private final JSpinner spnBorderRight = spinner(0, 40);
    private final ColorField fldColorBorder = new ColorField("Border colour");

    private final JSpinner spnCellPadding = spinner(0, 60);
    private final JComboBox<String> cmbListType = new JComboBox<>(Typography.ARR_LIST_TYPE);
    private final transient List<JComboBox<String>> lstCmbBullet = new ArrayList<>();
    private final JSpinner spnBulletPercent = spinner(5, 200);

    private final JPanel pnlFont = new JPanel(new GridBagLayout());
    private final JPanel pnlColor = new JPanel(new GridBagLayout());
    private final JPanel pnlBox = new JPanel(new GridBagLayout());
    private final JPanel pnlPara = new JPanel(new GridBagLayout());
    private final JPanel pnlBorder = new JPanel(new GridBagLayout());
    private final JPanel pnlCell = new JPanel(new GridBagLayout());
    private final JPanel pnlList = new JPanel(new GridBagLayout());
    private final JPanel pnlBullet = new JPanel(new GridBagLayout());

    private final JButton btnRename = new JButton("Rename...");
    private final JButton btnDelete = new JButton("Delete");

    private boolean loading;
    private boolean confirmed;


    /**
     * @param owner       the viewer
     * @param lstSource   the typographies as they are stored; the dialog
     *                    works on copies
     * @param nameActive  the typography to start on
     * @param consPreview shows a typography in the viewer; called on Apply
     *                    and on OK, never while a setting is being changed
     */
    public TypographyDialog(Window owner, List<Typography> lstSource, String nameActive,
            Consumer<Typography> consPreview) {
        super(owner, "Typography", ModalityType.APPLICATION_MODAL);
        this.consPreview = consPreview;

        for (Typography typo : lstSource) {
            lstTypo.add(typo.copy(typo.getName()));
        }

        buildSections();
        add(buildContent(), BorderLayout.CENTER);
        add(buildButtons(), BorderLayout.SOUTH);

        listTypo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listElem.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listTypo.addListSelectionListener(evt -> onTypoSelected());
        listElem.addListSelectionListener(evt -> onElementSelected());

        for (Typography typo : lstTypo) {
            modelTypo.addElement(typo);
        }

        int idx = 0;
        for (int i = 0; i < lstTypo.size(); i++) {
            if (lstTypo.get(i).getName().equals(nameActive))
                idx = i;
        }
        listTypo.setSelectedIndex(idx);
        listElem.setSelectedIndex(0);

        Dimension dimScreen = Toolkit.getDefaultToolkit().getScreenSize();
        setMinimumSize(new Dimension(900, 600));
        setSize(Math.min(1600, dimScreen.width - 80), Math.min(1100, dimScreen.height - 80));
        setLocationRelativeTo(owner);
    }


    public boolean isConfirmed() {
        return confirmed;
    }


    /**
     * @return the edited typographies, the standard one first
     */
    public List<Typography> getTypographies() {
        List<Typography> lstOut = new ArrayList<>(lstTypo);
        lstOut.sort((a, b) -> {
            if (a.isStandard() != b.isStandard())
                return a.isStandard() ? -1 : 1;

            return a.getName().compareToIgnoreCase(b.getName());
        });

        return lstOut;
    }


    /**
     * @return the name of the typography that was selected when the dialog
     *         was closed
     */
    public String getActiveName() {
        Typography typo = listTypo.getSelectedValue();
        return typo == null ? TypographyStore.NAME_STANDARD : typo.getName();
    }


    private JComponent buildContent() {
        JPanel pnlLeft = new JPanel(new BorderLayout(0, 6));
        pnlLeft.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        pnlLeft.add(new JLabel("Typographies"), BorderLayout.NORTH);
        pnlLeft.add(new JScrollPane(listTypo), BorderLayout.CENTER);

        JButton btnCopy = new JButton("Copy...");
        btnCopy.addActionListener(evt -> onCopy());
        btnRename.addActionListener(evt -> onRename());
        btnDelete.addActionListener(evt -> onDelete());

        JPanel pnlBtn = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.insets = new Insets(2, 0, 2, 0);
        gbc.gridy = 0;
        pnlBtn.add(btnCopy, gbc);
        gbc.gridy = 1;
        pnlBtn.add(btnRename, gbc);
        gbc.gridy = 2;
        pnlBtn.add(btnDelete, gbc);
        pnlLeft.add(pnlBtn, BorderLayout.SOUTH);

        JPanel pnlMid = new JPanel(new BorderLayout(0, 6));
        pnlMid.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        pnlMid.add(new JLabel("Elements"), BorderLayout.NORTH);
        pnlMid.add(new JScrollPane(listElem), BorderLayout.CENTER);

        JPanel pnlRight = new JPanel(new GridBagLayout());
        pnlRight.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        GridBagConstraints gbcSection = new GridBagConstraints();
        gbcSection.gridx = 0;
        gbcSection.fill = GridBagConstraints.HORIZONTAL;
        gbcSection.weightx = 1;
        gbcSection.insets = new Insets(0, 0, 6, 0);
        int ySection = 0;
        for (JPanel pnl : new JPanel[] {pnlFont, pnlColor, pnlBox, pnlPara, pnlBorder, pnlCell, pnlList,
                pnlBullet}) {
            gbcSection.gridy = ySection++;
            pnlRight.add(pnl, gbcSection);
        }

        GridBagConstraints gbcFill = new GridBagConstraints();
        gbcFill.gridx = 0;
        gbcFill.gridy = ySection;
        gbcFill.weighty = 1;
        gbcFill.fill = GridBagConstraints.BOTH;
        pnlRight.add(new JPanel(), gbcFill);

        JSplitPane splitInner = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pnlMid,
                new JScrollPane(pnlRight));
        splitInner.setDividerLocation(240);
        JSplitPane splitOuter = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pnlLeft, splitInner);
        splitOuter.setDividerLocation(240);

        return splitOuter;
    }


    private JComponent buildButtons() {
        JButton btnOk = new JButton("OK");
        btnOk.addActionListener(evt -> {
            harvest();
            confirmed = true;
            dispose();
        });

        JButton btnApply = new JButton("Apply");
        btnApply.addActionListener(evt -> preview());

        JButton btnCancel = new JButton("Cancel");
        btnCancel.addActionListener(evt -> dispose());

        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnl.add(btnApply);
        pnl.add(btnOk);
        pnl.add(btnCancel);
        getRootPane().setDefaultButton(btnOk);

        return pnl;
    }


    private void buildSections() {
        title(pnlFont, "Font");
        int y = 0;
        row(pnlFont, y++, "Family", cmbFamily);
        JPanel pnlSize = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlSize.add(spnSizePt);
        pnlSize.add(spnSizePercent);
        row(pnlFont, y++, lblSize, pnlSize);
        row(pnlFont, y++, "Style", flow(chkBold, chkItalic, chkUnderline, chkStrike));

        title(pnlColor, "Colour");
        row(pnlColor, 0, "Text", fldColorText);
        row(pnlColor, 1, "Background", fldColorBack);

        title(pnlBox, "Spacing");
        row(pnlBox, 0, "Margin T B L R", flow(spnMarginTop, spnMarginBottom, spnMarginLeft, spnMarginRight));
        row(pnlBox, 1, "Padding T B L R",
                flow(spnPaddingTop, spnPaddingBottom, spnPaddingLeft, spnPaddingRight));
        row(pnlBox, 2, "First line indent", flow(spnIndent));

        title(pnlPara, "Paragraph");
        row(pnlPara, 0, "Alignment", flow(cmbAlign));
        row(pnlPara, 1, "Line spacing", flow(spnLineSpacing));

        title(pnlBorder, "Border");
        row(pnlBorder, 0, "Width T B L R", flow(spnBorderTop, spnBorderBottom, spnBorderLeft,
                spnBorderRight));
        row(pnlBorder, 1, "Colour", fldColorBorder);

        title(pnlCell, "Table cells");
        row(pnlCell, 0, "Cell padding, whole table", flow(spnCellPadding));

        title(pnlList, "Numbering");
        row(pnlList, 0, "Marker", flow(cmbListType));

        title(pnlBullet, "Bullets");
        JPanel pnlShapes = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        for (int level = 0; level < 3; level++) {
            JComboBox<String> cmb = new JComboBox<>(Typography.ARR_BULLET_SHAPE);
            cmb.addActionListener(evt -> harvest());
            lstCmbBullet.add(cmb);
            pnlShapes.add(new JLabel(level < 2 ? "L" + (level + 1) : "L3+"));
            pnlShapes.add(cmb);
        }
        row(pnlBullet, 0, "Shape per level", pnlShapes);
        row(pnlBullet, 1, "Size, % of font", flow(spnBulletPercent));

        cmbFamily.addActionListener(evt -> harvest());
        cmbAlign.addActionListener(evt -> harvest());
        cmbListType.addActionListener(evt -> harvest());
        for (JCheckBox chk : new JCheckBox[] {chkBold, chkItalic, chkUnderline, chkStrike}) {
            chk.addActionListener(evt -> harvest());
        }
        for (JSpinner spn : new JSpinner[] {spnSizePt, spnSizePercent, spnMarginTop, spnMarginBottom,
                spnMarginLeft, spnMarginRight, spnPaddingTop, spnPaddingBottom, spnPaddingLeft,
                spnPaddingRight, spnIndent, spnLineSpacing, spnBorderTop, spnBorderBottom, spnBorderLeft,
                spnBorderRight, spnCellPadding, spnBulletPercent}) {
            spn.addChangeListener(evt -> harvest());
        }
    }


    private void onTypoSelected() {
        Typography typo = listTypo.getSelectedValue();
        if (typo == null)
            return;

        btnRename.setEnabled(!typo.isStandard());
        btnDelete.setEnabled(!typo.isStandard());
        load();
    }


    private void onElementSelected() {
        load();
    }


    /**
     * Fills every control from the selected element, whether or not its
     * section is shown, so that {@link #harvest()} can write all of them back
     * unchanged.
     */
    private void load() {
        Typography typo = listTypo.getSelectedValue();
        MdElement elem = listElem.getSelectedValue();
        if (typo == null || elem == null)
            return;

        loading = true;
        try {
            TypographyStyle style = typo.style(elem);
            cmbFamily.setSelectedItem(style.getFamily() == null ? NAME_DEFAULT : style.getFamily());
            spnSizePt.setValue(style.getSizePt());
            spnSizePercent.setValue(style.getSizePercent());
            chkBold.setSelected(style.isBold());
            chkItalic.setSelected(style.isItalic());
            chkUnderline.setSelected(style.isUnderline());
            chkStrike.setSelected(style.isStrike());
            fldColorText.setColor(style.getColorText());
            fldColorBack.setColor(style.getColorBack());
            spnMarginTop.setValue(style.getMarginTop());
            spnMarginBottom.setValue(style.getMarginBottom());
            spnMarginLeft.setValue(style.getMarginLeft());
            spnMarginRight.setValue(style.getMarginRight());
            spnPaddingTop.setValue(style.getPaddingTop());
            spnPaddingBottom.setValue(style.getPaddingBottom());
            spnPaddingLeft.setValue(style.getPaddingLeft());
            spnPaddingRight.setValue(style.getPaddingRight());
            spnIndent.setValue(style.getIndent());
            cmbAlign.setSelectedItem(style.getAlign() == null ? NAME_DEFAULT : style.getAlign());
            spnLineSpacing.setValue(Double.valueOf(style.getLineSpacing()));
            spnBorderTop.setValue(style.getBorderTop());
            spnBorderBottom.setValue(style.getBorderBottom());
            spnBorderLeft.setValue(style.getBorderLeft());
            spnBorderRight.setValue(style.getBorderRight());
            fldColorBorder.setColor(style.getColorBorder());
            spnCellPadding.setValue(style.getCellPadding());
            cmbListType.setSelectedItem(style.getListType());
            for (int level = 0; level < lstCmbBullet.size(); level++) {
                lstCmbBullet.get(level).setSelectedItem(typo.bulletShape(level));
            }
            spnBulletPercent.setValue(typo.getBulletPercent());

            boolean isDoc = elem == MdElement.DOCUMENT;
            spnSizePt.setVisible(isDoc);
            spnSizePercent.setVisible(!isDoc);
            lblSize.setText(isDoc ? "Size, pt" : "Size, % of document");

            pnlFont.setVisible(elem.has(MdElement.Cap.FONT));
            pnlColor.setVisible(elem.has(MdElement.Cap.COLOR));
            pnlBox.setVisible(elem.has(MdElement.Cap.BOX));
            pnlPara.setVisible(elem.has(MdElement.Cap.ALIGN) || elem.has(MdElement.Cap.LINE_SPACING));
            cmbAlign.setEnabled(elem.has(MdElement.Cap.ALIGN));
            spnLineSpacing.setEnabled(elem.has(MdElement.Cap.LINE_SPACING));
            pnlBorder.setVisible(elem.has(MdElement.Cap.BORDER));
            pnlCell.setVisible(elem.has(MdElement.Cap.CELL_PADDING));
            pnlList.setVisible(elem.has(MdElement.Cap.LIST_TYPE));
            pnlBullet.setVisible(elem.has(MdElement.Cap.BULLETS));
        }
        finally {
            loading = false;
        }
    }


    /**
     * Writes every control back into the selected element. The viewer is
     * left alone; Apply is what shows the result.
     */
    private void harvest() {
        if (loading)
            return;

        Typography typo = listTypo.getSelectedValue();
        MdElement elem = listElem.getSelectedValue();
        if (typo == null || elem == null)
            return;

        TypographyStyle style = typo.style(elem);
        Object family = cmbFamily.getSelectedItem();
        style.setFamily(family == null || NAME_DEFAULT.equals(family) ? null : family.toString());
        style.setSizePt(intOf(spnSizePt));
        style.setSizePercent(intOf(spnSizePercent));
        style.setBold(chkBold.isSelected());
        style.setItalic(chkItalic.isSelected());
        style.setUnderline(chkUnderline.isSelected());
        style.setStrike(chkStrike.isSelected());
        style.setColorText(fldColorText.getColor());
        style.setColorBack(fldColorBack.getColor());
        style.setMarginTop(intOf(spnMarginTop));
        style.setMarginBottom(intOf(spnMarginBottom));
        style.setMarginLeft(intOf(spnMarginLeft));
        style.setMarginRight(intOf(spnMarginRight));
        style.setPaddingTop(intOf(spnPaddingTop));
        style.setPaddingBottom(intOf(spnPaddingBottom));
        style.setPaddingLeft(intOf(spnPaddingLeft));
        style.setPaddingRight(intOf(spnPaddingRight));
        style.setIndent(intOf(spnIndent));
        Object align = cmbAlign.getSelectedItem();
        style.setAlign(align == null || NAME_DEFAULT.equals(align) ? null : align.toString());
        style.setLineSpacing(((Number) spnLineSpacing.getValue()).floatValue());
        style.setBorderTop(intOf(spnBorderTop));
        style.setBorderBottom(intOf(spnBorderBottom));
        style.setBorderLeft(intOf(spnBorderLeft));
        style.setBorderRight(intOf(spnBorderRight));
        style.setColorBorder(fldColorBorder.getColor());
        style.setCellPadding(intOf(spnCellPadding));
        Object listType = cmbListType.getSelectedItem();
        if (listType != null)
            style.setListType(listType.toString());

        for (int level = 0; level < lstCmbBullet.size(); level++) {
            Object shape = lstCmbBullet.get(level).getSelectedItem();
            if (shape != null)
                typo.setBulletShape(level, shape.toString());
        }
        typo.setBulletPercent(intOf(spnBulletPercent));
    }


    /**
     * Shows the selected typography in the viewer without closing the
     * dialog.
     */
    private void preview() {
        harvest();
        Typography typo = listTypo.getSelectedValue();
        if (typo != null)
            consPreview.accept(typo);
    }


    private void onCopy() {
        Typography typo = listTypo.getSelectedValue();
        if (typo == null)
            return;

        String name = askName("Name of the copy", typo.getName() + " copy");
        if (name == null)
            return;

        Typography typoNew = typo.copy(name);
        lstTypo.add(typoNew);
        modelTypo.addElement(typoNew);
        listTypo.setSelectedValue(typoNew, true);
    }


    private void onRename() {
        Typography typo = listTypo.getSelectedValue();
        if (typo == null || typo.isStandard())
            return;

        String name = askName("New name", typo.getName());
        if (name == null)
            return;

        typo.setName(name);
        modelTypo.set(modelTypo.indexOf(typo), typo);
    }


    private void onDelete() {
        Typography typo = listTypo.getSelectedValue();
        if (typo == null || typo.isStandard())
            return;

        int answer = JOptionPane.showConfirmDialog(this, "Delete " + typo.getName() + "?", "Typography",
                JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION)
            return;

        lstTypo.remove(typo);
        modelTypo.removeElement(typo);
        if (modelTypo.isEmpty())
            return;

        listTypo.setSelectedIndex(0);
    }


    /**
     * @param prompt  what to ask
     * @param nameDef the name to offer
     * @return a name that is not empty and not in use, or null when the user
     *         cancelled
     */
    private String askName(String prompt, String nameDef) {
        while (true) {
            Object answer = JOptionPane.showInputDialog(this, prompt, "Typography",
                    JOptionPane.QUESTION_MESSAGE, null, null, nameDef);
            if (answer == null)
                return null;

            String name = answer.toString().trim();
            if (name.isEmpty())
                continue;

            boolean taken = false;
            for (Typography typo : lstTypo) {
                if (typo != listTypo.getSelectedValue() && typo.getName().equalsIgnoreCase(name))
                    taken = true;
            }
            if (TypographyStore.NAME_STANDARD.equalsIgnoreCase(name))
                taken = true;

            if (!taken)
                return name;

            JOptionPane.showMessageDialog(this, name + " is already in use", "Typography",
                    JOptionPane.WARNING_MESSAGE);
            nameDef = name;
        }
    }


    private static String[] families() {
        Set<String> setFamily = new LinkedHashSet<>();
        setFamily.add(NAME_DEFAULT);
        setFamily.add("SansSerif");
        setFamily.add("Serif");
        setFamily.add("Monospaced");
        setFamily.add("Dialog");
        for (String family : GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames()) {
            setFamily.add(family);
        }

        return setFamily.toArray(new String[0]);
    }


    private static JSpinner spinner(int min, int max) {
        JSpinner spn = new JSpinner(new SpinnerNumberModel(min, min, max, 1));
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


    private static void title(JPanel pnl, String text) {
        pnl.setBorder(BorderFactory.createTitledBorder(text));
    }


    private static void row(JPanel pnl, int y, String label, JComponent comp) {
        row(pnl, y, new JLabel(label), comp);
    }


    private static void row(JPanel pnl, int y, JLabel label, JComponent comp) {
        GridBagConstraints gbcLabel = new GridBagConstraints();
        gbcLabel.gridx = 0;
        gbcLabel.gridy = y;
        gbcLabel.anchor = GridBagConstraints.WEST;
        gbcLabel.insets = new Insets(2, 4, 2, 8);
        label.setHorizontalAlignment(SwingConstants.LEFT);
        pnl.add(label, gbcLabel);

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


    /**
     * A colour swatch with a check box that stands for no colour of its own:
     * the surrounding text's colour, or no background.
     */
    private final class ColorField extends JPanel {

        private static final long serialVersionUID = 1L;

        private final JButton btn = new JButton();
        private final JCheckBox chkDefault = new JCheckBox(NAME_DEFAULT);
        private final String title;

        private Color color;


        ColorField(String title) {
            super(new FlowLayout(FlowLayout.LEFT, 4, 0));
            this.title = title;

            btn.setOpaque(true);
            btn.setBorderPainted(true);
            int height = btn.getFontMetrics(btn.getFont()).getHeight();
            btn.setPreferredSize(new Dimension(height * 3, height + 4));
            btn.addActionListener(evt -> choose());
            chkDefault.addActionListener(evt -> {
                paintSwatch();
                harvest();
            });

            add(btn);
            add(chkDefault);
        }


        Color getColor() {
            return chkDefault.isSelected() ? null : color;
        }


        void setColor(Color color) {
            this.color = color == null ? Color.BLACK : color;
            chkDefault.setSelected(color == null);
            paintSwatch();
        }


        private void paintSwatch() {
            boolean isDefault = chkDefault.isSelected();
            btn.setEnabled(!isDefault);
            btn.setBackground(isDefault ? UIManager.getColor("Panel.background") : color);
        }


        private void choose() {
            Color chosen = JColorChooser.showDialog(TypographyDialog.this, title, color);
            if (chosen == null)
                return;

            color = chosen;
            paintSwatch();
            harvest();
        }
    }
}
