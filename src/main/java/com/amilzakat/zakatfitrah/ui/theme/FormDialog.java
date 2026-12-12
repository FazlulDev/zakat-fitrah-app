package com.amilzakat.zakatfitrah.ui.theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.KeyEvent;

/**
 * Dialog form modern: judul, deskripsi, field bertumpuk, dan validasi inline.
 * Panel modul mengisi field lalu memasang submit handler.
 */
public class FormDialog extends JDialog {

    private final JPanel fields = new JPanel();
    private final JLabel errorLabel = new JLabel(" ");
    private final JButton saveButton;

    private boolean submitted;
    private SubmitHandler submitHandler;

    /** Mengembalikan pesan error, atau {@code null} bila berhasil disimpan. */
    public interface SubmitHandler {
        String onSubmit();
    }

    public FormDialog(Window owner, String title, String subtitle) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(Theme.CARD);
        root.setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.font(Font.BOLD, 18f));
        titleLabel.setForeground(Theme.TEXT);
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);
        header.add(titleLabel);
        if (subtitle != null && !subtitle.isBlank()) {
            header.add(Box.createVerticalStrut(4));
            JLabel subtitleLabel = new JLabel(subtitle);
            subtitleLabel.setFont(Theme.SMALL);
            subtitleLabel.setForeground(Theme.TEXT_SECONDARY);
            subtitleLabel.setAlignmentX(LEFT_ALIGNMENT);
            header.add(subtitleLabel);
        }

        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(fields, BorderLayout.NORTH);

        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setOpaque(false);
        errorLabel.setFont(Theme.SMALL);
        errorLabel.setForeground(Theme.DANGER);
        footer.add(errorLabel, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.X_AXIS));
        JButton cancel = Components.secondary("Batal", null);
        saveButton = Components.primary("Simpan", null);
        cancel.addActionListener(e -> dispose());
        saveButton.addActionListener(e -> submit());
        buttons.add(cancel);
        buttons.add(Box.createHorizontalStrut(8));
        buttons.add(saveButton);
        footer.add(buttons, BorderLayout.EAST);

        root.add(header, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);

        getRootPane().setDefaultButton(saveButton);
        getRootPane().registerKeyboardAction(e -> dispose(),
                javax.swing.KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    public void addField(String label, JComponent input) {
        addField(label, input, null);
    }

    public void addField(String label, JComponent input, String hint) {
        JPanel wrapper = new JPanel();
        wrapper.setOpaque(false);
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setAlignmentX(LEFT_ALIGNMENT);
        wrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));

        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(Theme.font(Font.BOLD, 11.5f));
        fieldLabel.setForeground(Theme.TEXT_SECONDARY);
        fieldLabel.setAlignmentX(LEFT_ALIGNMENT);
        wrapper.add(fieldLabel);
        wrapper.add(Box.createVerticalStrut(6));

        input.setAlignmentX(LEFT_ALIGNMENT);
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                Math.max(34, input.getPreferredSize().height)));
        wrapper.add(input);

        if (hint != null) {
            wrapper.add(Box.createVerticalStrut(4));
            JLabel hintLabel = new JLabel(hint);
            hintLabel.setFont(Theme.SMALL);
            hintLabel.setForeground(Theme.TEXT_MUTED);
            hintLabel.setAlignmentX(LEFT_ALIGNMENT);
            wrapper.add(hintLabel);
        }

        fields.add(wrapper);
        fields.revalidate();
    }

    public void addNote(String text) {
        JLabel note = new JLabel("<html>" + text + "</html>");
        note.setFont(Theme.SMALL);
        note.setForeground(Theme.TEXT_SECONDARY);
        note.setAlignmentX(LEFT_ALIGNMENT);
        note.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        fields.add(note);
    }

    public void setSubmitHandler(SubmitHandler submitHandler) {
        this.submitHandler = submitHandler;
    }

    public boolean showDialog() {
        pack();
        setSize(new Dimension(Math.max(500, getWidth()),
                Math.min(680, Math.max(260, getHeight()))));
        setMinimumSize(new Dimension(500, 260));
        setLocationRelativeTo(getOwner());
        setVisible(true);
        return submitted;
    }

    public void setError(String message) {
        errorLabel.setText(message == null ? " " : message);
        errorLabel.setForeground(message == null ? Theme.TEXT_MUTED : Theme.DANGER);
        pack();
        setSize(Math.max(500, getWidth()), Math.min(680, getHeight()));
        validate();
    }

    private void submit() {
        if (submitHandler == null) {
            submitted = true;
            dispose();
            return;
        }
        String error = submitHandler.onSubmit();
        if (error == null) {
            submitted = true;
            dispose();
        } else {
            setError(error);
        }
    }

    /** Helper: membuka dialog dari komponen mana pun. */
    public static Window ownerOf(Component component) {
        return SwingUtilities.getWindowAncestor(component);
    }
}
