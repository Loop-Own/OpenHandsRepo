package com.flowplugin.dialog;

import com.flowplugin.model.FlowNode;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Dialog for editing node properties.
 */
public class FlowNodeEditDialog extends JDialog {
    private FlowNode node;
    private JTextField idField;
    private JTextField xField;
    private JTextField yField;
    private JTextField widthField;
    private JTextField heightField;
    private JTextField descField;
    private JTextField typeField;
    private JTextField beanIdField;
    private Runnable onSaveCallback;

    public FlowNodeEditDialog(FlowNode node, Runnable onSaveCallback) {
        this.node = node;
        this.onSaveCallback = onSaveCallback;
        initialize();
    }

    private void initialize() {
        setTitle("Edit Node");
        setModal(true);
        setLayout(new BorderLayout(10, 10));
        setSize(400, 400);
        setLocationRelativeTo(null);

        // Create form panel
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ID
        formPanel.add(new JLabel("ID:"));
        idField = new JTextField(node.getId());
        idField.setEditable(false);
        formPanel.add(idField);

        // X position
        formPanel.add(new JLabel("X:"));
        xField = new JTextField(String.valueOf(node.getX()));
        formPanel.add(xField);

        // Y position
        formPanel.add(new JLabel("Y:"));
        yField = new JTextField(String.valueOf(node.getY()));
        formPanel.add(yField);

        // Width
        formPanel.add(new JLabel("Width:"));
        widthField = new JTextField(String.valueOf(node.getWidth()));
        formPanel.add(widthField);

        // Height
        formPanel.add(new JLabel("Height:"));
        heightField = new JTextField(String.valueOf(node.getHeight()));
        formPanel.add(heightField);

        // Description
        formPanel.add(new JLabel("Description:"));
        descField = new JTextField(node.getDesc() != null ? node.getDesc() : "");
        formPanel.add(descField);

        // Type
        formPanel.add(new JLabel("Type:"));
        typeField = new JTextField(node.getType() != null ? node.getType() : "");
        formPanel.add(typeField);

        // Bean ID
        formPanel.add(new JLabel("Bean ID:"));
        beanIdField = new JTextField(node.getBeanId() != null ? node.getBeanId() : "");
        formPanel.add(beanIdField);

        add(formPanel, BorderLayout.CENTER);

        // Create button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton okButton = new JButton("OK");
        okButton.addActionListener(e -> saveAndClose());
        
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        
        add(buttonPanel, BorderLayout.SOUTH);

        // Set Enter key to save
        getRootPane().setDefaultButton(okButton);
    }

    private void saveAndClose() {
        try {
            node.setX(Integer.parseInt(xField.getText()));
            node.setY(Integer.parseInt(yField.getText()));
            node.setWidth(Integer.parseInt(widthField.getText()));
            node.setHeight(Integer.parseInt(heightField.getText()));
            node.setDesc(descField.getText());
            node.setType(typeField.getText());
            node.setBeanId(beanIdField.getText());

            if (onSaveCallback != null) {
                onSaveCallback.run();
            }

            dispose();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid number format", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Show the dialog.
     */
    public void show() {
        setVisible(true);
    }
}