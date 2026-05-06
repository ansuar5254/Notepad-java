import javax.swing.*;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.FileWriter;
import java.io.IOException;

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
        JMenuItem savItem = new JMenuItem("Save");
        JMenuItem openItem = new JMenuItem("Open");
        fileBar.add(savItem);
        fileBar.add(openItem);
        fileBar.add(exitItem);
        menuBar.add(fileBar);
        frame.setJMenuBar(menuBar);
        exitItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e){
                System.exit(0);
            }
        });
        savItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e){
              JFileChooser fileChooser = new JFileChooser();
              int result = fileChooser.showSaveDialog(frame);
              if (result == JFileChooser.APPROVE_OPTION){
                try{
                    String filepath = fileChooser.getSelectedFile().getAbsolutePath();
                    if(!filepath.endsWith(".txt")){
                        filepath = filepath + ".txt";
                    }
                    FileWriter writer = new FileWriter(filepath);
                    writer.write(textarea.getText());
                    writer.close();
                    JOptionPane.showMessageDialog(frame, "File saved successfully");


                } catch(IOException error){
                    JOptionPane.showMessageDialog(frame,"Error Saving File" + error.getMessage());
                }
                
              }

            }
        });
        frame.add(scrolbar);
        frame.setSize(600, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}
