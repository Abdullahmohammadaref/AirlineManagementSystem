import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Panel for managing languages
 */
public class Languages {

    private JPanel languagesPanel;
        private JButton backButton;
        private JSplitPane languagesSplitPane;
            private JPanel languageEditPanel;
                private JTextField nameTextField;
                private JButton languageSubmitButton;
                private JLabel languageLabel;
            private JTextField languageSearchTextField;
            private JButton languageSearchButton;
            private JCheckBox languageSearchByIdCheckBox;
            private JCheckBox languageSearchByNameCheckBox;
            private JTable languagesTabel;
        private JButton languageDeleteButton;
        private JButton languageAddNewButton;


    private final DefaultTableModel languagesTableModel = new DefaultTableModel(new String[]{"id", "Name"}, 0);
    private SubmitAction languageSubmitAction;
    private int selectedLanguageRow;
    private Language selectedLanguage;
    private final AirlineManagementSystem  airlineManagementSystem;

    public Languages(AirlineManagementSystem airlineManagementSystem){

        this.airlineManagementSystem = airlineManagementSystem;

        languagesTabel.setModel(languagesTableModel);

        populateData();

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setPreviousPanel();
            }
        });
        languagesTabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                selectedLanguageRow = languagesTabel.getSelectedRow();
                Integer id = (Integer)languagesTabel.getValueAt(selectedLanguageRow, 0);
                selectedLanguage = airlineManagementSystem.searchLanguage("id", id);
                populateSelectedLanguageData();
            }
        });
        languageAddNewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                languageLabel.setText("Add New");
                languageSubmitButton.setText("Add New");
                languageEditPanel.setVisible(true);
                languagesSplitPane.setDividerLocation(0.5);
                nameTextField.setText("");
                languageDeleteButton.setEnabled(false);
                languageSubmitAction = SubmitAction.ADD;
                selectedLanguage = null;
            }
        });

        languageSubmitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = nameTextField.getText().strip();

                if(name.isEmpty()){
                    JOptionPane.showMessageDialog(languagesPanel, "Error: Please fill in all mandatory fields.");

                } else {

                    name = name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();

                    if(languageSubmitAction == SubmitAction.ADD){
                        synchronized (airlineManagementSystem.getLock()) {
                            Language language = airlineManagementSystem.addNewLanguage(name);
                            if (language == null) {
                                JOptionPane.showMessageDialog(languagesPanel, "Error: Language with the same name already exists.");
                            } else {
                                JOptionPane.showMessageDialog(languagesPanel, "Success: New language(" + language + ") added.");
                            }
                        }
                    } else if(languageSubmitAction == SubmitAction.UPDATE) {
                        synchronized (airlineManagementSystem.getLock()) {
                            Language language = airlineManagementSystem.searchLanguage("name", name);
                            if (language == null || language.equals(selectedLanguage)) {
                                selectedLanguage.setName(name);
                                JOptionPane.showMessageDialog(languagesPanel, "Success: Language("+ selectedLanguage +") data updated.");
                            } else {
                                JOptionPane.showMessageDialog(languagesPanel, "Error: Language with the same name already exists.");
                            }
                        }
                    }
                    populateData();

                }
            }
        });

        languageDeleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                synchronized (airlineManagementSystem.getLock()) {
                    languagesTableModel.removeRow(selectedLanguageRow);
                    Language deletedLanguage = airlineManagementSystem.removeLanguage(selectedLanguage);
                    JOptionPane.showMessageDialog(languagesPanel, "Success: Language(" + deletedLanguage + ") deleted successfully.");
                    populateData();
                }

            }
        });
        languageSearchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                String input =  languageSearchTextField.getText().strip();
                Language language;
                if (languageSearchByIdCheckBox.isSelected()) {
                    try{
                        Integer id = Integer.parseInt(languageSearchTextField.getText());
                        language = airlineManagementSystem.searchLanguage("id", id);
                    } catch (NumberFormatException ex){
                        JOptionPane.showMessageDialog(languagesPanel, "Error: Please enter a valid integer.");
                        return;
                    }
                } else if (languageSearchByNameCheckBox.isSelected()) {
                    language = airlineManagementSystem.searchLanguage("name", input);
                } else {
                    JOptionPane.showMessageDialog(languagesPanel, "Error: Please select one of the following searching methods available.");
                    return;
                }

                if (language == null) {
                    JOptionPane.showMessageDialog(languagesPanel, "Error: No language exist with this id or name");
                } else {
                    selectedLanguage = language;
                    populateSelectedLanguageData();
                }

            }
        });

        languageSearchByIdCheckBox.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                languageSearchByNameCheckBox.setSelected(false);
            }
        });
        languageSearchByNameCheckBox.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                languageSearchByIdCheckBox.setSelected(false);
            }
        });
    }
    /// Populate the edit panel attributes with the attribute values of the selected/queried object
    private void populateSelectedLanguageData() {
        nameTextField.setText(selectedLanguage.getName());
        languageLabel.setText("Update");
        languageSubmitButton.setText("Update");
        languageEditPanel.setVisible(true);
        languageDeleteButton.setEnabled(true);

        languagesSplitPane.setDividerLocation(0.5);

        languageSubmitAction = SubmitAction.UPDATE;
    }
    /// Resets the panel attributes values and refreshes displayed data
    public void populateData(){
        languageDeleteButton.setEnabled(false);

        languageEditPanel.setVisible(false);

        languageSubmitAction = SubmitAction.NONE;

        selectedLanguage = null;

        nameTextField.setText("");

        languagesTableModel.setRowCount(0);

        try {
            List<Language> languages = airlineManagementSystem.getLanguages();
            Object[][] data = new Object[languages.size()][2];
            for (int i = 0; i < languages.size(); i++) {
                data[i][0] = languages.get(i).getId();
                data[i][1] = languages.get(i).getName();
            }

            for (Object[] row : data) languagesTableModel.addRow(row);
        }catch (NullPointerException e){
            // Don't add languages to the table if the languages list is empty.
        }
    }

    public JPanel getLanguagesPanel() {
        return languagesPanel;
    }
}
