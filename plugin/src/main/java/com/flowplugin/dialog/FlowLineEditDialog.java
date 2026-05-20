package com.flowplugin.dialog;

import com.flowplugin.model.FlowLine;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

/**
 * Dialog for editing line properties.
 */
public class FlowLineEditDialog extends JDialog {
    private FlowLine line;
    private JComboBox<String> fromCombo;
    private JComboBox<String> toCombo;
    private JTextField conditionField;
    private JTextField descField;
    private Runnable onSaveCallback;

    public FlowLineEditDialog(FlowLine line, List<String> nodeIds, Runnable onSaveCallback) {
        this.line = line;
        this.onSaveCallback = onSaveCallback;
        initialize(nodeIds);
    }

    private void initialize(List<String> nodeIds) {
        setTitle("Edit Line");
        setModal(true);
        setLayout(new BorderLayout(10, 10));
        setSize(350, 250);
        setLocationRelativeTo(null);

        // Create form panel
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // From node
        formPanel.add(new JLabel("From:"));
        fromCombo = new JComboBox<>(nodeIds.toArray(new String[0]));
        fromCombo.setSelectedItem(line.getFrom());
        formPanel.add(fromCombo);

        // To node
        formPanel.add(new JLabel("To:"));
        toCombo = new JComboBox<>(nodeIds.toArray(new String[0]));
        toCombo.setSelectedItem(line.getTo());
        formPanel.add(toCombo);

        // Condition
        formPanel.add(new JLabel("Condition:"));
        conditionField = new JTextField(line.getCondition() != null ? line.getCondition() : "");
        formPanel.add(conditionField);

        // Description
        formPanel.add(new JLabel("Description:"));
        descField = new JTextField(line.getDesc() != null ? line.getDesc() : "");
        formPanel.add(descField);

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

        getRootPane().setDefaultButton(okButton);
    }

    private void saveAndClose() {
        line.setFrom((String) fromCombo.getSelectedItem());
        line.setTo((String) toCombo.getSelectedItem());
        line.setCondition(conditionField.getText());
        line.setDesc(descField.getText());

        if (onSaveCallback != null) {
            onSaveCallback.run();
        }

        dispose();
    }

    public void show() {
        setVisible(true);
    }
}