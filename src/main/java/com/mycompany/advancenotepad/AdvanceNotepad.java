package com.mycompany.advancenotepad;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

public class AdvanceNotepad  extends JFrame implements ActionListener {

    JTextArea textArea;
    JFrame frame;

    public AdvanceNotepad() {
        frame = new JFrame("Notepad Clone");
        textArea = new JTextArea();

        // Menu Bar
        JMenuBar menuBar = new JMenuBar();

        // Menus
        JMenu fileMenu = new JMenu("File");
        JMenu editMenu = new JMenu("Edit");
        JMenu helpMenu = new JMenu("Help");

        // Menu Items
        JMenuItem newFile = new JMenuItem("New");
        JMenuItem openFile = new JMenuItem("Open");
        JMenuItem saveFile = new JMenuItem("Save");
        JMenuItem exitFile = new JMenuItem("Exit");

        JMenuItem cutText = new JMenuItem("Cut");
        JMenuItem copyText = new JMenuItem("Copy");
        JMenuItem pasteText = new JMenuItem("Paste");

        JMenuItem about = new JMenuItem("About");

        // Add Action Listeners
        newFile.addActionListener(this);
        openFile.addActionListener(this);
        saveFile.addActionListener(this);
        exitFile.addActionListener(this);
        cutText.addActionListener(this);
        copyText.addActionListener(this);
        pasteText.addActionListener(this);
        about.addActionListener(this);

        // Add Menu Items
        fileMenu.add(newFile);
        fileMenu.add(openFile);
        fileMenu.add(saveFile);
        fileMenu.add(exitFile);

        editMenu.add(cutText);
        editMenu.add(copyText);
        editMenu.add(pasteText);

        helpMenu.add(about);

        // Add Menus to MenuBar
        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(helpMenu);

        // Add components to frame
        frame.setJMenuBar(menuBar);
        frame.add(new JScrollPane(textArea));

        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        switch (command) {
            case "New":
                textArea.setText("");
                break;

            case "Open":
                JFileChooser openChooser = new JFileChooser();
                int option = openChooser.showOpenDialog(frame);
                if (option == JFileChooser.APPROVE_OPTION) {
                    try (BufferedReader br = new BufferedReader(new FileReader(openChooser.getSelectedFile()))) {
                        textArea.read(br, null);
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(frame, "Error opening file!");
                    }
                }
                break;

            case "Save":
                JFileChooser saveChooser = new JFileChooser();
                int choose = saveChooser.showSaveDialog(frame);
                if (choose == JFileChooser.APPROVE_OPTION) {
                    try (BufferedWriter bw = new BufferedWriter(new FileWriter(saveChooser.getSelectedFile()))) {
                        textArea.write(bw);
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(frame, "Error saving file!");
                    }
                }
                break;

            case "Exit":
                System.exit(0);
                break;

            case "Cut":
                textArea.cut();
                break;

            case "Copy":
                textArea.copy();
                break;

            case "Paste":
                textArea.paste();
                break;

            case "About":
                JOptionPane.showMessageDialog(frame, "Java Notepad Clone\nBuilt by Saloni 😊", "About", JOptionPane.INFORMATION_MESSAGE);
                break;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AdvanceNotepad::new);
    }
}
