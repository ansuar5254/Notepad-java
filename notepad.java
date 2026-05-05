import javax.swing.*;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class notepad {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Notepad");
        JTextArea textarea = new JTextArea();
        textarea.setFont(new Font("Arial", Font.PLAIN, 16));
        textarea.setLineWrap(true);
        textarea.setWrapStyleWord(true);
        JScrollPane scrolbar = new JScrollPane(textarea);
        JMenuBar menuBar = new JMenuBar();
        JMenu fileBar = new JMenu("File");
        JMenuItem exitItem = new JMenuItem("Exit");
        fileBar.add(exitItem);
        menuBar.add(fileBar);
        frame.setJMenuBar(menuBar);
        exitItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e){
                System.exit(0);
            }
        });
        frame.add(scrolbar);
        frame.setSize(600, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}
