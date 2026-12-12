package com.qveto.proctorcore.ui.admin;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class QuestionBankPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    // Form inputs
    private final JTextArea questionTextArea;
    private final JTextField optionAField;
    private final JTextField optionBField;
    private final JTextField optionCField;
    private final JTextField optionDField;

    private final JRadioButton radioA;
    private final JRadioButton radioB;
    private final JRadioButton radioC;
    private final JRadioButton radioD;
    private final ButtonGroup correctOptionGroup;

    // Action buttons
    private final JButton addButton;
    private final JButton updateButton;
    private final JButton deleteButton;
    private final JButton clearButton;

    // Table components
    private final JTable questionTable;
    private final DefaultTableModel tableModel;

    // Track currently selected question ID (-1 means creating a new question)
    private int selectedQuestionId = -1;

    // Day 4 in-memory store (Replaced by Member 1's QuestionDAO on Day 6)
    private final List<Object[]> mockQuestionStore = new ArrayList<>();
    private int nextMockId = 1;

    public QuestionBankPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(new Color(240, 244, 248));

        // 1. Top Form Card
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(216, 222, 232), 1),
            new EmptyBorder(16, 20, 16, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Section Title
        JLabel sectionTitle = new JLabel("Question Editor");
        sectionTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        sectionTitle.setForeground(new Color(30, 41, 59));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 4;
        formCard.add(sectionTitle, gbc);

        // Question Prompt Label & TextArea
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formCard.add(createFieldLabel("Question Text:"), gbc);

        questionTextArea = new JTextArea(3, 40);
        questionTextArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        questionTextArea.setLineWrap(true);
        questionTextArea.setWrapStyleWord(true);
        JScrollPane textScroll = new JScrollPane(questionTextArea);
        textScroll.setPreferredSize(new Dimension(500, 65));

        gbc.gridx = 1;
        gbc.gridwidth = 3;
        gbc.weightx = 1.0;
        formCard.add(textScroll, gbc);

        // Options A & B (Row 2)
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.CENTER;

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        formCard.add(createFieldLabel("Option A:"), gbc);

        optionAField = new JTextField();
        optionAField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        gbc.gridx = 1;
        gbc.weightx = 0.5;
        formCard.add(optionAField, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.0;
        formCard.add(createFieldLabel("Option B:"), gbc);

        optionBField = new JTextField();
        optionBField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        gbc.gridx = 3;
        gbc.weightx = 0.5;
        formCard.add(optionBField, gbc);

        // Options C & D (Row 3)
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        formCard.add(createFieldLabel("Option C:"), gbc);

        optionCField = new JTextField();
        optionCField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        gbc.gridx = 1;
        gbc.weightx = 0.5;
        formCard.add(optionCField, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.0;
        formCard.add(createFieldLabel("Option D:"), gbc);

        optionDField = new JTextField();
        optionDField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        gbc.gridx = 3;
        gbc.weightx = 0.5;
        formCard.add(optionDField, gbc);

        // Correct Answer Radio Group (Row 4)
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        formCard.add(createFieldLabel("Correct Option:"), gbc);

        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        radioPanel.setBackground(Color.WHITE);

        radioA = createOptionRadio("Option A");
        radioB = createOptionRadio("Option B");
        radioC = createOptionRadio("Option C");
        radioD = createOptionRadio("Option D");

        correctOptionGroup = new ButtonGroup();
        correctOptionGroup.add(radioA);
        correctOptionGroup.add(radioB);
        correctOptionGroup.add(radioC);
        correctOptionGroup.add(radioD);

        radioPanel.add(radioA);
        radioPanel.add(radioB);
        radioPanel.add(radioC);
        radioPanel.add(radioD);

        gbc.gridx = 1;
        gbc.gridwidth = 3;
        gbc.weightx = 1.0;
        formCard.add(radioPanel, gbc);

        // CRUD Action Buttons (Row 5)
        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        buttonBar.setBackground(Color.WHITE);

        addButton = createActionButton("Add Question", new Color(37, 99, 235));
        updateButton = createActionButton("Update Selected", new Color(16, 185, 129));
        deleteButton = createActionButton("Delete Selected", new Color(220, 38, 38));
        clearButton = createActionButton("Clear Form", new Color(100, 116, 139));

        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);

        addButton.addActionListener(e -> handleAddQuestion());
        updateButton.addActionListener(e -> handleUpdateQuestion());
        deleteButton.addActionListener(e -> handleDeleteQuestion());
        clearButton.addActionListener(e -> clearForm());

        buttonBar.add(addButton);
        buttonBar.add(updateButton);
        buttonBar.add(deleteButton);
        buttonBar.add(clearButton);

        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        formCard.add(buttonBar, gbc);

        // 2. Bottom Table Card
        JPanel tableCard = new JPanel(new BorderLayout(0, 8));
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(216, 222, 232), 1),
            new EmptyBorder(14, 18, 14, 18)
        ));

        JLabel tableHeader = new JLabel("Saved Question Bank (Click a row to edit or delete)");
        tableHeader.setFont(new Font("SansSerif", Font.BOLD, 14));
        tableHeader.setForeground(new Color(30, 41, 59));
        tableCard.add(tableHeader, BorderLayout.NORTH);

        String[] columns = {"ID", "Question", "Option A", "Option B", "Option C", "Option D", "Correct"};
        tableModel = new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Force edits through the form above
            }
        };

        questionTable = new JTable(tableModel);
        questionTable.setRowHeight(28);
        questionTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        questionTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        questionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Set sensible column widths
        questionTable.getColumnModel().getColumn(0).setPreferredWidth(45);
        questionTable.getColumnModel().getColumn(0).setMaxWidth(60);
        questionTable.getColumnModel().getColumn(1).setPreferredWidth(300);
        questionTable.getColumnModel().getColumn(6).setPreferredWidth(65);
        questionTable.getColumnModel().getColumn(6).setMaxWidth(80);

        // Populate form when an admin selects a row
        questionTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelectedRow();
            }
        });

        tableCard.add(new JScrollPane(questionTable), BorderLayout.CENTER);

        // Split Pane so the admin can resize form vs. table comfortably
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, formCard, tableCard);
        splitPane.setResizeWeight(0.45);
        splitPane.setBorder(null);
        splitPane.setDividerSize(8);

        add(splitPane, BorderLayout.CENTER);

        // Load sample questions for Day 4 testing
        seedMockQuestions();
        refreshTable();
    }

    private void seedMockQuestions() {
        mockQuestionStore.add(new Object[]{
            nextMockId++,
            "Which layout manager arranges components in five regions (North, South, East, West, Center)?",
            "FlowLayout", "BorderLayout", "GridLayout", "CardLayout",
            "B"
        });
        mockQuestionStore.add(new Object[]{
            nextMockId++,
            "Which class is used in Java Swing to create a countdown timer safely on the Event Dispatch Thread?",
            "java.util.Timer", "Thread.sleep", "javax.swing.Timer", "ScheduledExecutor",
            "C"
        });
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Object[] row : mockQuestionStore) {
            tableModel.addRow(row);
        }
    }

    private void handleAddQuestion() {
        String qText = questionTextArea.getText().trim();
        String optA = optionAField.getText().trim();
        String optB = optionBField.getText().trim();
        String optC = optionCField.getText().trim();
        String optD = optionDField.getText().trim();
        String correct = getSelectedCorrectOption();

        if (!validateForm(qText, optA, optB, optC, optD, correct)) {
            return;
        }

        // Duplicate question check (Day 8 rule built in early)
        for (Object[] existing : mockQuestionStore) {
            if (existing[1].toString().equalsIgnoreCase(qText)) {
                JOptionPane.showMessageDialog(
                    this,
                    "An identical question already exists in the Question Bank.",
                    "Duplicate Question",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }
        }

        mockQuestionStore.add(new Object[]{nextMockId++, qText, optA, optB, optC, optD, correct});
        refreshTable();
        clearForm();
        JOptionPane.showMessageDialog(this, "Question added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleUpdateQuestion() {
        if (selectedQuestionId == -1) {
            return;
        }

        String qText = questionTextArea.getText().trim();
        String optA = optionAField.getText().trim();
        String optB = optionBField.getText().trim();
        String optC = optionCField.getText().trim();
        String optD = optionDField.getText().trim();
        String correct = getSelectedCorrectOption();

        if (!validateForm(qText, optA, optB, optC, optD, correct)) {
            return;
        }

        for (Object[] row : mockQuestionStore) {
            if ((int) row[0] == selectedQuestionId) {
                row[1] = qText;
                row[2] = optA;
                row[3] = optB;
                row[4] = optC;
                row[5] = optD;
                row[6] = correct;
                break;
            }
        }

        refreshTable();
        clearForm();
        JOptionPane.showMessageDialog(this, "Question updated successfully!", "Updated", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleDeleteQuestion() {
        if (selectedQuestionId == -1) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete Question ID #" + selectedQuestionId + "?\nThis action cannot be undone.",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            mockQuestionStore.removeIf(row -> (int) row[0] == selectedQuestionId);
            refreshTable();
            clearForm();
        }
    }

    private void populateFormFromSelectedRow() {
        int viewRow = questionTable.getSelectedRow();
        if (viewRow < 0) {
            return;
        }

        int modelRow = questionTable.convertRowIndexToModel(viewRow);
        selectedQuestionId = (int) tableModel.getValueAt(modelRow, 0);
        questionTextArea.setText(tableModel.getValueAt(modelRow, 1).toString());
        optionAField.setText(tableModel.getValueAt(modelRow, 2).toString());
        optionBField.setText(tableModel.getValueAt(modelRow, 3).toString());
        optionCField.setText(tableModel.getValueAt(modelRow, 4).toString());
        optionDField.setText(tableModel.getValueAt(modelRow, 5).toString());

        String correct = tableModel.getValueAt(modelRow, 6).toString();
        switch (correct) {
            case "A":
                radioA.setSelected(true);
                break;
            case "B":
                radioB.setSelected(true);
                break;
            case "C":
                radioC.setSelected(true);
                break;
            case "D":
                radioD.setSelected(true);
                break;
            default:
                correctOptionGroup.clearSelection();
                break;
        }

        addButton.setEnabled(false);
        updateButton.setEnabled(true);
        deleteButton.setEnabled(true);
    }

    public void clearForm() {
        selectedQuestionId = -1;
        questionTextArea.setText("");
        optionAField.setText("");
        optionBField.setText("");
        optionCField.setText("");
        optionDField.setText("");
        correctOptionGroup.clearSelection();
        questionTable.clearSelection();

        addButton.setEnabled(true);
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    private boolean validateForm(String qText, String optA, String optB, String optC, String optD, String correct) {
        if (qText.isEmpty() || optA.isEmpty() || optB.isEmpty() || optC.isEmpty() || optD.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please fill in the question text and all four options (A, B, C, D).",
                "Missing Fields",
                JOptionPane.WARNING_MESSAGE
            );
            return false;
        }
        if (correct == null) {
            JOptionPane.showMessageDialog(
                this,
                "Please select which option (A, B, C, or D) is the correct answer.",
                "Correct Answer Required",
                JOptionPane.WARNING_MESSAGE
            );
            return false;
        }
        return true;
    }

    private String getSelectedCorrectOption() {
        if (radioA.isSelected()) return "A";
        if (radioB.isSelected()) return "B";
        if (radioC.isSelected()) return "C";
        if (radioD.isSelected()) return "D";
        return null;
    }

    /**
     * Exposes current mock questions so Day 5 ExamFormPanel can display them immediately.
     */
    public List<Object[]> getAvailableQuestionsSnapshot() {
        return new ArrayList<>(mockQuestionStore);
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(new Color(51, 65, 85));
        return label;
    }

    private JRadioButton createOptionRadio(String text) {
        JRadioButton radio = new JRadioButton(text);
        radio.setFont(new Font("SansSerif", Font.BOLD, 12));
        radio.setBackground(Color.WHITE);
        radio.setForeground(new Color(30, 41, 59));
        return radio;
    }

    private JButton createActionButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        return btn;
    }
}