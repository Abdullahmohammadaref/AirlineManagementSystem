import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
/**
 * Panel for managing manufacturers and their models
 */
public class Manufacturers {
    private JPanel manufacturersPanel;
    private JButton backButton;
    private JButton manufacturerAddNewButton;
    private JTable manufacturersTabel;
    private JButton manufacturerDeleteButton;
    private JTextField manufacturerNameTextField;
    private JButton manufacturerSubmitButton;
    private JSplitPane manufacturersSplitPane;
    private JLabel manufacturerLabel;
    private JPanel manufacturerEditPanel;
    private JTable modelsTabel;
    private JSplitPane modelsSplitPane;
    private JPanel modelEditPanel;
    private JButton modelAddNewButton;
    private JButton modelDeleteButton;
    private JButton modelSubmitButton;
    private JLabel modelLabel;
    private JTextField modelNameTextField;
    private JPanel modelsPanel;
    private JButton manufacturerSearchButton;
    private JTextField manufacturerSearchTextField;
    private JCheckBox manufacturerSearchByIdCheckBox;
    private JCheckBox manufacturerSearchByNameCheckBox;
    private JButton modelSearchButton;
    private JTextField modelSearchTextField;
    private JCheckBox modelSearchByIdCheckBox;
    private JCheckBox modelSearchByNameCheckBox;

    private final DefaultTableModel manufacturersTableModel = new DefaultTableModel(new String[]{"id", "Name"}, 0);
    private SubmitAction manufacturerSubmitAction;
    private int selectedManufacturerRow;
    private final DefaultTableModel modelsTableModel = new DefaultTableModel(new String[]{"id", "Name"}, 0);
    private SubmitAction modelSubmitAction;
    private int selectedModelRow;

    private Manufacturer selectedManufacturer;
    private Model selectedModel;
    private final AirlineManagementSystem airlineManagementSystem;



    public Manufacturers(AirlineManagementSystem airlineManagementSystem){

        this.airlineManagementSystem = airlineManagementSystem;

        manufacturersTabel.setModel(manufacturersTableModel);
        modelsTabel.setModel(modelsTableModel);

        populateData();

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setPreviousPanel();
            }
        });
        manufacturerAddNewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                manufacturerLabel.setText("Add New");
                manufacturerSubmitButton.setText("Add New");
                manufacturerEditPanel.setVisible(true);
                modelsPanel.setVisible(false);


                manufacturerNameTextField.setText("");


                manufacturersSplitPane.setDividerLocation(0.5);
                manufacturerDeleteButton.setEnabled(false);
                manufacturerSubmitAction = SubmitAction.ADD;

            }
        });

        manufacturerDeleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                synchronized (airlineManagementSystem.getLock()) {
                    manufacturersTableModel.removeRow(selectedManufacturerRow);
                    Manufacturer deletedManufacturer = airlineManagementSystem.removeManufacturer(selectedManufacturer);
                    JOptionPane.showMessageDialog(manufacturersPanel, "Success: Manufacturer(" + deletedManufacturer + ") deleted successfully.");
                    populateData();
                }
            }
        });
        manufacturersTabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                selectedManufacturerRow = manufacturersTabel.getSelectedRow();
                Integer id = (Integer)manufacturersTabel.getValueAt(selectedManufacturerRow, 0);
                selectedManufacturer = airlineManagementSystem.searchManufacturer("id", id);
                populateSelectedManufacturerData();
            }
        });
        manufacturerSubmitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                try {
                    String name = manufacturerNameTextField.getText().strip();


                    if(name.isEmpty()) {
                        JOptionPane.showMessageDialog(manufacturersPanel, "Error: Please fill in all mandatory fields.");
                        return;
                    }

                    if(manufacturerSubmitAction == SubmitAction.ADD) {
                        synchronized (airlineManagementSystem.getLock()) {
                            Manufacturer manufacturer = airlineManagementSystem.addNewManufacturer(name);
                            if (manufacturer == null) {
                                JOptionPane.showMessageDialog(manufacturersPanel, "Error: Manufacturer with the same name already exists.");
                            } else {
                                JOptionPane.showMessageDialog(manufacturersPanel, "Success: New manufacturer(" + manufacturer + ") added.");
                            }
                        }
                    } else if(manufacturerSubmitAction == SubmitAction.UPDATE) {
                        synchronized (airlineManagementSystem.getLock()) {
                            Manufacturer manufacturerSearchName = airlineManagementSystem.searchManufacturer("name", name);
                            if (manufacturerSearchName == null || manufacturerSearchName.equals(selectedManufacturer)) {
                                selectedManufacturer.setName(name);
                                JOptionPane.showMessageDialog(manufacturersPanel, "Success: Manufacturer("+ selectedManufacturer +") data updated.");
                            } else {
                                JOptionPane.showMessageDialog(manufacturersPanel, "Error: Manufacturer with the same name already exists.");
                            }
                        }
                    }
                    populateData();
                } catch (ClassCastException ex) {
                    JOptionPane.showMessageDialog(manufacturersPanel, "Error: Please fill in all mandatory fields.");
                }

            }
        });
        modelAddNewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modelLabel.setText("Add New");
                modelSubmitButton.setText("Add New");
                modelEditPanel.setVisible(true);

                modelNameTextField.setText("");


                modelsSplitPane.setDividerLocation(0.5);
                modelDeleteButton.setEnabled(false);
                modelSubmitAction = SubmitAction.ADD;
                selectedModel = null;
            }
        });
        modelDeleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                synchronized (airlineManagementSystem.getLock()) {
                    modelsTableModel.removeRow(selectedModelRow);
                    Model deletedModel = selectedManufacturer.removeModel(selectedModel);
                    JOptionPane.showMessageDialog(modelsPanel, "Success: Model(" + deletedModel + ") deleted successfully.");
                    populateData();
                }
            }
        });
        modelSubmitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String name = modelNameTextField.getText().strip();


                    if( name.isEmpty()) {
                        JOptionPane.showMessageDialog(modelsPanel, "Error: Please fill in all mandatory fields.");
                        return;
                    }

                    if(modelSubmitAction == SubmitAction.ADD) {
                        synchronized (airlineManagementSystem.getLock()) {
                            Model model = selectedManufacturer.addModel(name);
                            if (model == null) {
                                JOptionPane.showMessageDialog(modelsPanel, "Error: Model with the same name already exists in this manufacturer(" + selectedManufacturer + ").");
                            } else {
                                JOptionPane.showMessageDialog(modelsPanel, "Success: New model(" + model + ") added.");
                            }
                        }
                    } else if(modelSubmitAction == SubmitAction.UPDATE) {
                        synchronized (airlineManagementSystem.getLock()) {
                            Model modelSearchName = selectedManufacturer.searchModel("name", name);
                            if (modelSearchName == null || modelSearchName.equals(selectedModel)) {
                                selectedModel.setName(name);
                                JOptionPane.showMessageDialog(modelsPanel, "Success: Model("+ selectedModel +") data updated.");
                            } else {
                                JOptionPane.showMessageDialog(modelsPanel, "Error: Model with the same name already exists in this manufacturer("+ selectedManufacturer+").");
                            }
                        }
                    }
                    populateData();
                } catch (ClassCastException ex) {
                    JOptionPane.showMessageDialog(modelsPanel, "Error: Please fill in all mandatory fields.");
                }
            }
        });
        modelsTabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                selectedModelRow = modelsTabel.getSelectedRow();
                Integer id = (Integer)modelsTabel.getValueAt(selectedModelRow, 0);
                selectedModel = selectedManufacturer.searchModel("id", id);
                populateSelectedModelData();
            }
        });
        modelSearchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String input =  modelSearchTextField.getText().strip();
                Model model;
                if (modelSearchByIdCheckBox.isSelected()) {
                    try{
                        Integer id = Integer.parseInt(modelSearchTextField.getText());
                        model = selectedManufacturer.searchModel("id", id);
                    } catch (NumberFormatException ex){
                        JOptionPane.showMessageDialog(modelsPanel, "Error: Please enter a valid integer.");
                        return;
                    }
                } else if (modelSearchByNameCheckBox.isSelected()) {
                    model = selectedManufacturer.searchModel("name", input);
                } else {
                    JOptionPane.showMessageDialog(modelsPanel, "Error: Please select one of the following searching methods available.");
                    return;
                }


                if (model == null) {
                    JOptionPane.showMessageDialog(modelsPanel, "Error: No model exist with this id or name exists in this Manufacturer("+selectedManufacturer+").");
                } else {
                    selectedModel = model;
                    populateSelectedModelData();
                }
            }
        });
        modelSearchByIdCheckBox.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                modelSearchByNameCheckBox.setSelected(false);
            }
        });
        modelSearchByNameCheckBox.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                modelSearchByIdCheckBox.setSelected(false);
            }
        });
        manufacturerSearchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String input =  manufacturerSearchTextField.getText().strip();
                Manufacturer manufacturer;
                if (manufacturerSearchByIdCheckBox.isSelected()) {
                    try{
                        Integer id = Integer.parseInt(manufacturerSearchTextField.getText());
                        manufacturer = airlineManagementSystem.searchManufacturer("id", id);
                    } catch (NumberFormatException ex){
                        JOptionPane.showMessageDialog(manufacturersPanel, "Error: Please enter a valid integer.");
                        return;
                    }
                } else if (manufacturerSearchByNameCheckBox.isSelected()) {
                    manufacturer = airlineManagementSystem.searchManufacturer("name", input);
                } else {
                    JOptionPane.showMessageDialog(manufacturersPanel, "Error: Please select one of the following searching methods available.");
                    return;
                }

                if (manufacturer == null) {
                    JOptionPane.showMessageDialog(manufacturersPanel, "Error: No manufacturer exist with this id or name.");
                } else {
                    selectedManufacturer = manufacturer;
                    populateSelectedManufacturerData();
                }
            }
        });

        manufacturerSearchByIdCheckBox.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                manufacturerSearchByNameCheckBox.setSelected(false);
            }
        });
        manufacturerSearchByNameCheckBox.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                manufacturerSearchByIdCheckBox.setSelected(false);
            }
        });
    }
    /// Populate the edit panel attributes with the attribute values of the selected/queried object
    private void populateSelectedModelData() {
        modelNameTextField.setText(selectedModel.getName());
        modelLabel.setText("Update");
        modelSubmitButton.setText("Update");
        modelEditPanel.setVisible(true);
        modelDeleteButton.setEnabled(true);
        modelsSplitPane.setDividerLocation(0.5);
        modelSubmitAction = SubmitAction.UPDATE;
    }
    private void populateSelectedManufacturerData() {
        manufacturerNameTextField.setText(selectedManufacturer.getName());

        manufacturerLabel.setText("Update");
        manufacturerSubmitButton.setText("Update");
        manufacturerDeleteButton.setEnabled(true);
        manufacturerEditPanel.setVisible(true);
        modelsPanel.setVisible(true);
        manufacturersSplitPane.setDividerLocation(0.5);
        manufacturerSubmitAction = SubmitAction.UPDATE;

        modelsTableModel.setRowCount(0);

        try{
            List<Model> models = selectedManufacturer.getModels();
            Object [][] data = new Object[models.size()][2];
            for (int i = 0; i < models.size(); i++) {
                data[i][0] = models.get(i).getId();
                data[i][1] = models.get(i).getName();
            }
            for (Object[] row : data) modelsTableModel.addRow(row);
        }catch (NullPointerException ex){
            // Don't add models to the table when models list is empty.
        }
    }

    /// Resets the panel attributes values and refreshes displayed data
    public void populateData(){

        manufacturerDeleteButton.setEnabled(false);
        modelDeleteButton.setEnabled(false);

        manufacturerEditPanel.setVisible(false);
        modelsPanel.setVisible(false);
        modelEditPanel.setVisible(false);

        manufacturerSubmitAction = SubmitAction.NONE;
        modelSubmitAction = SubmitAction.NONE;

        manufacturerNameTextField.setText("");
        modelNameTextField.setText("");

        manufacturersTableModel.setRowCount(0);
        try{
            List<Manufacturer> manufacturers = airlineManagementSystem.getManufacturers();
            Object [][] data = new Object[manufacturers.size()][2];
            for (int i = 0; i < manufacturers.size(); i++) {
                data[i][0] = manufacturers.get(i).getId();
                data[i][1] = manufacturers.get(i).getName();
            }

            for (Object[] row : data) manufacturersTableModel.addRow(row);
        }catch (NullPointerException e){
            // Don't add manufacturers to the table when manufacturers list is empty.
        }
    }

    public JPanel getManufacturersPanel() {
        return manufacturersPanel;
    }
}

