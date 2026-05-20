import javax.swing.*;
import javax.swing.text.*;
import javax.swing.text.rtf.RTFEditorKit;
import javax.swing.undo.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.List;

public class notpad {

    static JFrame frame;
    static JTextPane textPane;
    static JLabel statusBar;
    static File currentFile = null;
    static UndoManager undoManager = new UndoManager();

    // AI PANEL COMPONENTS
    static JPanel aiPanel;
    static JTextArea aiChatArea;
    static JTextField aiChatInput;
    static JLabel aiStatusLabel;
    static boolean aiPanelVisible = false;
    static List<Map<String, String>> chatHistory = new ArrayList<>();

    // GROQ API KEY
    // Set your API key here or via environment variable GROQ_API_KEY
    static String API_KEY = System.getenv("GROQ_API_KEY") != null
            ? System.getenv("GROQ_API_KEY")
            : "YOUR_GROQ_API_KEY_HERE";

    static final String API_URL = "https://api.groq.com/openai/v1/chat/completions";
    static final String MODEL   = "llama-3.3-70b-versatile";

    public static void main(String[] args) {

        // FRAME
        frame = new JFrame("ማስታወሻ");

        // TEXT PANE
        textPane = new JTextPane();
        textPane.setFont(new Font("Courier New", Font.PLAIN, 16));
        JScrollPane scrollPane = new JScrollPane(textPane);

        // STATUS BAR
        statusBar = new JLabel(" Ready");
        statusBar.setBorder(BorderFactory.createEtchedBorder());

        // MENU BAR
        JMenuBar menuBar = new JMenuBar();

        // FILE MENU
        JMenu fileMenu = new JMenu("File");
        JMenuItem newItem      = new JMenuItem("New");
        JMenuItem openItem     = new JMenuItem("Open");
        JMenuItem saveItem     = new JMenuItem("Save");
        JMenuItem saveAsItem   = new JMenuItem("Save As");
        JMenuItem insertImgItem= new JMenuItem("Insert Image");
        JMenuItem exitItem     = new JMenuItem("Exit");
        fileMenu.add(newItem); fileMenu.add(openItem);
        fileMenu.add(saveItem); fileMenu.add(saveAsItem);
        fileMenu.add(insertImgItem); fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // EDIT MENU
        JMenu editMenu = new JMenu("Edit");
        JMenuItem undoItem    = new JMenuItem("Undo");
        JMenuItem redoItem    = new JMenuItem("Redo");
        JMenuItem cutItem     = new JMenuItem("Cut");
        JMenuItem copyItem    = new JMenuItem("Copy");
        JMenuItem pasteItem   = new JMenuItem("Paste");
        JMenuItem findItem    = new JMenuItem("Find");
        JMenuItem replaceItem = new JMenuItem("Replace");
        editMenu.add(undoItem); editMenu.add(redoItem); editMenu.addSeparator();
        editMenu.add(cutItem); editMenu.add(copyItem); editMenu.add(pasteItem); editMenu.addSeparator();
        editMenu.add(findItem); editMenu.add(replaceItem);

        // VIEW MENU
        JMenu viewMenu = new JMenu("View");
        JMenuItem darkModeItem  = new JMenuItem("Dark Mode");
        JMenuItem lightModeItem = new JMenuItem("Light Mode");
        JMenuItem zoomInItem    = new JMenuItem("Zoom In");
        JMenuItem zoomOutItem   = new JMenuItem("Zoom Out");
        viewMenu.add(darkModeItem); viewMenu.add(lightModeItem);
        viewMenu.addSeparator(); viewMenu.add(zoomInItem); viewMenu.add(zoomOutItem);

        // AI MENU
        JMenu aiMenu = new JMenu("AI Assistant");
        JMenuItem toggleAIItem          = new JMenuItem("Toggle AI Panel   (Ctrl+Shift+A)");
        JMenuItem continueWritingItem   = new JMenuItem("Continue Writing");
        JMenuItem summarizeItem         = new JMenuItem("Summarize Selected Text");
        JMenuItem fixGrammarItem        = new JMenuItem("Fix Grammar");
        JMenuItem rewriteProfItem       = new JMenuItem("Rewrite Professionally");
        JMenuItem translateItem         = new JMenuItem("Translate Text");
        JMenuItem generateIdeasItem     = new JMenuItem("Generate Ideas");
        JMenuItem explainCodeItem       = new JMenuItem("Explain Code");
        JMenuItem setApiKeyItem         = new JMenuItem("Set API Key...");

        aiMenu.add(toggleAIItem);
        aiMenu.addSeparator();
        aiMenu.add(continueWritingItem);
        aiMenu.add(summarizeItem);
        aiMenu.add(fixGrammarItem);
        aiMenu.add(rewriteProfItem);
        aiMenu.add(translateItem);
        aiMenu.add(generateIdeasItem);
        aiMenu.add(explainCodeItem);
        aiMenu.addSeparator();
        aiMenu.add(setApiKeyItem);

        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(viewMenu);
        menuBar.add(aiMenu);
        frame.setJMenuBar(menuBar);

        // AI PANEL
        aiPanel = buildAIPanel();
        aiPanel.setVisible(false);

        //  MAIN SPLIT PANE
        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT, scrollPane, aiPanel);
        splitPane.setResizeWeight(0.65);
        splitPane.setDividerSize(5);
        splitPane.setContinuousLayout(true);

        //  SHORTCUTS
        newItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK));
        openItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        undoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK));
        redoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK));
        findItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK));
        toggleAIItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A,
                InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK));

        // UNDO MANAGER
        textPane.getDocument().addUndoableEditListener(e -> undoManager.addEdit(e.getEdit()));

        // STATUS BAR UPDATE
        textPane.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateStatusBar(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateStatusBar(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateStatusBar(); }
        });

        //  FILE ACTIONS
        newItem.addActionListener(e -> { textPane.setText(""); currentFile = null; frame.setTitle("Untitled - Notepad"); });
        openItem.addActionListener(e -> openFile());
        saveItem.addActionListener(e -> saveFile());
        saveAsItem.addActionListener(e -> saveAsFile());
        exitItem.addActionListener(e -> exitApplication());

        //  EDIT ACTIONS
        cutItem.addActionListener(e -> textPane.cut());
        copyItem.addActionListener(e -> textPane.copy());
        pasteItem.addActionListener(e -> textPane.paste());
        undoItem.addActionListener(e -> { if (undoManager.canUndo()) undoManager.undo(); });
        redoItem.addActionListener(e -> { if (undoManager.canRedo()) undoManager.redo(); });

        findItem.addActionListener(e -> {
            String find = JOptionPane.showInputDialog(frame, "Find:");
            if (find == null) return;
            String text = textPane.getText();
            int index = text.indexOf(find);
            if (index >= 0) { textPane.requestFocus(); textPane.select(index, index + find.length()); }
            else JOptionPane.showMessageDialog(frame, "Text not found");
        });

        replaceItem.addActionListener(e -> {
            String oldText = JOptionPane.showInputDialog(frame, "Find:");
            if (oldText == null) return;
            String newText = JOptionPane.showInputDialog(frame, "Replace with:");
            if (newText == null) return;
            textPane.setText(textPane.getText().replace(oldText, newText));
        });

        // VIEW ACTIONS
        insertImgItem.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                ImageIcon icon = new ImageIcon(new ImageIcon(file.getAbsolutePath())
                        .getImage().getScaledInstance(300, 300, Image.SCALE_SMOOTH));
                textPane.insertIcon(icon);
                try { textPane.getDocument().insertString(textPane.getDocument().getLength(), "\n", null); }
                catch (Exception ex) { ex.printStackTrace(); }
            }
        });

        darkModeItem.addActionListener(e -> {
            textPane.setBackground(new Color(30, 30, 30));
            textPane.setForeground(new Color(220, 220, 220));
            aiChatArea.setBackground(new Color(25, 25, 25));
            aiChatArea.setForeground(new Color(210, 210, 210));
            statusBar.setBackground(Color.BLACK); statusBar.setForeground(Color.WHITE);
        });

        lightModeItem.addActionListener(e -> {
            textPane.setBackground(Color.WHITE); textPane.setForeground(Color.BLACK);
            aiChatArea.setBackground(new Color(248, 248, 248)); aiChatArea.setForeground(Color.BLACK);
            statusBar.setBackground(Color.WHITE); statusBar.setForeground(Color.BLACK);
        });

        zoomInItem.addActionListener(e -> {
            Font f = textPane.getFont();
            textPane.setFont(new Font(f.getName(), f.getStyle(), f.getSize() + 2));
        });
        zoomOutItem.addActionListener(e -> {
            Font f = textPane.getFont(); int sz = f.getSize() - 2;
            if (sz >= 8) textPane.setFont(new Font(f.getName(), f.getStyle(), sz));
        });

        //  AI MENU ACTIONS
        toggleAIItem.addActionListener(e -> toggleAIPanel(splitPane));

        continueWritingItem.addActionListener(e -> {
            showAIPanel(splitPane);
            String text = getDocumentText();
            if (text.trim().isEmpty()) { appendAIMessage("System", "Please write something first."); return; }
            runAITask("Continue Writing", "Continue writing the following text naturally, matching the tone and style. Add 2-3 more paragraphs:\n\n" + text, true);
        });

        summarizeItem.addActionListener(e -> {
            showAIPanel(splitPane);
            String selected = textPane.getSelectedText();
            String input = (selected != null && !selected.trim().isEmpty()) ? selected : getDocumentText();
            if (input.trim().isEmpty()) { appendAIMessage("System", "No text to summarize."); return; }
            runAITask("Summarize", "Please provide a concise summary of the following text:\n\n" + input, false);
        });

        fixGrammarItem.addActionListener(e -> {
            showAIPanel(splitPane);
            String selected = textPane.getSelectedText();
            String input = (selected != null && !selected.trim().isEmpty()) ? selected : getDocumentText();
            if (input.trim().isEmpty()) { appendAIMessage("System", "No text to fix."); return; }
            runAITask("Fix Grammar", "Fix the grammar, spelling, and punctuation of the following text. Return only the corrected text:\n\n" + input, false);
        });

        rewriteProfItem.addActionListener(e -> {
            showAIPanel(splitPane);
            String selected = textPane.getSelectedText();
            String input = (selected != null && !selected.trim().isEmpty()) ? selected : getDocumentText();
            if (input.trim().isEmpty()) { appendAIMessage("System", "No text to rewrite."); return; }
            runAITask("Rewrite Professionally", "Rewrite the following text in a professional, polished tone:\n\n" + input, false);
        });

        translateItem.addActionListener(e -> {
            showAIPanel(splitPane);
            String[] langs = {"Spanish", "French", "German", "Arabic", "Chinese (Simplified)",
                    "Japanese", "Portuguese", "Italian", "Russian", "Hindi", "Amharic"};
            String lang = (String) JOptionPane.showInputDialog(frame, "Translate to:",
                    "Translate", JOptionPane.QUESTION_MESSAGE, null, langs, langs[0]);
            if (lang == null) return;
            String selected = textPane.getSelectedText();
            String input = (selected != null && !selected.trim().isEmpty()) ? selected : getDocumentText();
            if (input.trim().isEmpty()) { appendAIMessage("System", "No text to translate."); return; }
            runAITask("Translate to " + lang, "Translate the following text to " + lang + ":\n\n" + input, false);
        });

        generateIdeasItem.addActionListener(e -> {
            showAIPanel(splitPane);
            String topic = JOptionPane.showInputDialog(frame, "Generate ideas about:");
            if (topic == null || topic.trim().isEmpty()) return;
            runAITask("Generate Ideas", "Generate 7 creative and diverse ideas related to: " + topic, false);
        });

        explainCodeItem.addActionListener(e -> {
            showAIPanel(splitPane);
            String selected = textPane.getSelectedText();
            String input = (selected != null && !selected.trim().isEmpty()) ? selected : getDocumentText();
            if (input.trim().isEmpty()) { appendAIMessage("System", "No code to explain."); return; }
            runAITask("Explain Code", "Explain what the following code does, step by step:\n\n" + input, false);
        });

        setApiKeyItem.addActionListener(e -> {
            JPasswordField pwd = new JPasswordField(30);
            pwd.setText(API_KEY.equals("YOUR_API_KEY_HERE") ? "" : API_KEY);
            int ok = JOptionPane.showConfirmDialog(frame,
                    new Object[]{"Enter your Anthropic API Key:", pwd},
                    "Set API Key", JOptionPane.OK_CANCEL_OPTION);
            if (ok == JOptionPane.OK_OPTION) {
                String key = new String(pwd.getPassword()).trim();
                if (!key.isEmpty()) {
                    API_KEY = key;
                    appendAIMessage("System", "API key updated successfully.");
                }
            }
        });

        //  AUTO SAVE
        new javax.swing.Timer(30000, e -> {
            if (currentFile != null) { saveFile(); statusBar.setText(" Auto Saved"); }
        }).start();

        // WINDOW CLOSE
        frame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { exitApplication(); }
        });

        //  FRAME SETTINGS
        frame.add(splitPane, BorderLayout.CENTER);
        frame.add(statusBar, BorderLayout.SOUTH);
        frame.setSize(1100, 700);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setVisible(true);
    }


    //  BUILD AI PANEL

    static JPanel buildAIPanel() {

        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setPreferredSize(new Dimension(380, 0));
        panel.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(180, 180, 180)));
        panel.setBackground(new Color(245, 245, 250));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(50, 60, 80));
        header.setBorder(new EmptyBorder(10, 14, 10, 14));

        JLabel title = new JLabel("✦ AI Assistant");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(Color.WHITE);

        aiStatusLabel = new JLabel("Ready");
        aiStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        aiStatusLabel.setForeground(new Color(170, 200, 255));

        header.add(title, BorderLayout.WEST);
        header.add(aiStatusLabel, BorderLayout.EAST);

        // Quick Action Buttons
        JPanel btnPanel = new JPanel(new GridLayout(4, 2, 4, 4));
        btnPanel.setBackground(new Color(238, 240, 248));
        btnPanel.setBorder(new EmptyBorder(8, 8, 8, 8));

        String[][] actions = {
                {"✍ Continue", "continue"},
                {"📋 Summarize", "summarize"},
                {"✔ Fix Grammar", "grammar"},
                {"💼 Rewrite Pro", "rewrite"},
                {"🌐 Translate", "translate"},
                {"💡 Ideas", "ideas"},
                {"🔍 Explain Code", "explain"},
                {"🗑 Clear Chat", "clear"}
        };

        for (String[] action : actions) {
            JButton btn = new JButton(action[0]);
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            btn.setBackground(new Color(255, 255, 255));
            btn.setForeground(new Color(40, 50, 70));
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 205, 220)),
                    new EmptyBorder(5, 4, 5, 4)));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setFocusPainted(false);

            btn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(235, 240, 255)); }
                public void mouseExited(MouseEvent e)  { btn.setBackground(Color.WHITE); }
            });

            final String cmd = action[1];
            btn.addActionListener(e -> handleQuickAction(cmd));
            btnPanel.add(btn);
        }

        // Chat Area
        aiChatArea = new JTextArea();
        aiChatArea.setEditable(false);
        aiChatArea.setLineWrap(true);
        aiChatArea.setWrapStyleWord(true);
        aiChatArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        aiChatArea.setBackground(new Color(248, 249, 252));
        aiChatArea.setForeground(new Color(30, 35, 45));
        aiChatArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        aiChatArea.setText("👋 Hi! I'm your AI writing assistant.\n\nSelect text or use the buttons above to get started.\n\nYou can also type a message below to chat with me.\n");

        JScrollPane chatScroll = new JScrollPane(aiChatArea);
        chatScroll.setBorder(null);

        // Chat Input
        JPanel inputPanel = new JPanel(new BorderLayout(4, 0));
        inputPanel.setBackground(new Color(230, 232, 240));
        inputPanel.setBorder(new EmptyBorder(8, 8, 8, 8));

        aiChatInput = new JTextField();
        aiChatInput.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        aiChatInput.setBackground(Color.WHITE);
        aiChatInput.setForeground(new Color(30, 35, 45));
        aiChatInput.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 185, 210)),
                new EmptyBorder(6, 8, 6, 8)));
        aiChatInput.setToolTipText("Type a message and press Enter...");

        JButton sendBtn = new JButton("Send");
        sendBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        sendBtn.setBackground(new Color(50, 60, 80));
        sendBtn.setForeground(Color.WHITE);
        sendBtn.setBorder(new EmptyBorder(6, 14, 6, 14));
        sendBtn.setFocusPainted(false);
        sendBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        ActionListener sendAction = e -> {
            String msg = aiChatInput.getText().trim();
            if (!msg.isEmpty()) {
                aiChatInput.setText("");
                sendChatMessage(msg);
            }
        };

        sendBtn.addActionListener(sendAction);
        aiChatInput.addActionListener(sendAction);

        inputPanel.add(aiChatInput, BorderLayout.CENTER);
        inputPanel.add(sendBtn, BorderLayout.EAST);

        // ----- Assemble -----
        JPanel topSection = new JPanel(new BorderLayout());
        topSection.add(header, BorderLayout.NORTH);
        topSection.add(btnPanel, BorderLayout.CENTER);

        panel.add(topSection, BorderLayout.NORTH);
        panel.add(chatScroll, BorderLayout.CENTER);
        panel.add(inputPanel, BorderLayout.SOUTH);

        return panel;
    }


    //  HANDLE QUICK ACTION BUTTONS

    static void handleQuickAction(String cmd) {
        String selected = textPane.getSelectedText();
        String full     = getDocumentText();
        String input    = (selected != null && !selected.trim().isEmpty()) ? selected : full;

        switch (cmd) {
            case "continue":
                if (full.trim().isEmpty()) { appendAIMessage("System", "Please write some text first."); return; }
                runAITask("Continue Writing", "Continue writing the following text naturally:\n\n" + full, true);
                break;
            case "summarize":
                if (input.trim().isEmpty()) { appendAIMessage("System", "No text to summarize."); return; }
                runAITask("Summarize", "Provide a concise summary of:\n\n" + input, false);
                break;
            case "grammar":
                if (input.trim().isEmpty()) { appendAIMessage("System", "No text to fix."); return; }
                runAITask("Fix Grammar", "Fix grammar, spelling, and punctuation. Return only the corrected text:\n\n" + input, false);
                break;
            case "rewrite":
                if (input.trim().isEmpty()) { appendAIMessage("System", "No text to rewrite."); return; }
                runAITask("Rewrite Professionally", "Rewrite in a professional, polished tone:\n\n" + input, false);
                break;
            case "translate": {
                String[] langs = {"Spanish","French","German","Arabic","Chinese","Japanese","Portuguese","Italian","Russian","Hindi","Amharic"};
                String lang = (String) JOptionPane.showInputDialog(frame, "Translate to:",
                        "Translate", JOptionPane.QUESTION_MESSAGE, null, langs, langs[0]);
                if (lang == null) return;
                if (input.trim().isEmpty()) { appendAIMessage("System", "No text to translate."); return; }
                runAITask("Translate to " + lang, "Translate to " + lang + ":\n\n" + input, false);
                break;
            }
            case "ideas": {
                String topic = JOptionPane.showInputDialog(frame, "Generate ideas about:");
                if (topic == null || topic.trim().isEmpty()) return;
                runAITask("Generate Ideas", "Generate 7 creative ideas about: " + topic, false);
                break;
            }
            case "explain":
                if (input.trim().isEmpty()) { appendAIMessage("System", "No code to explain."); return; }
                runAITask("Explain Code", "Explain what this code does step by step:\n\n" + input, false);
                break;
            case "clear":
                aiChatArea.setText("Chat cleared. How can I help you?\n\n");
                chatHistory.clear();
                break;
        }
    }


    //  CHAT SIDEBAR - send a free-form message

    static void sendChatMessage(String userMessage) {
        appendAIMessage("You", userMessage);
        chatHistory.add(Map.of("role", "user", "content", userMessage));

        aiStatusLabel.setText("Thinking...");

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            protected String doInBackground() {
                return callClaudeAPI(chatHistory, null);
            }
            protected void done() {
                try {
                    String reply = get();
                    appendAIMessage("AI", reply);
                    chatHistory.add(Map.of("role", "assistant", "content", reply));
                    aiStatusLabel.setText("Ready");
                } catch (Exception ex) {
                    appendAIMessage("Error", "Request failed: " + ex.getMessage());
                    aiStatusLabel.setText("Error");
                }
            }
        };
        worker.execute();
    }


    //  RUN A ONE-SHOT AI TASK

    static void runAITask(String taskName, String prompt, boolean offerInsert) {
        appendAIMessage("Task", "Running: " + taskName + "...");
        aiStatusLabel.setText("Working...");

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "user", "content", prompt));

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            protected String doInBackground() {
                return callClaudeAPI(messages, null);
            }
            protected void done() {
                try {
                    String result = get();
                    appendAIMessage(taskName, result);
                    aiStatusLabel.setText("Ready");

                    if (offerInsert) {
                        int choice = JOptionPane.showConfirmDialog(frame,
                                "Insert AI output into document?",
                                "Insert Text", JOptionPane.YES_NO_OPTION);
                        if (choice == JOptionPane.YES_OPTION) insertIntoDocument(result);
                    } else {
                        int choice = JOptionPane.showConfirmDialog(frame,
                                "Replace selected/all text with AI output?",
                                "Replace Text", JOptionPane.YES_NO_OPTION);
                        if (choice == JOptionPane.YES_OPTION) {
                            String sel = textPane.getSelectedText();
                            if (sel != null && !sel.isEmpty()) {
                                textPane.replaceSelection(result);
                            } else {
                                textPane.setText(result);
                            }
                        }
                    }
                } catch (Exception ex) {
                    appendAIMessage("Error", "Request failed: " + ex.getMessage());
                    aiStatusLabel.setText("Error");
                }
            }
        };
        worker.execute();
    }


    //  CALL GROQ API  (OpenAI-compatible format, Java 11+)

    static String callClaudeAPI(List<Map<String, String>> messages, String systemPrompt) {
        try {
            String sysPromptFinal = systemPrompt != null ? systemPrompt
                    : "You are a helpful writing assistant integrated into a text editor. Be concise and practical.";

            // Build messages array — prepend system message
            StringBuilder msgsJson = new StringBuilder("[");
            msgsJson.append("{\"role\":\"system\",\"content\":\"")
                    .append(escapeJson(sysPromptFinal)).append("\"}");

            for (Map<String, String> m : messages) {
                msgsJson.append(",{\"role\":\"").append(escapeJson(m.get("role")))
                        .append("\",\"content\":\"").append(escapeJson(m.get("content"))).append("\"}");
            }
            msgsJson.append("]");

            String body = "{\"model\":\"" + MODEL + "\","
                    + "\"max_tokens\":1000,"
                    + "\"messages\":" + msgsJson + "}";

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + API_KEY)
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            String responseBody = response.body();

            // Parse Groq/OpenAI response: choices[0].message.content
            int contentIdx = responseBody.indexOf("\"content\":\"");
            if (contentIdx == -1) {
                int errStart = responseBody.indexOf("\"message\":\"");
                if (errStart != -1) {
                    int s = errStart + 11;
                    int end = responseBody.indexOf("\"", s);
                    return "API Error: " + responseBody.substring(s, end);
                }
                return "Unexpected response. Check your API key.";
            }

            int s = contentIdx + 11;
            StringBuilder sb = new StringBuilder();
            int idx = s;
            while (idx < responseBody.length()) {
                char c = responseBody.charAt(idx);
                if (c == '\\' && idx + 1 < responseBody.length()) {
                    char next = responseBody.charAt(idx + 1);
                    if (next == '"')  { sb.append('"');  idx += 2; continue; }
                    if (next == 'n')  { sb.append('\n'); idx += 2; continue; }
                    if (next == 't')  { sb.append('\t'); idx += 2; continue; }
                    if (next == '\\') { sb.append('\\'); idx += 2; continue; }
                }
                if (c == '"') break;
                sb.append(c);
                idx++;
            }
            return sb.toString().trim();

        } catch (Exception e) {
            return "Error: " + e.getMessage() + "\n\nMake sure your Groq API key is set via AI Assistant > Set API Key...";
        }
    }

    static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }


    //  HELPERS

    static void appendAIMessage(String role, String message) {
        SwingUtilities.invokeLater(() -> {
            String sep = "─".repeat(40);
            String current = aiChatArea.getText();
            String header = switch (role) {
                case "You"    -> "\n[You]\n";
                case "AI"     -> "\n[Assistant]\n";
                case "Error"  -> "\n[⚠ Error]\n";
                case "System" -> "\n[System]\n";
                default       -> "\n[" + role + "]\n";
            };
            aiChatArea.setText(current + header + message + "\n" + sep + "\n");

            aiChatArea.setCaretPosition(aiChatArea.getDocument().getLength());
        });
    }

    static void insertIntoDocument(String text) {
        try {
            int pos = textPane.getDocument().getLength();
            textPane.getDocument().insertString(pos, "\n" + text, null);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static String getDocumentText() {
        try {
            return textPane.getDocument().getText(0, textPane.getDocument().getLength());
        } catch (Exception e) {
            return "";
        }
    }

    static void toggleAIPanel(JSplitPane splitPane) {
        aiPanelVisible = !aiPanelVisible;
        aiPanel.setVisible(aiPanelVisible);
        if (aiPanelVisible) splitPane.setDividerLocation(0.65);
    }

    static void showAIPanel(JSplitPane splitPane) {
        if (!aiPanelVisible) {
            aiPanelVisible = true;
            aiPanel.setVisible(true);
            splitPane.setDividerLocation(0.65);
        }
    }


    //  FILE OPS

    static void openFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Text Files (*.txt, *.rtf, *.java, *.py, *.html, *.xml, *.csv, *.md)",
                "txt", "rtf", "java", "py", "html", "xml", "csv", "md"));
        chooser.setAcceptAllFileFilterUsed(true);
        if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
            currentFile = chooser.getSelectedFile();
            try {
                String name = currentFile.getName().toLowerCase();
                if (name.endsWith(".rtf")) {
                    textPane.setText("");
                    FileInputStream input = new FileInputStream(currentFile);
                    new RTFEditorKit().read(input, textPane.getDocument(), 0);
                    input.close();
                } else {
                    StringBuilder sb = new StringBuilder();
                    java.io.BufferedReader reader = new java.io.BufferedReader(
                            new java.io.FileReader(currentFile, StandardCharsets.UTF_8));
                    String line;
                    while ((line = reader.readLine()) != null) sb.append(line).append("\n");
                    reader.close();
                    textPane.setText(sb.toString());
                }
                frame.setTitle(currentFile.getName() + " - Notepad");
                statusBar.setText(" Opened: " + currentFile.getName());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame,
                        "Error opening file:\n" + ex.getMessage(),
                        "Open Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    static void saveFile() {
        if (currentFile == null) { saveAsFile(); return; }
        try {
            String name = currentFile.getName().toLowerCase();
            if (name.endsWith(".rtf")) {
                FileOutputStream output = new FileOutputStream(currentFile);
                new RTFEditorKit().write(output, textPane.getDocument(), 0,
                        textPane.getDocument().getLength());
                output.close();
            } else {
                java.io.BufferedWriter writer = new java.io.BufferedWriter(
                        new java.io.FileWriter(currentFile, StandardCharsets.UTF_8));
                writer.write(getDocumentText());
                writer.close();
            }
            statusBar.setText(" Saved: " + currentFile.getName());
            frame.setTitle(currentFile.getName() + " - Notepad");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame,
                    "Error saving file:\n" + ex.getMessage(),
                    "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    static void saveAsFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Text Files (*.txt, *.rtf)", "txt", "rtf"));
        chooser.setAcceptAllFileFilterUsed(true);
        if (chooser.showSaveDialog(frame) == JFileChooser.APPROVE_OPTION) {
            currentFile = chooser.getSelectedFile();
            if (!currentFile.getName().contains("."))
                currentFile = new File(currentFile.getAbsolutePath() + ".txt");
            saveFile();
        }
    }

    static void exitApplication() {
        int option = JOptionPane.showConfirmDialog(frame, "Are you sure you want to exit?",
                "Exit", JOptionPane.YES_NO_OPTION);
        if (option == JOptionPane.YES_OPTION) System.exit(0);
    }

    static void updateStatusBar() {
        String text = getDocumentText();
        int words = text.trim().isEmpty() ? 0 : text.trim().split("\\s+").length;
        statusBar.setText(" Words: " + words + " | Characters: " + text.length());
    }
}