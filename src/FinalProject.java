import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;

public class FinalProject extends JFrame {

    private DefaultListModel<Person> personListModel = new DefaultListModel<>();
    private JList<Person> personList = new JList<>(personListModel);

    private JButton addButton = new JButton("Add Person");
    private JButton deleteButton = new JButton("Delete Person");

    private boolean isPersonUnderConstruction = false;
    private boolean dataChanged = false;
    private File currentFile = null;

    public FinalProject() {
        super("Final Project");
        setSize(600, 400);

        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        JMenuItem newItem = new JMenuItem("New");
        JMenuItem openItem = new JMenuItem("Open...");
        JMenuItem saveItem = new JMenuItem("Save");
        JMenuItem saveAsItem = new JMenuItem("Save As...");
        JMenuItem exitItem = new JMenuItem("Exit");

        fileMenu.add(newItem);
        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        fileMenu.add(saveAsItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        menuBar.add(fileMenu);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem helpItem = new JMenuItem("Help Options");
        helpMenu.add(helpItem);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);

        JPanel mainPanel = new JPanel(new BorderLayout());
        personList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        mainPanel.add(new JScrollPane(personList), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        addButton.addActionListener(e -> createNewPerson());
        deleteButton.addActionListener(e -> deleteSelectedPerson());

        newItem.addActionListener(e -> newFile());
        openItem.addActionListener(e -> openFile());
        saveItem.addActionListener(e -> saveFile());
        saveAsItem.addActionListener(e -> saveFileAs());
        exitItem.addActionListener(e -> exitApplication());

        helpItem.addActionListener(e -> showHelp());

        saveItem.setEnabled(!isPersonUnderConstruction);
        saveAsItem.setEnabled(!isPersonUnderConstruction);

        personList.addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                deleteButton.setEnabled(personList.getSelectedIndex() != -1);
            }
        });

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                exitApplication();
            }
        });
    }

    private void createNewPerson() {
        isPersonUnderConstruction = true;

        String[] types = {"Person", "RegisteredPerson", "OCCCPerson"};
        JComboBox<String> typeCombo = new JComboBox<>(types);

        JTextField firstNameField = new JTextField(10);
        JTextField lastNameField = new JTextField(10);
        JTextField dayField = new JTextField(2);
        JTextField monthField = new JTextField(2);
        JTextField yearField = new JTextField(4);

        JPanel panel = new JPanel(new GridLayout(6, 2));
        panel.add(new JLabel("Type:"));
        panel.add(typeCombo);
        panel.add(new JLabel("First Name:"));
        panel.add(firstNameField);
        panel.add(new JLabel("Last Name:"));
        panel.add(lastNameField);
        panel.add(new JLabel("Day:"));
        panel.add(dayField);
        panel.add(new JLabel("Month:"));
        panel.add(monthField);
        panel.add(new JLabel("Year:"));
        panel.add(yearField);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Create New Person", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            String first = firstNameField.getText().trim();
            String last = lastNameField.getText().trim();
            String type = (String) typeCombo.getSelectedItem();

            try {
                int day = Integer.parseInt(dayField.getText());
                int month = Integer.parseInt(monthField.getText());
                int year = Integer.parseInt(yearField.getText());
                OCCCDate dob = new OCCCDate(day, month, year);

                Person p;

                switch (type) {
                    case "RegisteredPerson":
                        String govID = JOptionPane.showInputDialog(this, "Enter Government ID:");
                        if (govID == null) break;
                        p = new RegisteredPerson(first, last, dob, govID.trim());
                        personListModel.addElement(p);
                        dataChanged = true;
                        break;
                    case "OCCCPerson":
                        govID = JOptionPane.showInputDialog(this, "Enter Government ID:");
                        if (govID == null) break;
                        RegisteredPerson rp = new RegisteredPerson(first, last, dob, govID.trim());
                        String studentID = JOptionPane.showInputDialog(this, "Enter Student ID:");
                        if (studentID == null) break;
                        p = new OCCCPerson(rp, studentID.trim());
                        personListModel.addElement(p);
                        dataChanged = true;
                        break;
                    default:
                        p = new Person(first, last, dob);
                        personListModel.addElement(p);
                        dataChanged = true;
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Invalid number input!");
            } catch (InvalidOCCCDateException ioe) {
                JOptionPane.showMessageDialog(this, "Invalid Date!");
            }
        }

        isPersonUnderConstruction = false;
    }

    private void deleteSelectedPerson() {
        int index = personList.getSelectedIndex();
        if (index != -1) {
            personListModel.remove(index);
            dataChanged = true;
        }
    }

    private void newFile() {
        if (confirmSaveIfNeeded()) {
            personListModel.clear();
            currentFile = null;
            dataChanged = false;
        }
    }

    private void openFile() {
        if (!confirmSaveIfNeeded()) return;

        JFileChooser chooser = new JFileChooser();
        int option = chooser.showOpenDialog(this);
        if (option == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                ArrayList<Person> list = (ArrayList<Person>) ois.readObject();
                personListModel.clear();
                for (Person p : list) personListModel.addElement(p);
                currentFile = file;
                dataChanged = false;
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Failed to load file!");
            }
        }
    }

    private void saveFile() {
        if (currentFile == null) {
            saveFileAs();
            return;
        }
        writeFile(currentFile);
    }

    private void saveFileAs() {
        JFileChooser chooser = new JFileChooser();
        int option = chooser.showSaveDialog(this);
        if (option == JFileChooser.APPROVE_OPTION) {
            currentFile = chooser.getSelectedFile();
            writeFile(currentFile);
        }
    }

    private void writeFile(File file) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            ArrayList<Person> list = new ArrayList<>();
            for (int i = 0; i < personListModel.size(); i++) {
                list.add(personListModel.getElementAt(i));
            }
            oos.writeObject(list);
            dataChanged = false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to save file!\n" + e);
        }
    }

    private boolean confirmSaveIfNeeded() {
        if (dataChanged) {
            int option = JOptionPane.showConfirmDialog(this,
                    "Save changes before exiting?", "Confirm",
                    JOptionPane.YES_NO_CANCEL_OPTION);
            if (option == JOptionPane.CANCEL_OPTION) return false;
            if (option == JOptionPane.YES_OPTION) {
                saveFile();
            }
        }
        return true;
    }

    private void exitApplication() {
        if (confirmSaveIfNeeded()) {
            dispose();
        }
    }

    private void showHelp() {
        JOptionPane.showMessageDialog(this, "Person Manager Help:\n" +
                "- Add Person: Create new person.\n" +
                "- Delete Person: Remove selected person.\n" +
                "- Save: Use file menu to save people to file.\n" +
                "- Open: Use file menu to load a saved file.\n" +
                "- Dates must be valid Gregorian dates.");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FinalProject().setVisible(true));
    }
}