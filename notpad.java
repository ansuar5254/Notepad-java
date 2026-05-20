import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

public class notpad{

    static JFrame frame;
    static JTextArea textArea;
    static JLabel statusBar;

    static File currentFile = null;

    public static void main(String[] args) {

        frame = new JFrame("Java Notepad");
        // text area
        textArea = new JTextArea();
        textArea.setFont(new Font("Arial", Font.PLAIN, 18));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(textArea);
        //status bar
        statusBar = new JLabel(" Ready");
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        // menu bar
        JMenuBar menuBar = new JMenuBar();

        // file menu
        JMenu fileMenu = new JMenu("File");
        
        JMenuItem newItem = new JMenuItem("New");
        JMenuItem openItem = new JMenuItem("Open");
        JMenuItem saveItem = new JMenuItem("Save");
        JMenuItem saveAsItem = new JMenuItem("Save As");
        JMenuItem exitItem = new JMenuItem("Exit");

        // Shortcuts
        newItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK));
        openItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        fileMenu.add(newItem);
        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        fileMenu.add(saveAsItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // EDIT MENU
        JMenu editMenu = new JMenu("Edit");

        JMenuItem cutItem = new JMenuItem("Cut");
        JMenuItem copyItem = new JMenuItem("Copy");
        JMenuItem pasteItem = new JMenuItem("Paste");

        cutItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X, InputEvent.CTRL_DOWN_MASK));
        copyItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK));
        pasteItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, InputEvent.CTRL_DOWN_MASK));

        editMenu.add(cutItem);
        editMenu.add(copyItem);
        editMenu.add(pasteItem);

        // VIEW MENU 
        JMenu viewMenu = new JMenu("View");

        JCheckBoxMenuItem wrapItem = new JCheckBoxMenuItem("Word Wrap", true);

        JMenuItem darkModeItem = new JMenuItem("Dark Mode");
        JMenuItem lightModeItem = new JMenuItem("Light Mode");

        viewMenu.add(wrapItem);
        viewMenu.add(darkModeItem);
        viewMenu.add(lightModeItem);

        // FONT MENU
        JMenu fontMenu = new JMenu("Font Size");

        JMenuItem smallFont = new JMenuItem("16");
        JMenuItem mediumFont = new JMenuItem("20");
        JMenuItem largeFont = new JMenuItem("28");

        fontMenu.add(smallFont);
        fontMenu.add(mediumFont);
        fontMenu.add(largeFont);

        // ADD MENUS
        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(viewMenu);
        menuBar.add(fontMenu);

        frame.setJMenuBar(menuBar);

        // NEW FILE
        newItem.addActionListener(e -> {
            textArea.setText("");
            currentFile = null;
            frame.setTitle("Untitled - Notepad");
            statusBar.setText(" New file");
        });

        // OPEN FILE
        openItem.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();

            int result = chooser.showOpenDialog(frame);

            if (result == JFileChooser.APPROVE_OPTION) {

                currentFile = chooser.getSelectedFile();

                try {
                    BufferedReader reader =
                            new BufferedReader(new FileReader(currentFile));

                    textArea.read(reader, null);

                    reader.close();

                    frame.setTitle(currentFile.getName());
                    statusBar.setText(" Opened: " + currentFile.getName());

                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(frame,
                            "Error opening file");
                }
            }
        });

        // SAVE
        saveItem.addActionListener(e -> saveFile());

        // SAVE AS
        saveAsItem.addActionListener(e -> saveAsFile());

        // EXIT
        exitItem.addActionListener(e -> exitApp());

        // CUT COPY PASTE
        cutItem.addActionListener(e -> textArea.cut());

        copyItem.addActionListener(e -> textArea.copy());

        pasteItem.addActionListener(e -> textArea.paste());

        // WORD WRAP
        wrapItem.addActionListener(e -> {
            boolean wrap = wrapItem.isSelected();
            textArea.setLineWrap(wrap);
            textArea.setWrapStyleWord(wrap);
        });

        // DARK MODE
        darkModeItem.addActionListener(e -> {
            textArea.setBackground(Color.BLACK);
            textArea.setForeground(Color.WHITE);
            statusBar.setBackground(Color.DARK_GRAY);
            statusBar.setForeground(Color.WHITE);
        });

        // LIGHT MODE
        lightModeItem.addActionListener(e -> {
            textArea.setBackground(Color.WHITE);
            textArea.setForeground(Color.BLACK);
            statusBar.setBackground(Color.WHITE);
            statusBar.setForeground(Color.BLACK);
        });

        // FONT SIZE
        smallFont.addActionListener(e ->
                textArea.setFont(new Font("Arial", Font.PLAIN, 16)));

        mediumFont.addActionListener(e ->
                textArea.setFont(new Font("Arial", Font.PLAIN, 20)));

        largeFont.addActionListener(e ->
                textArea.setFont(new Font("Arial", Font.PLAIN, 28)));

        // WINDOW CLOSE CONFIRMATION
        frame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                exitApp();
            }
        });

        // FRAME
        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(statusBar, BorderLayout.SOUTH);

        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // SAVE FILE METHOD
    static void saveFile() {

        if (currentFile == null) {
            saveAsFile();
            return;
        }

        try {

            BufferedWriter writer =
                    new BufferedWriter(new FileWriter(currentFile));

            textArea.write(writer);

            writer.close();

            statusBar.setText(" Saved: " + currentFile.getName());

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(frame,
                    "Error saving file");
        }
    }

    // SAVE AS METHOD
    static void saveAsFile() {

        JFileChooser chooser = new JFileChooser();

        int result = chooser.showSaveDialog(frame);

        if (result == JFileChooser.APPROVE_OPTION) {

            currentFile = chooser.getSelectedFile();

            if (!currentFile.getName().endsWith(".txt")) {
                currentFile =
                        new File(currentFile.getAbsolutePath() + ".txt");
            }

            saveFile();
        }
    }

    // EXIT METHOD
    static void exitApp() {

        int option = JOptionPane.showConfirmDialog(
                frame,
                "Are you sure you want to exit?",
                "Exit",
                JOptionPane.YES_NO_OPTION
        );

        if (option == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}