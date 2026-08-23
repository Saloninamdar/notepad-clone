package com.mycompany.advancenotepad;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Utilities;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;


public class AdvanceNotepad extends JFrame implements ActionListener {
    private static final Color INK = new Color(226, 232, 240);
    private static final Color MUTED = new Color(148, 163, 184);
    private static final Color SUBTLE = new Color(100, 116, 139);
    private static final Color CANVAS = new Color(11, 17, 30);
    private static final Color PANEL = new Color(16, 24, 40);
    private static final Color PANEL_2 = new Color(22, 32, 52);
    private static final Color BORDER = new Color(43, 58, 82);
    private static final Color CYAN = new Color(73, 210, 226);
    private static final Color VIOLET = new Color(139, 104, 255);
    private static final Color AMBER = new Color(249, 181, 67);
    private static final Color GREEN = new Color(80, 204, 153);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("MMM d, yyyy · HH:mm");

    private final List<Note> notes = new ArrayList<>();
    private DefaultListModel<Note> noteModel;
    private JList<Note> noteList;
    private JTextField searchField;
    private JTextField titleField;
    private JTextArea editor;
    private JTextPane preview;
    private JLabel statusLabel;
    private JLabel countLabel;
    private JLabel wordCountLabel;
    private JLabel readTimeLabel;
    private JLabel updateLabel;
    private JLabel categoryLabel;
    private JPanel mainCard;
    private JPanel insightPanel;
    private CardLayout cardLayout;
    private JScrollPane editorScroll;
    private JScrollPane previewScroll;
    private Note currentNote;
    private javax.swing.Timer autosaveTimer;
    private boolean previewMode;
    private boolean focusMode;
    private boolean darkMode = true;
    private boolean internalUpdate;
    private int editorSize = 17;

    public AdvanceNotepad() {
        super("NoteFlow · Advanced Notepad");
        seedNotes();
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1040, 680));
        setSize(1360, 860);
        setLocationRelativeTo(null);
        setIconImage(loadIcon());
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { confirmExit(); }
        });
        buildUI();
        selectNote(0);
        autosaveTimer = new javax.swing.Timer(1100, e -> {
            if (currentNote != null && editor != null && !internalUpdate) {
                syncCurrentNote();
                statusLabel.setText("Saved locally · " + LocalDateTime.now().format(TIME));
            }
        });
        autosaveTimer.setRepeats(true);
        autosaveTimer.start();
    }

    private void seedNotes() {
        notes.add(new Note("Welcome to NoteFlow", "# Getting more from your notes\n\nNoteFlow is a focused writing space with just enough power to keep your thoughts moving.\n\n## What is new\n- **Command palette** with `Ctrl K`\n- Live word count and reading time\n- Markdown preview and HTML export\n- Pinned notes, instant search, and autosave\n\n> Small ideas become useful when they are easy to find.", "Getting started", true, CYAN));
        notes.add(new Note("Launch week checklist", "# Launch week\n\nA calm launch is a designed launch.\n\n- [x] Finalize the release notes\n- [x] Share the private beta\n- [ ] Review feedback themes\n- [ ] Prepare the public changelog\n\n## Open question\nWhat is the smallest experience that makes a new user feel at home?", "Work", false, VIOLET));
        notes.add(new Note("A few lines worth keeping", "Sometimes the best note is a single sentence.\n\nCapture it now. Shape it later.\n\n---\n\n**Focus session:** 25 min\n**Next review:** Friday", "Ideas", false, AMBER));
        notes.add(new Note("Keyboard shortcuts", "# Shortcuts\n\n| Action | Shortcut |\n| --- | --- |\n| New note | Ctrl + N |\n| Save note | Ctrl + S |\n| Search | Ctrl + K |\n| Find text | Ctrl + F |\n| Preview | Ctrl + Shift + P |\n| Focus mode | Ctrl + Shift + F |\n\nKeep your hands on the keyboard and your attention on the page.", "Reference", false, GREEN));
    }

    private Image loadIcon() {
        try {
            java.net.URL url = getClass().getResource("/noteflow-icon.png");
            if (url != null) return new ImageIcon(url).getImage();
        } catch (Exception ignored) { }
        return new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
    }

    private void buildUI() {
        internalUpdate = true;
        getContentPane().removeAll();
        getContentPane().setBackground(canvas());
        setLayout(new BorderLayout());
        add(buildTopbar(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        internalUpdate = false;
        revalidate();
        repaint();
    }

    private JPanel buildTopbar() {
        JPanel topbar = new JPanel(new BorderLayout(24, 0));
        topbar.setBackground(canvas());
        topbar.setBorder(new EmptyBorder(18, 22, 15, 22));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brand.setOpaque(false);
        JLabel mark = new JLabel("✦");
        mark.setForeground(AMBER);
        mark.setFont(new Font("Dialog", Font.BOLD, 26));
        brand.add(mark);
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel name = label("NoteFlow", 18, INK, Font.BOLD);
        JLabel tagline = label("THOUGHTS, ORGANIZED", 9, SUBTLE, Font.BOLD);
        brandText.add(name);
        brandText.add(Box.createVerticalStrut(1));
        brandText.add(tagline);
        brand.add(brandText);
        topbar.add(brand, BorderLayout.WEST);

        JPanel searchWrap = new RoundedPanel(PANEL, 14);
        searchWrap.setLayout(new BorderLayout(10, 0));
        searchWrap.setBorder(new EmptyBorder(8, 13, 8, 13));
        JLabel searchIcon = label("⌕", 23, MUTED, Font.PLAIN);
        searchWrap.add(searchIcon, BorderLayout.WEST);
        searchField = new JTextField("Search notes  ·  Ctrl K");
        searchField.setFont(new Font("Dialog", Font.PLAIN, 13));
        searchField.setForeground(SUBTLE);
        searchField.setCaretColor(CYAN);
        searchField.setOpaque(false);
        searchField.setBorder(null);
        searchField.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (searchField.getText().startsWith("Search notes")) {
                    searchField.setText("");
                    searchField.setForeground(INK);
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (searchField.getText().isBlank()) {
                    searchField.setText("Search notes  ·  Ctrl K");
                    searchField.setForeground(SUBTLE);
                }
            }
        });
        searchField.getDocument().addDocumentListener(new SimpleDocumentListener() {
            @Override public void changedUpdate(DocumentEvent e) { filterNotes(); }
            @Override public void insertUpdate(DocumentEvent e) { filterNotes(); }
            @Override public void removeUpdate(DocumentEvent e) { filterNotes(); }
        });
        searchWrap.add(searchField, BorderLayout.CENTER);
        topbar.add(searchWrap, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(chipButton("⌘  Command", "command"));
        actions.add(chipButton("☼", "theme"));
        actions.add(accentButton("＋  New note", "new"));
        topbar.add(actions, BorderLayout.EAST);
        return topbar;
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(0, 18, 18, 18));
        body.add(buildSidebar(), BorderLayout.WEST);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(buildEditorShell(), BorderLayout.CENTER);
        center.add(buildStatusBar(), BorderLayout.SOUTH);
        body.add(center, BorderLayout.CENTER);
        insightPanel = buildInsightPanel();
        body.add(insightPanel, BorderLayout.EAST);
        return body;
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new RoundedPanel(PANEL, 18);
        sidebar.setPreferredSize(new Dimension(252, 0));
        sidebar.setLayout(new BorderLayout(0, 14));
        sidebar.setBorder(new EmptyBorder(18, 14, 14, 14));

        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.add(sectionLabel("LIBRARY"));
        nav.add(navRow("⌁", "All notes", notes.size(), CYAN, true));
        nav.add(navRow("★", "Pinned", (int) notes.stream().filter(n -> n.pinned).count(), AMBER, false));
        nav.add(navRow("◷", "Recent", Math.min(notes.size(), 4), VIOLET, false));
        nav.add(Box.createVerticalStrut(18));
        nav.add(sectionLabel("COLLECTIONS"));
        nav.add(navRow("◈", "Work", 1, VIOLET, false));
        nav.add(navRow("✧", "Ideas", 1, AMBER, false));
        nav.add(navRow("▣", "Reference", 1, GREEN, false));
        sidebar.add(nav, BorderLayout.NORTH);

        JPanel notesPanel = new JPanel(new BorderLayout(0, 10));
        notesPanel.setOpaque(false);
        JPanel notesTitle = new JPanel(new BorderLayout());
        notesTitle.setOpaque(false);
        notesTitle.add(sectionLabel("YOUR NOTES"), BorderLayout.WEST);
        countLabel = label(notes.size() + "", 11, SUBTLE, Font.BOLD);
        notesTitle.add(countLabel, BorderLayout.EAST);
        notesPanel.add(notesTitle, BorderLayout.NORTH);

        noteModel = new DefaultListModel<>();
        noteList = new JList<>(noteModel);
        noteList.setOpaque(false);
        noteList.setBackground(PANEL);
        noteList.setBorder(null);
        noteList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        noteList.setCellRenderer(new NoteCellRenderer());
        noteList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Note selected = noteList.getSelectedValue();
                if (selected != null) loadNote(selected);
            }
        });
        JScrollPane noteScroll = new JScrollPane(noteList);
        noteScroll.setBorder(null);
        noteScroll.setOpaque(false);
        noteScroll.getViewport().setOpaque(false);
        notesPanel.add(noteScroll, BorderLayout.CENTER);
        sidebar.add(notesPanel, BorderLayout.CENTER);

        JPanel vault = new RoundedPanel(PANEL_2, 13);
        vault.setBorder(new EmptyBorder(10, 11, 10, 11));
        vault.setLayout(new BorderLayout(9, 0));
        JLabel vaultIcon = label("◉", 18, GREEN, Font.PLAIN);
        vault.add(vaultIcon, BorderLayout.WEST);
        JPanel vaultCopy = new JPanel();
        vaultCopy.setOpaque(false);
        vaultCopy.setLayout(new BoxLayout(vaultCopy, BoxLayout.Y_AXIS));
        vaultCopy.add(label("LOCAL VAULT", 10, INK, Font.BOLD));
        vaultCopy.add(label("Everything stays on this device", 9, SUBTLE, Font.PLAIN));
        vault.add(vaultCopy, BorderLayout.CENTER);
        sidebar.add(vault, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel buildEditorShell() {
        JPanel shell = new RoundedPanel(PANEL, 18);
        shell.setLayout(new BorderLayout());
        shell.setBorder(new EmptyBorder(24, 30, 18, 30));

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleField = new JTextField(currentNote == null ? "" : currentNote.title);
        titleField.setFont(new Font("Dialog", Font.BOLD, 26));
        titleField.setForeground(INK);
        titleField.setCaretColor(CYAN);
        titleField.setOpaque(false);
        titleField.setBorder(null);
        titleField.getDocument().addDocumentListener(new SimpleDocumentListener() {
            @Override public void changedUpdate(DocumentEvent e) { titleChanged(); }
            @Override public void insertUpdate(DocumentEvent e) { titleChanged(); }
            @Override public void removeUpdate(DocumentEvent e) { titleChanged(); }
        });
        titleBlock.add(titleField);
        JPanel meta = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        meta.setOpaque(false);
        categoryLabel = label(currentNote == null ? "NOTE" : currentNote.category.toUpperCase(), 10, currentNote == null ? CYAN : currentNote.accent, Font.BOLD);
        meta.add(categoryLabel);
        meta.add(label("·", 11, SUBTLE, Font.BOLD));
        updateLabel = label(currentNote == null ? "" : "Updated " + currentNote.updated.format(DATE_TIME), 10, SUBTLE, Font.PLAIN);
        meta.add(updateLabel);
        titleBlock.add(meta);
        header.add(titleBlock, BorderLayout.CENTER);

        JPanel headerButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        headerButtons.setOpaque(false);
        headerButtons.add(iconButton("↗", "Export HTML", "export"));
        headerButtons.add(iconButton("⌫", "Delete note", "delete"));
        header.add(headerButtons, BorderLayout.EAST);
        shell.add(header, BorderLayout.NORTH);

        JPanel toolbar = buildToolbar();
        shell.add(toolbar, BorderLayout.CENTER);
        return shell;
    }

    private JPanel buildToolbar() {
        JPanel area = new JPanel(new BorderLayout(0, 14));
        area.setOpaque(false);
        JPanel tools = new JPanel(new BorderLayout());
        tools.setOpaque(false);
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        left.setOpaque(false);
        left.add(toolButton("B", "Bold", "bold"));
        left.add(toolButton("I", "Italic", "italic"));
        left.add(toolButton("H", "Heading", "heading"));
        left.add(toolButton("•", "Bullet list", "bullet"));
        left.add(toolButton("↗", "Insert link", "link"));
        left.add(Box.createHorizontalStrut(10));
        left.add(toolButton("−", "Decrease font", "smaller"));
        left.add(toolButton("＋", "Increase font", "larger"));
        left.add(Box.createHorizontalStrut(10));
        left.add(toolButton("⌕", "Find in note", "find"));
        tools.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setOpaque(false);
        right.add(softButton(previewMode ? "▤  Edit" : "▥  Preview", "preview"));
        right.add(softButton(focusMode ? "◉  Exit focus" : "◎  Focus", "focus"));
        tools.add(right, BorderLayout.EAST);
        area.add(tools, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        mainCard = new JPanel(cardLayout);
        mainCard.setOpaque(false);
        editor = new JTextArea();
        editor.setText(currentNote == null ? "" : currentNote.body);
        editor.setFont(new Font("Dialog", Font.PLAIN, editorSize));
        editor.setForeground(INK);
        editor.setCaretColor(CYAN);
        editor.setSelectionColor(new Color(73, 210, 226, 65));
        editor.setLineWrap(true);
        editor.setWrapStyleWord(true);
        editor.setTabSize(4);
        editor.setOpaque(false);
        editor.setBorder(new EmptyBorder(5, 16, 15, 14));
        editor.getDocument().addDocumentListener(new SimpleDocumentListener() {
            @Override public void changedUpdate(DocumentEvent e) { contentChanged(); }
            @Override public void insertUpdate(DocumentEvent e) { contentChanged(); }
            @Override public void removeUpdate(DocumentEvent e) { contentChanged(); }
        });
        editorScroll = new JScrollPane(editor);
        editorScroll.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        editorScroll.setOpaque(false);
        editorScroll.getViewport().setOpaque(false);
        editorScroll.setRowHeaderView(new LineNumberView(editor));
        mainCard.add(editorScroll, "edit");

        preview = new JTextPane();
        preview.setContentType("text/html");
        preview.setEditable(false);
        preview.setOpaque(false);
        preview.setBorder(new EmptyBorder(13, 18, 18, 18));
        previewScroll = new JScrollPane(preview);
        previewScroll.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        previewScroll.setOpaque(false);
        previewScroll.getViewport().setOpaque(false);
        mainCard.add(previewScroll, "preview");
        cardLayout.show(mainCard, previewMode ? "preview" : "edit");
        area.add(mainCard, BorderLayout.CENTER);
        return area;
    }

    private JPanel buildStatusBar() {
        JPanel status = new JPanel(new BorderLayout());
        status.setOpaque(false);
        status.setBorder(new EmptyBorder(0, 10, 0, 10));
        statusLabel = label("Saved locally", 10, SUBTLE, Font.PLAIN);
        status.add(statusLabel, BorderLayout.WEST);
        JPanel metrics = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        metrics.setOpaque(false);
        wordCountLabel = label("0 words", 10, SUBTLE, Font.PLAIN);
        readTimeLabel = label("1 min read", 10, SUBTLE, Font.PLAIN);
        metrics.add(wordCountLabel);
        metrics.add(readTimeLabel);
        metrics.add(label("UTF-8", 10, SUBTLE, Font.PLAIN));
        status.add(metrics, BorderLayout.EAST);
        return status;
    }

    private JPanel buildInsightPanel() {
        JPanel panel = new RoundedPanel(PANEL, 18);
        panel.setPreferredSize(new Dimension(228, 0));
        panel.setBorder(new EmptyBorder(20, 17, 17, 17));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(sectionLabel("NOTE INTELLIGENCE"));
        panel.add(Box.createVerticalStrut(13));
        JPanel pulse = new RoundedPanel(new Color(36, 31, 63), 14);
        pulse.setBorder(new EmptyBorder(14, 13, 14, 13));
        pulse.setLayout(new BorderLayout(10, 0));
        JLabel pulseIcon = label("✦", 21, AMBER, Font.PLAIN);
        pulse.add(pulseIcon, BorderLayout.WEST);
        JPanel pText = new JPanel(); pText.setOpaque(false); pText.setLayout(new BoxLayout(pText, BoxLayout.Y_AXIS));
        pText.add(label("READY TO THINK", 10, INK, Font.BOLD));
        pText.add(Box.createVerticalStrut(4));
        pText.add(label("Your private writing space", 10, MUTED, Font.PLAIN));
        pulse.add(pText, BorderLayout.CENTER);
        panel.add(pulse);
        panel.add(Box.createVerticalStrut(21));
        panel.add(label("SNAPSHOT", 10, SUBTLE, Font.BOLD));
        panel.add(Box.createVerticalStrut(10));
        panel.add(metricRow("Words", wordCountLabel == null ? "0" : "0", CYAN));
        panel.add(metricRow("Characters", "0", VIOLET));
        panel.add(metricRow("Reading time", "1 min", AMBER));
        panel.add(Box.createVerticalStrut(19));
        panel.add(label("QUICK ACTIONS", 10, SUBTLE, Font.BOLD));
        panel.add(Box.createVerticalStrut(8));
        panel.add(actionRow("⌘", "Command palette", "Ctrl K", "command"));
        panel.add(actionRow("⌁", "Find in note", "Ctrl F", "find"));
        panel.add(actionRow("◉", "Focus mode", "Ctrl ⇧ F", "focus"));
        panel.add(Box.createVerticalGlue());
        JPanel sync = new JPanel(new BorderLayout()); sync.setOpaque(false);
        sync.add(label("AUTOSAVE", 9, SUBTLE, Font.BOLD), BorderLayout.WEST);
        JLabel on = label("●  ON", 9, GREEN, Font.BOLD); sync.add(on, BorderLayout.EAST);
        panel.add(sync);
        return panel;
    }

    private JPanel metricRow(String title, String value, Color accent) {
        JPanel row = new JPanel(new BorderLayout()); row.setOpaque(false); row.setBorder(new EmptyBorder(4, 0, 4, 0));
        row.add(label(title, 11, MUTED, Font.PLAIN), BorderLayout.WEST);
        row.add(label(value, 11, accent, Font.BOLD), BorderLayout.EAST);
        return row;
    }

    private JPanel actionRow(String icon, String title, String shortcut, String command) {
        JPanel row = new JPanel(new BorderLayout(8, 0)); row.setOpaque(false); row.setBorder(new EmptyBorder(7, 0, 7, 0));
        JLabel iconLabel = label(icon, 16, CYAN, Font.PLAIN);
        row.add(iconLabel, BorderLayout.WEST);
        row.add(label(title, 11, MUTED, Font.PLAIN), BorderLayout.CENTER);
        JLabel key = label(shortcut, 9, SUBTLE, Font.BOLD); row.add(key, BorderLayout.EAST);
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        row.addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent e) { runCommand(command); } });
        return row;
    }

    private JLabel sectionLabel(String text) { return label(text, 10, SUBTLE, Font.BOLD); }

    private JPanel navRow(String icon, String text, int count, Color accent, boolean selected) {
        JPanel row = new RoundedPanel(selected ? new Color(30, 47, 68) : PANEL, 9);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 37));
        row.setBorder(new EmptyBorder(7, 9, 7, 9));
        row.setLayout(new BorderLayout(10, 0));
        row.add(label(icon, 15, accent, Font.PLAIN), BorderLayout.WEST);
        row.add(label(text, 12, selected ? INK : MUTED, selected ? Font.BOLD : Font.PLAIN), BorderLayout.CENTER);
        row.add(label(String.valueOf(count), 10, selected ? CYAN : SUBTLE, Font.BOLD), BorderLayout.EAST);
        return row;
    }

    private JButton chipButton(String text, String command) {
        JButton b = new JButton(text);
        b.setActionCommand(command); b.addActionListener(this);
        b.setFont(new Font("Dialog", Font.BOLD, 11)); b.setForeground(MUTED); b.setBackground(PANEL);
        b.setBorder(new EmptyBorder(9, 12, 9, 12)); b.setFocusPainted(false); b.setOpaque(true);
        return b;
    }

    private JButton accentButton(String text, String command) {
        JButton b = new JButton(text); b.setActionCommand(command); b.addActionListener(this);
        b.setFont(new Font("Dialog", Font.BOLD, 11)); b.setForeground(CANVAS); b.setBackground(CYAN);
        b.setBorder(new EmptyBorder(10, 13, 10, 13)); b.setFocusPainted(false); b.setOpaque(true);
        return b;
    }

    private JButton iconButton(String text, String tip, String command) {
        JButton b = chipButton(text, command); b.setToolTipText(tip); b.setFont(new Font("Dialog", Font.BOLD, 16)); b.setBorder(new EmptyBorder(7, 10, 7, 10)); return b;
    }

    private JButton softButton(String text, String command) {
        JButton b = chipButton(text, command); b.setForeground(CYAN); b.setBackground(PANEL_2); b.setBorder(new EmptyBorder(8, 11, 8, 11)); return b;
    }

    private JButton toolButton(String text, String tip, String command) {
        JButton b = new JButton(text); b.setActionCommand(command); b.addActionListener(this); b.setToolTipText(tip);
        b.setFont(new Font("Dialog", text.equals("I") ? Font.ITALIC : Font.BOLD, 13)); b.setForeground(MUTED); b.setBackground(PANEL_2); b.setBorder(new EmptyBorder(6, 10, 6, 10)); b.setFocusPainted(false); b.setOpaque(true); return b;
    }

    private void filterNotes() {
        if (noteModel == null || searchField == null) return;
        String query = searchField.getText();
        if (query.startsWith("Search notes")) query = "";
        query = query.toLowerCase(Locale.ROOT).trim();
        noteModel.clear();
        for (Note note : notes) {
            if (query.isBlank() || (note.title + " " + note.body + " " + note.category).toLowerCase(Locale.ROOT).contains(query)) noteModel.addElement(note);
        }
        if (countLabel != null) countLabel.setText(String.valueOf(noteModel.size()));
    }

    private void selectNote(int index) {
        filterNotes();
        if (noteList != null && noteModel.size() > index) noteList.setSelectedIndex(index);
        else if (noteModel.size() > 0) noteList.setSelectedIndex(0);
    }

    private void loadNote(Note note) {
        syncCurrentNote();
        currentNote = note;
        if (titleField == null || editor == null) return;
        internalUpdate = true;
        titleField.setText(note.title);
        editor.setText(note.body);
        internalUpdate = false;
        updateStats();
        updateLabel.setText("Updated " + note.updated.format(DATE_TIME));
        categoryLabel.setText(note.category.toUpperCase());
        categoryLabel.setForeground(note.accent);
        if (previewMode) renderPreview();
    }

    private void syncCurrentNote() {
        if (currentNote == null || editor == null || internalUpdate) return;
        currentNote.body = editor.getText();
        if (titleField != null && !titleField.getText().isBlank()) currentNote.title = titleField.getText().trim();
        currentNote.updated = LocalDateTime.now();
        if (noteList != null) noteList.repaint();
    }

    private void titleChanged() {
        if (internalUpdate || currentNote == null || titleField == null) return;
        String title = titleField.getText().trim();
        if (!title.isBlank()) currentNote.title = title;
        currentNote.updated = LocalDateTime.now();
        if (noteList != null) noteList.repaint();
    }

    private void contentChanged() {
        if (internalUpdate) return;
        syncCurrentNote();
        updateStats();
        if (previewMode) renderPreview();
        if (statusLabel != null) statusLabel.setText("Unsaved changes · autosaving…");
        if (insightPanel != null) insightPanel.repaint();
    }

    private void updateStats() {
        if (editor == null) return;
        String text = editor.getText();
        int words = text.isBlank() ? 0 : text.trim().split("\\s+").length;
        int chars = text.length();
        int mins = Math.max(1, (int) Math.ceil(words / 200.0));
        if (wordCountLabel != null) wordCountLabel.setText(words + " words");
        if (readTimeLabel != null) readTimeLabel.setText(mins + " min read");
        updateInsightNumbers(words, chars, mins);
    }

    private void updateInsightNumbers(int words, int chars, int mins) {
        if (insightPanel == null) return;
        replaceMetricText(insightPanel, "Words", String.valueOf(words));
        replaceMetricText(insightPanel, "Characters", String.valueOf(chars));
        replaceMetricText(insightPanel, "Reading time", mins + " min");
        insightPanel.revalidate(); insightPanel.repaint();
    }

    private boolean replaceMetricText(Container root, String title, String value) {
        for (Component c : root.getComponents()) {
            if (c instanceof JPanel p && p.getComponentCount() >= 2) {
                Component left = p.getComponent(0), right = p.getComponent(p.getComponentCount() - 1);
                if (left instanceof JLabel l && title.equals(l.getText()) && right instanceof JLabel r) { r.setText(value); return true; }
            }
            if (c instanceof Container child && replaceMetricText(child, title, value)) return true;
        }
        return false;
    }

    private void renderPreview() {
        if (preview == null || editor == null) return;
        String body = editor.getText();
        String html = markdownToHtml(body);
        preview.setText("<html><body style='font-family:Dialog; color:" + hex(INK) + "; font-size:15px; line-height:1.55; width:650px;'>" + html + "</body></html>");
        preview.setCaretPosition(0);
    }

    private String markdownToHtml(String input) {
        String safe = escapeHtml(input);
        String[] lines = safe.split("\\R", -1);
        StringBuilder out = new StringBuilder();
        boolean listOpen = false;
        for (String line : lines) {
            if (line.startsWith("### ")) { closeList(out, listOpen); listOpen = false; out.append("<h3 style='color:").append(hex(CYAN)).append(";'>").append(inline(line.substring(4))).append("</h3>"); }
            else if (line.startsWith("## ")) { closeList(out, listOpen); listOpen = false; out.append("<h2 style='color:").append(hex(VIOLET)).append(";'>").append(inline(line.substring(3))).append("</h2>"); }
            else if (line.startsWith("# ")) { closeList(out, listOpen); listOpen = false; out.append("<h1 style='color:").append(hex(INK)).append("; font-size:27px;'>").append(inline(line.substring(2))).append("</h1>"); }
            else if (line.startsWith("- ") || line.startsWith("* ")) { if (!listOpen) { out.append("<ul>"); listOpen = true; } out.append("<li>").append(inline(line.substring(2))).append("</li>"); }
            else if (line.equals("---")) { closeList(out, listOpen); listOpen = false; out.append("<hr style='border:0;border-top:1px solid ").append(hex(BORDER)).append(";'>"); }
            else if (line.isBlank()) { closeList(out, listOpen); listOpen = false; out.append("<div style='height:9px;'></div>"); }
            else { closeList(out, listOpen); listOpen = false; out.append("<p>").append(inline(line)).append("</p>"); }
        }
        closeList(out, listOpen);
        return out.toString();
    }

    private void closeList(StringBuilder out, boolean open) { if (open) out.append("</ul>"); }
    private String escapeHtml(String s) { return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;"); }
    private String inline(String s) {
        s = s.replaceAll("\\*\\*(.+?)\\*\\*", "<strong>$1</strong>");
        s = s.replaceAll("(?<!\\*)\\*([^*]+)\\*(?!\\*)", "<em>$1</em>");
        s = s.replaceAll("`([^`]+)`", "<code style='color:" + hex(AMBER) + ";'>$1</code>");
        return s;
    }

    private void runCommand(String command) {
        switch (command) {
            case "new" -> newNote();
            case "theme" -> { darkMode = !darkMode; JOptionPane.showMessageDialog(this, "NoteFlow is optimized for a dark, distraction-free workspace.\nTheme controls are ready for your next iteration.", "Theme", JOptionPane.INFORMATION_MESSAGE); }
            case "command" -> showCommandPalette();
            case "preview" -> togglePreview();
            case "focus" -> toggleFocus();
            case "export" -> exportHtml();
            case "delete" -> deleteCurrent();
            case "bold" -> wrapSelection("**", "**");
            case "italic" -> wrapSelection("*", "*");
            case "heading" -> prefixSelection("## ");
            case "bullet" -> prefixSelection("- ");
            case "link" -> insertLink();
            case "smaller" -> resizeEditor(-1);
            case "larger" -> resizeEditor(1);
            case "find" -> findText();
        }
    }

    private void newNote() {
        syncCurrentNote();
        Note note = new Note("Untitled note", "Start writing here…", "New", false, CYAN);
        notes.add(0, note);
        filterNotes();
        noteList.setSelectedValue(note, true);
        titleField.requestFocusInWindow();
        titleField.selectAll();
    }

    private void deleteCurrent() {
        if (currentNote == null || notes.size() == 1) return;
        int confirm = JOptionPane.showConfirmDialog(this, "Delete “" + currentNote.title + "”?", "Delete note", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) { notes.remove(currentNote); filterNotes(); selectNote(0); }
    }

    private void togglePreview() {
        syncCurrentNote(); previewMode = !previewMode;
        if (previewMode) renderPreview();
        cardLayout.show(mainCard, previewMode ? "preview" : "edit");
        if (!previewMode) editor.requestFocusInWindow();
    }

    private void toggleFocus() {
        focusMode = !focusMode;
        if (focusMode) {
            getContentPane().removeAll();
            JPanel focus = new JPanel(new BorderLayout(0, 18)); focus.setBackground(canvas()); focus.setBorder(new EmptyBorder(36, 120, 42, 120));
            JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false);
            top.add(label("FOCUS MODE  ·  " + (currentNote == null ? "" : currentNote.title), 10, CYAN, Font.BOLD), BorderLayout.WEST);
            JButton exit = softButton("Exit focus", "focus"); top.add(exit, BorderLayout.EAST); focus.add(top, BorderLayout.NORTH);
            editor.setFont(new Font("Dialog", Font.PLAIN, 20)); editor.setBorder(new EmptyBorder(20, 28, 30, 28));
            focus.add(editorScroll, BorderLayout.CENTER);
            JLabel hint = label("Your notes are private and autosaved locally  ·  Ctrl ⇧ F to exit", 10, SUBTLE, Font.PLAIN); focus.add(hint, BorderLayout.SOUTH);
            add(focus); revalidate(); repaint(); editor.requestFocusInWindow();
        } else buildUI();
    }

    private void resizeEditor(int delta) { editorSize = Math.max(13, Math.min(25, editorSize + delta)); editor.setFont(new Font("Dialog", Font.PLAIN, editorSize)); }
    private void wrapSelection(String before, String after) { int start = editor.getSelectionStart(), end = editor.getSelectionEnd(); editor.replaceRange(before + editor.getSelectedText() + after, start, end); editor.select(start + before.length(), end + before.length()); }
    private void prefixSelection(String prefix) { int pos = editor.getSelectionStart(); editor.insert(prefix, pos); }
    private void insertLink() { String url = JOptionPane.showInputDialog(this, "Paste a URL", "Insert link", JOptionPane.PLAIN_MESSAGE); if (url != null && !url.isBlank()) editor.insert("[link](" + url.trim() + ")", editor.getCaretPosition()); }

    private void findText() {
        String query = JOptionPane.showInputDialog(this, "Find text in this note", "Find", JOptionPane.PLAIN_MESSAGE);
        if (query == null || query.isBlank()) return;
        String content = editor.getText().toLowerCase(Locale.ROOT); int index = content.indexOf(query.toLowerCase(Locale.ROOT));
        if (index >= 0) { editor.requestFocusInWindow(); editor.select(index, index + query.length()); }
        else JOptionPane.showMessageDialog(this, "No match found in this note.", "Find", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showCommandPalette() {
        String[] commands = {"New note", "Preview markdown", "Focus mode", "Find in note", "Export HTML", "Save as markdown"};
        String choice = (String) JOptionPane.showInputDialog(this, "Quickly jump to an action", "Command palette", JOptionPane.PLAIN_MESSAGE, null, commands, commands[0]);
        if (choice == null) return;
        switch (choice) { case "New note" -> newNote(); case "Preview markdown" -> togglePreview(); case "Focus mode" -> toggleFocus(); case "Find in note" -> findText(); case "Export HTML" -> exportHtml(); case "Save as markdown" -> saveMarkdown(); }
    }

    private void exportHtml() {
        if (currentNote == null) return;
        JFileChooser chooser = new JFileChooser(); chooser.setSelectedFile(new File(currentNote.title.replaceAll("[^a-zA-Z0-9-_]", "_") + ".html"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        String document = "<!doctype html><html><head><meta charset='UTF-8'><title>" + escapeHtml(currentNote.title) + "</title></head><body style='max-width:760px;margin:60px auto;font:16px/1.65 system-ui;color:#1e293b'>" + markdownToHtml(currentNote.body) + "</body></html>";
        try { Files.writeString(chooser.getSelectedFile().toPath(), document, StandardCharsets.UTF_8); statusLabel.setText("Exported HTML · " + chooser.getSelectedFile().getName()); } catch (IOException ex) { showError("Could not export HTML", ex); }
    }

    private void saveMarkdown() {
        if (currentNote == null) return; syncCurrentNote(); JFileChooser chooser = new JFileChooser(); chooser.setSelectedFile(new File(currentNote.title.replaceAll("[^a-zA-Z0-9-_]", "_") + ".md"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try { Files.writeString(chooser.getSelectedFile().toPath(), "# " + currentNote.title + "\n\n" + currentNote.body, StandardCharsets.UTF_8); statusLabel.setText("Saved markdown · " + chooser.getSelectedFile().getName()); } catch (IOException ex) { showError("Could not save markdown", ex); }
    }

    private void openMarkdown() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            String content = Files.readString(chooser.getSelectedFile().toPath(), StandardCharsets.UTF_8);
            String title = chooser.getSelectedFile().getName().replaceFirst("\\.[^.]+$", "");
            if (content.startsWith("# ")) { int lineEnd = content.indexOf('\n'); if (lineEnd > 0) { title = content.substring(2, lineEnd).trim(); content = content.substring(lineEnd).replaceFirst("^\\s+", ""); } }
            Note note = new Note(title, content, "Imported", false, GREEN); notes.add(0, note); filterNotes(); noteList.setSelectedValue(note, true);
        } catch (IOException ex) { showError("Could not open file", ex); }
    }

    private void confirmExit() { syncCurrentNote(); if (autosaveTimer != null) autosaveTimer.stop(); dispose(); }
    private void showError(String message, Exception ex) { JOptionPane.showMessageDialog(this, message + ": " + ex.getMessage(), "NoteFlow", JOptionPane.ERROR_MESSAGE); }

    @Override public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "new" -> newNote(); case "theme" -> { darkMode = !darkMode; buildUI(); selectNote(0); }
            case "command" -> showCommandPalette(); case "export" -> exportHtml(); case "delete" -> deleteCurrent();
            case "preview" -> togglePreview(); case "focus" -> toggleFocus(); case "find" -> findText();
            case "bold", "italic", "heading", "bullet", "link", "smaller", "larger" -> runCommand(e.getActionCommand());
        }
    }

    private void installShortcuts() {
        JRootPane root = getRootPane(); InputMap im = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW); ActionMap am = root.getActionMap();
        bind(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK), "new", this::newNote);
        bind(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK), "open", this::openMarkdown);
        bind(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), "save", this::saveMarkdown);
        bind(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_K, InputEvent.CTRL_DOWN_MASK), "command", this::showCommandPalette);
        bind(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK), "find", this::findText);
        bind(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_P, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK), "preview", this::togglePreview);
        bind(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK), "focus", this::toggleFocus);
    }

    private void bind(InputMap im, ActionMap am, KeyStroke key, String name, Runnable action) { im.put(key, name); am.put(name, new AbstractAction() { @Override public void actionPerformed(ActionEvent e) { action.run(); } }); }

    private JLabel label(String text, int size, Color color, int style) { JLabel l = new JLabel(text); l.setFont(new Font("Dialog", style, size)); l.setForeground(color); return l; }
    private Color canvas() { return darkMode ? CANVAS : new Color(242, 246, 252); }
    private String hex(Color color) { return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue()); }

    private class NoteCellRenderer extends JPanel implements ListCellRenderer<Note> {
        private final JLabel pin = label("★", 11, AMBER, Font.PLAIN);
        private final JLabel title = label("", 12, INK, Font.BOLD);
        private final JLabel previewText = label("", 10, MUTED, Font.PLAIN);
        private final JLabel time = label("", 9, SUBTLE, Font.PLAIN);
        NoteCellRenderer() { setLayout(new BorderLayout(8, 3)); setBorder(new EmptyBorder(9, 9, 9, 7)); JPanel copy = new JPanel(); copy.setOpaque(false); copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS)); copy.add(title); copy.add(Box.createVerticalStrut(3)); copy.add(previewText); add(copy, BorderLayout.CENTER); add(time, BorderLayout.SOUTH); add(pin, BorderLayout.EAST); }
        @Override public Component getListCellRendererComponent(JList<? extends Note> list, Note value, int index, boolean selected, boolean focus) { setBackground(selected ? new Color(30, 47, 68) : PANEL); title.setText(value.title); title.setForeground(selected ? INK : MUTED); String oneLine = value.body.replaceAll("\\s+", " ").trim(); previewText.setText(oneLine.length() > 28 ? oneLine.substring(0, 28) + "…" : oneLine); time.setText(value.updated.format(TIME)); pin.setVisible(value.pinned); return this; }
    }

    private static class Note {
        String title, body, category; boolean pinned; LocalDateTime updated; Color accent;
        Note(String title, String body, String category, boolean pinned, Color accent) { this.title = title; this.body = body; this.category = category; this.pinned = pinned; this.accent = accent; this.updated = LocalDateTime.now(); }
        @Override public String toString() { return title; }
    }

    private static class RoundedPanel extends JPanel {
        private final Color fill; private final int radius;
        RoundedPanel(Color fill, int radius) { this.fill = fill; this.radius = radius; setOpaque(false); }
        @Override protected void paintComponent(Graphics g) { Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g2.setColor(fill); g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radius, radius)); g2.dispose(); super.paintComponent(g); }
    }

    private static class LineNumberView extends JComponent {
        private final JTextArea textArea;
        LineNumberView(JTextArea textArea) { this.textArea = textArea; setPreferredSize(new Dimension(45, 0)); textArea.getDocument().addDocumentListener(new SimpleDocumentListener() { public void changedUpdate(DocumentEvent e){ repaint(); } public void insertUpdate(DocumentEvent e){ repaint(); } public void removeUpdate(DocumentEvent e){ repaint(); } }); }
        @Override protected void paintComponent(Graphics g) { super.paintComponent(g); g.setColor(CANVAS); g.fillRect(0, 0, getWidth(), getHeight()); g.setFont(new Font("Monospaced", Font.PLAIN, 11)); g.setColor(SUBTLE); int line = 1; try { int top = textArea.viewToModel2D(new Point(0, 0)); int bottom = textArea.viewToModel2D(new Point(0, textArea.getHeight())); for (int offset = top; offset <= bottom && offset >= 0; ) { int y = textArea.modelToView2D(offset).getBounds().y + textArea.getFontMetrics(textArea.getFont()).getAscent() + 5; g.drawString(String.valueOf(line++), 17, y); int next = Utilities.getRowEnd(textArea, offset) + 1; if (next <= offset) break; offset = next; } } catch (Exception ignored) {} }
    }

    private abstract static class SimpleDocumentListener implements DocumentListener { public abstract void changedUpdate(DocumentEvent e); }

    public static void main(String[] args) { SwingUtilities.invokeLater(() -> { AdvanceNotepad app = new AdvanceNotepad(); app.installShortcuts(); app.setVisible(true); }); }
}
