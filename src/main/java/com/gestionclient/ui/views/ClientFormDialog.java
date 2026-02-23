package com.gestionclient.ui.views;

import com.gestionclient.controller.ClientController;
import com.gestionclient.model.Client;
import com.gestionclient.ui.components.RoundedButton;
import com.gestionclient.ui.components.StatusBar;
import com.gestionclient.ui.theme.AppTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * Modal dialog for creating or editing a {@link Client}.
 *
 * <p>The dialog operates in two modes:
 * <ul>
 *   <li><b>Create mode</b>: all fields empty, save creates a new client.</li>
 *   <li><b>Edit mode</b>: fields pre-filled with the existing client's data,
 *       save updates the record.</li>
 * </ul>
 *
 * <p>The result of the save operation is communicated back to the parent via
 * the {@link #isSaved()} flag — a clean separation that avoids tight coupling
 * between the dialog and its caller.</p>
 */
public final class ClientFormDialog extends JDialog {

    // ── State ─────────────────────────────────────────────────────────────────

    private final ClientController controller;
    private final Client           existingClient; // null = create mode
    private boolean                saved = false;

    // ── Form fields ───────────────────────────────────────────────────────────

    private JTextField tfFirstName;
    private JTextField tfLastName;
    private JTextField tfEmail;
    private JTextField tfPhone;
    private JTextArea  taAddress;

    // ── Buttons ───────────────────────────────────────────────────────────────

    private RoundedButton btnSave;
    private RoundedButton btnCancel;

    // ── Status bar ────────────────────────────────────────────────────────────

    private StatusBar statusBar;

    // ── Constructor ───────────────────────────────────────────────────────────

    /**
     * Creates the form dialog.
     *
     * @param parent     the owning frame (for modality and centering)
     * @param controller the client controller
     * @param client     existing client to edit, or {@code null} for create mode
     */
    public ClientFormDialog(final Frame parent, final ClientController controller,
                            final Client client) {
        super(parent, client == null ? "Nouveau Client" : "Modifier le Client", true);
        this.controller     = controller;
        this.existingClient = client;

        initComponents();
        layoutComponents();
        bindEvents();
        prefillIfEditing();

        pack();
        setMinimumSize(new Dimension(480, 520));
        setResizable(false);
        setLocationRelativeTo(parent);
    }

    /** Returns {@code true} if the user successfully saved the form. */
    public boolean isSaved() {
        return saved;
    }

    // ── Initialisation ────────────────────────────────────────────────────────

    private void initComponents() {
        tfFirstName = createTextField("Prénom *");
        tfLastName  = createTextField("Nom *");
        tfEmail     = createTextField("email@exemple.com");
        tfPhone     = createTextField("06XXXXXXXX");

        taAddress = new JTextArea(3, 1);
        taAddress.setFont(AppTheme.FONT_MEDIUM);
        taAddress.setLineWrap(true);
        taAddress.setWrapStyleWord(true);
        taAddress.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xCB, 0xD5, 0xE1)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        btnSave   = new RoundedButton(
            existingClient == null ? "  ＋  Enregistrer  " : "  ✎  Mettre à jour  ",
            AppTheme.COLOR_PRIMARY, Color.WHITE
        );
        btnCancel = new RoundedButton("  ✕  Annuler  ", AppTheme.COLOR_DANGER, Color.WHITE);

        statusBar = new StatusBar();
    }

    private void layoutComponents() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(AppTheme.COLOR_CONTENT_BG);

        // ── Header ────────────────────────────────────────────────────────────
        final JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.COLOR_SIDEBAR_BG);
        header.setBorder(new EmptyBorder(AppTheme.PAD_L, AppTheme.PAD_L,
                                         AppTheme.PAD_L, AppTheme.PAD_L));

        final JLabel title = new JLabel(existingClient == null
            ? "👤  Nouveau Client" : "✎  Modifier le Client");
        title.setFont(AppTheme.FONT_LARGE);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // ── Form body ─────────────────────────────────────────────────────────
        final JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(AppTheme.COLOR_CARD_BG);
        form.setBorder(new EmptyBorder(AppTheme.PAD_L, AppTheme.PAD_XL,
                                       AppTheme.PAD_M, AppTheme.PAD_XL));

        form.add(formRow("Prénom *", tfFirstName));
        form.add(Box.createVerticalStrut(AppTheme.PAD_M));
        form.add(formRow("Nom *", tfLastName));
        form.add(Box.createVerticalStrut(AppTheme.PAD_M));
        form.add(formRow("Email", tfEmail));
        form.add(Box.createVerticalStrut(AppTheme.PAD_M));
        form.add(formRow("Téléphone", tfPhone));
        form.add(Box.createVerticalStrut(AppTheme.PAD_M));
        form.add(formRow("Adresse", new JScrollPane(taAddress)));
        form.add(Box.createVerticalStrut(AppTheme.PAD_S));

        final JLabel hint = new JLabel("  * Champs obligatoires");
        hint.setFont(AppTheme.FONT_SMALL);
        hint.setForeground(AppTheme.COLOR_TEXT_SECONDARY);
        form.add(hint);

        add(form, BorderLayout.CENTER);

        // ── Footer ────────────────────────────────────────────────────────────
        final JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(AppTheme.COLOR_CONTENT_BG);
        footer.setBorder(new EmptyBorder(AppTheme.PAD_M, AppTheme.PAD_XL,
                                         AppTheme.PAD_M, AppTheme.PAD_XL));

        final JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, AppTheme.PAD_S, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);
        footer.add(btnPanel, BorderLayout.CENTER);
        footer.add(statusBar, BorderLayout.SOUTH);

        add(footer, BorderLayout.SOUTH);
    }

    private void bindEvents() {
        btnSave.addActionListener(e -> handleSave());
        btnCancel.addActionListener(e -> dispose());

        // Allow pressing Enter to submit (when not in the address text area)
        tfFirstName.addKeyListener(enterKey(this::handleSave));
        tfLastName .addKeyListener(enterKey(this::handleSave));
        tfEmail    .addKeyListener(enterKey(this::handleSave));
        tfPhone    .addKeyListener(enterKey(this::handleSave));

        // ESC to close
        getRootPane().registerKeyboardAction(
            e -> dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    private void prefillIfEditing() {
        if (existingClient == null) return;
        tfFirstName.setText(existingClient.getFirstName());
        tfLastName .setText(existingClient.getLastName());
        tfEmail    .setText(orEmpty(existingClient.getEmail()));
        tfPhone    .setText(orEmpty(existingClient.getPhone()));
        taAddress  .setText(orEmpty(existingClient.getAddress()));
    }

    // ── Event handlers ────────────────────────────────────────────────────────

    private void handleSave() {
        statusBar.clear();
        btnSave.setEnabled(false);

        final String firstName = tfFirstName.getText().trim();
        final String lastName  = tfLastName .getText().trim();
        final String email     = tfEmail    .getText().trim();
        final String phone     = tfPhone    .getText().trim();
        final String address   = taAddress  .getText().trim();

        final ClientController.Result<?> result;

        if (existingClient == null) {
            // CREATE
            result = controller.createClient(firstName, lastName, email, phone, address);
        } else {
            // UPDATE
            result = controller.updateClient(
                existingClient.getId(), firstName, lastName, email, phone, address
            );
        }

        if (result.isSuccess()) {
            saved = true;
            dispose();
        } else {
            statusBar.showError(result.getErrorMessage());
            btnSave.setEnabled(true);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** Builds a labelled form row with the given component. */
    private JPanel formRow(final String labelText, final JComponent field) {
        final JPanel row = new JPanel(new BorderLayout(0, 4));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, field.getPreferredSize().height + 28));

        final JLabel lbl = new JLabel(labelText);
        lbl.setFont(AppTheme.FONT_MEDIUM_B);
        lbl.setForeground(AppTheme.COLOR_TEXT_PRIMARY);
        row.add(lbl, BorderLayout.NORTH);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    /** Creates a styled text field. */
    private JTextField createTextField(final String placeholder) {
        final JTextField tf = new JTextField();
        tf.setFont(AppTheme.FONT_MEDIUM);
        tf.setPreferredSize(new Dimension(0, 38));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xCB, 0xD5, 0xE1)),
            BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        tf.putClientProperty("placeholder", placeholder); // for potential future hint rendering
        return tf;
    }

    /** Returns a KeyAdapter that triggers the given action on Enter. */
    private KeyAdapter enterKey(final Runnable action) {
        return new KeyAdapter() {
            @Override
            public void keyPressed(final KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) action.run();
            }
        };
    }

    /** Returns the string, or empty string if null. */
    private String orEmpty(final String s) {
        return s != null ? s : "";
    }
}
