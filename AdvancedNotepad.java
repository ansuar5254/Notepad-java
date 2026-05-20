import javax.swing.*;
import javax.swing.event.*;
import javax.swing.undo.*;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.dnd.*;
import java.awt.event.*;
import java.io.*;
import java.util.List;

public class AdvancedNotepad {

    static JFrame frame;
    static JTextArea textArea;
    static JLabel statusBar;

    static File currentFile = null;

    static UndoManager undoManager = new UndoManager();

    static JTextArea lineNumbers;

    public static void main(String[] args) {

        frame = new JFrame("Advanced Java Notepad");

        // TEXT AREA
        textArea = new JTextArea();

        textArea.setFont(new Font("Consolas", Font.PLAIN, 18));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(textArea);

        // LINE NUMBERS
        lineNumbers = new JTextArea("1");
        lineNumbers.setEditable(false);
        lineNumbers.setBackground(Color.LIGHT_GRAY);
        lineNumbers.setFont(new Font("Consolas", Font.PLAIN, 18));

        scrollPane.setRowHeaderView(lineNumbers);

        //STATUS BAR
        statusBar = new JLabel(" Ready");
        statusBar.setBorder(BorderFactory.createEtchedBorder());

        // MENU BAR 
        JMenuBar menuBar = new JMenuBar();

        // FILE MENU
        JMenu fileMenu = new JMenu("File");

        JMenuItem newItem = new JMenuItem("New");
        JMenuItem openItem = new JMenuItem("Open");
        JMenuItem saveItem = new JMenuItem("Save");
        JMenuItem saveAsItem = new JMenuItem("Save As");
        JMenuItem exitItem = new JMenuItem("Exit");

        newItem.setAccelerator(
                KeyStroke.getKeyStroke(KeyEvent.VK_N,
                        InputEvent.CTRL_DOWN_MASK));

        openItem.setAccelerator(
                KeyStroke.getKeyStroke(KeyEvent.VK_O,
                        InputEvent.CTRL_DOWN_MASK));

        saveItem.setAccelerator(
                KeyStroke.getKeyStroke(KeyEvent.VK_S,
                        InputEvent.CTRL_DOWN_MASK));

        fileMenu.add(newItem);
        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        fileMenu.add(saveAsItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        //  EDIT MENU 
        JMenu editMenu = new JMenu("Edit");

        JMenuItem undoItem = new JMenuItem("Undo");
        JMenuItem redoItem = new JMenuItem("Redo");

        JMenuItem cutItem = new JMenuItem("Cut");
        JMenuItem copyItem = new JMenuItem("Copy");
        JMenuItem pasteItem = new JMenuItem("Paste");

        JMenuItem findItem = new JMenuItem("Find");
        JMenuItem replaceItem = new JMenuItem("Replace");

        undoItem.setAccelerator(
                KeyStroke.getKeyStroke(KeyEvent.VK_Z,
                        InputEvent.CTRL_DOWN_MASK));

        redoItem.setAccelerator(
                KeyStroke.getKeyStroke(KeyEvent.VK_Y,
                        InputEvent.CTRL_DOWN_MASK));

        cutItem.setAccelerator(
                KeyStroke.getKeyStroke(KeyEvent.VK_X,
                        InputEvent.CTRL_DOWN_MASK));

        copyItem.setAccelerator(
                KeyStroke.getKeyStroke(KeyEvent.VK_C,
                        InputEvent.CTRL_DOWN_MASK));

        pasteItem.setAccelerator(
                KeyStroke.getKeyStroke(KeyEvent.VK_V,
                        InputEvent.CTRL_DOWN_MASK));

        findItem.setAccelerator(
                KeyStroke.getKeyStroke(KeyEvent.VK_F,
                        InputEvent.CTRL_DOWN_MASK));

        replaceItem.setAccelerator(
                KeyStroke.getKeyStroke(KeyEvent.VK_H,
                        InputEvent.CTRL_DOWN_MASK));

        editMenu.add(undoItem);
        editMenu.add(redoItem);
        editMenu.addSeparator();

        editMenu.add(cutItem);
        editMenu.add(copyItem);
        editMenu.add(pasteItem);
        editMenu.addSeparator();

        editMenu.add(findItem);
        editMenu.add(replaceItem);

        //  VIEW MENU 
        JMenu viewMenu = new JMenu("View");

        JCheckBoxMenuItem wrapItem =
                new JCheckBoxMenuItem("Word Wrap", true);

        JMenuItem darkModeItem = new JMenuItem("Dark Mode");
        JMenuItem lightModeItem = new JMenuItem("Light Mode");

        JMenuItem zoomInItem = new JMenuItem("Zoom In");
        JMenuItem zoomOutItem = new JMenuItem("Zoom Out");

        zoomInItem.setAccelerator(
                KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS,
                        InputEvent.CTRL_DOWN_MASK));

        zoomOutItem.setAccelerator(
                KeyStroke.getKeyStroke(KeyEvent.VK_MINUS,
                        InputEvent.CTRL_DOWN_MASK));

        viewMenu.add(wrapItem);
        viewMenu.addSeparator();

        viewMenu.add(darkModeItem);
        viewMenu.add(lightModeItem);
        viewMenu.addSeparator();

        viewMenu.add(zoomInItem);
        viewMenu.add(zoomOutItem);

        //  FONT MENU 
        JMenu fontMenu = new JMenu("Font Size");

        JMenuItem smallFont = new JMenuItem("16");
        JMenuItem mediumFont = new JMenuItem("20");
        JMenuItem largeFont = new JMenuItem("28");

        fontMenu.add(smallFont);
        fontMenu.add(mediumFont);
        fontMenu.add(largeFont);

        //  ADD MENUS 
        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(viewMenu);
        menuBar.add(fontMenu);

        frame.setJMenuBar(menuBar);

        //  UNDO MANAGER 
        textArea.getDocument().addUndoableEditListener(e -> {
            undoManager.addEdit(e.getEdit());
        });

        // DOCUMENT LISTENER 
        textArea.getDocument().addDocumentListener(
                new DocumentListener() {

                    public void insertUpdate(DocumentEvent e) {
                        updateLineNumbers();
                        updateStatusBar();
                    }

                    public void removeUpdate(DocumentEvent e) {
                        updateLineNumbers();
                        updateStatusBar();
                    }

                    public void changedUpdate(DocumentEvent e) {
                        updateLineNumbers();
                        updateStatusBar();
                    }
                });

        // NEW 
        newItem.addActionListener(e -> {
            textArea.setText("");
            currentFile = null;
            frame.setTitle("Untitled - Notepad");
        });

        //OPEN
        openItem.addActionListener(e -> openFile());

        // SAVE 
        saveItem.addActionListener(e -> saveFile());

        // SAVE AS
        saveAsItem.addActionListener(e -> saveAsFile());

        //  EXIT
        exitItem.addActionListener(e -> exitApplication());

        // CUT COPY PASTE 
        cutItem.addActionListener(e -> textArea.cut());

        copyItem.addActionListener(e -> textArea.copy());

        pasteItem.addActionListener(e -> textArea.paste());

        //  UNDO REDO 
        undoItem.addActionListener(e -> {

            if (undoManager.canUndo()) {
                undoManager.undo();
            }
        });

        redoItem.addActionListener(e -> {

            if (undoManager.canRedo()) {
                undoManager.redo();
            }
        });

        //FIND
        findItem.addActionListener(e -> {

            String findText =
                    JOptionPane.showInputDialog(frame,
                            "Find:");

            if (findText == null) return;

            String text = textArea.getText();

            int index = text.indexOf(findText);

            if (index >= 0) {

                textArea.requestFocus();

                textArea.select(index,
                        index + findText.length());

            } else {

                JOptionPane.showMessageDialog(frame,
                        "Text not found");
            }
        });

        // REPLACE
        replaceItem.addActionListener(e -> {

            String oldText =
                    JOptionPane.showInputDialog(frame,
                            "Find:");

            if (oldText == null) return;

            String newText =
                    JOptionPane.showInputDialog(frame,
                            "Replace with:");

            if (newText == null) return;

            textArea.setText(
                    textArea.getText().replace(oldText, newText));
        });

        // WORD WRAP 
        wrapItem.addActionListener(e -> {

            boolean wrap = wrapItem.isSelected();

            textArea.setLineWrap(wrap);
            textArea.setWrapStyleWord(wrap);
        });

        // DARK MODE
        darkModeItem.addActionListener(e -> {

            textArea.setBackground(new Color(40, 44, 52));
            textArea.setForeground(Color.WHITE);

            lineNumbers.setBackground(Color.DARK_GRAY);
            lineNumbers.setForeground(Color.WHITE);

            statusBar.setBackground(Color.BLACK);
            statusBar.setForeground(Color.WHITE);
        });

        // LIGHT MODE 
        lightModeItem.addActionListener(e -> {

            textArea.setBackground(Color.WHITE);
            textArea.setForeground(Color.BLACK);

            lineNumbers.setBackground(Color.LIGHT_GRAY);
            lineNumbers.setForeground(Color.BLACK);

            statusBar.setBackground(Color.WHITE);
            statusBar.setForeground(Color.BLACK);
        });

        //  FONT SIZE 
        smallFont.addActionListener(e ->
                setFontSize(16));

        mediumFont.addActionListener(e ->
                setFontSize(20));

        largeFont.addActionListener(e ->
                setFontSize(28));

        // ZOOM
        zoomInItem.addActionListener(e -> zoom(2));

        zoomOutItem.addActionListener(e -> zoom(-2));

        // AUTO SAVE 
        Timer autoSaveTimer = new Timer(30000, e -> {

            if (currentFile != null) {

                saveFile();

                statusBar.setText(" Auto Saved");
            }
        });

        autoSaveTimer.start();

        //  DRAG AND DROP
        textArea.setDropTarget(new DropTarget() {

            public synchronized void drop(DropTargetDropEvent evt) {

                try {

                    evt.acceptDrop(DnDConstants.ACTION_COPY);

                    List<File> droppedFiles =
                            (List<File>) evt.getTransferable()
                                    .getTransferData(
                                            DataFlavor.javaFileListFlavor);

                    if (!droppedFiles.isEmpty()) {

                        currentFile = droppedFiles.get(0);

                        BufferedReader reader =
                                new BufferedReader(
                                        new FileReader(currentFile));

                        textArea.read(reader, null);

                        reader.close();

                        frame.setTitle(currentFile.getName());
                    }

                } catch (Exception ex) {

                    JOptionPane.showMessageDialog(frame,
                            "Drag & Drop Failed");
                }
            }
        });

        //  WINDOW CLOSE
        frame.addWindowListener(new WindowAdapter() {

            public void windowClosing(WindowEvent e) {
                exitApplication();
            }
        });

        //  FRAME 
        frame.add(scrollPane, BorderLayout.CENTER);

        frame.add(statusBar, BorderLayout.SOUTH);

        frame.setSize(900, 700);

        frame.setLocationRelativeTo(null);

        frame.setDefaultCloseOperation(
                JFrame.DO_NOTHING_ON_CLOSE);

        frame.setVisible(true);

        updateLineNumbers();
    }

    // OPEN FILE 
    static void openFile() {

        JFileChooser chooser = new JFileChooser();

        int result = chooser.showOpenDialog(frame);

        if (result == JFileChooser.APPROVE_OPTION) {

            currentFile = chooser.getSelectedFile();

            try {

                BufferedReader reader =
                        new BufferedReader(
                                new FileReader(currentFile));

                textArea.read(reader, null);

                reader.close();

                frame.setTitle(currentFile.getName());

            } catch (IOException ex) {

                JOptionPane.showMessageDialog(frame,
                        "Error opening file");
            }
        }
    }

    // SAVE FILE 
    static void saveFile() {

        if (currentFile == null) {

            saveAsFile();

            return;
        }

        try {

            BufferedWriter writer =
                    new BufferedWriter(
                            new FileWriter(currentFile));

            textArea.write(writer);

            writer.close();

            statusBar.setText(
                    " Saved: " + currentFile.getName());

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(frame,
                    "Error saving file");
        }
    }

    // SAVE AS
    static void saveAsFile() {

        JFileChooser chooser = new JFileChooser();

        int result = chooser.showSaveDialog(frame);

        if (result == JFileChooser.APPROVE_OPTION) {

            currentFile = chooser.getSelectedFile();

            if (!currentFile.getName().endsWith(".txt")) {

                currentFile =
                        new File(
                                currentFile.getAbsolutePath() + ".txt");
            }

            saveFile();
        }
    }

    // EXIT
    static void exitApplication() {

        int option = JOptionPane.showConfirmDialog(
                frame,
                "Are you sure you want to exit?",
                "Exit",
                JOptionPane.YES_NO_OPTION);

        if (option == JOptionPane.YES_OPTION) {

            System.exit(0);
        }
    }

    //  FONT SIZE 
    static void setFontSize(int size) {

        Font font =
                new Font("Consolas", Font.PLAIN, size);

        textArea.setFont(font);

        lineNumbers.setFont(font);
    }

    //  ZOOM
    static void zoom(int value) {

        Font current = textArea.getFont();

        int newSize = current.getSize() + value;

        if (newSize < 8) return;

        setFontSize(newSize);
    }

    //  LINE NUMBERS
    static void updateLineNumbers() {

        int lines =
                textArea.getDocument()
                        .getDefaultRootElement()
                        .getElementCount();

        StringBuilder builder = new StringBuilder();

        for (int i = 1; i <= lines; i++) {

            builder.append(i).append("\n");
        }

        lineNumbers.setText(builder.toString());
    }

    // STATUS BAR 
    static void updateStatusBar() {

        String text = textArea.getText();

        int words =
                text.trim().isEmpty()
                        ? 0
                        : text.trim().split("\\s+").length;

        int characters = text.length();

        statusBar.setText(
                " Words: " + words +
                        " | Characters: " + characters);
    }
}