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
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class ExamFormPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final QuestionBankPanel questionBankPanel;

    // Exam metadata inputs
    private final JTextField examTitleField;
    private final JSpinner durationSpinner;
    private final JSpinner totalMarksSpinner;
    private final JLabel selectedCountLabel;

    // Question selection table (with Boolean checkboxes in Column 0)
    private final JTable questionSelectTable;
    private final DefaultTableModel questionSelectModel;

    // Created exams summary table
    private final JTable createdExamsTable;
    private final DefaultTableModel createdExamsModel;

    // Temporary in-memory store (replaced by Member 1's ExamDAO on Day 6)
    private final List<Object[]> mockExamsStore = new ArrayList<>();
    private int nextExamId = 1;

    public ExamFormPanel(QuestionBankPanel questionBankPanel) {
        this.questionBankPanel = questionBankPanel;

        setLayout(new BorderLayout(0, 12));
        setBackground(new Color(240, 244, 248));

        // 1. Top Builder Card (Exam details + Question checkboxes)
        JPanel builderCard = new JPanel(new BorderLayout(0, 12));
        builderCard.setBackground(Color.WHITE);
        builderCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(216, 222, 232), 1),
            new EmptyBorder(16, 20, 16, 20)
        ));

        // Header & Metadata Form
        JPanel formTop = new JPanel(new GridBagLayout());
        formTop.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel sectionTitle = new JLabel("Create New Examination");
        sectionTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        sectionTitle.setForeground(new Color(30, 41, 59));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 6;
        formTop.add(sectionTitle, gbc);

        // Exam Title
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        formTop.add(createFieldLabel("Exam Title:"), gbc);

        examTitleField = new JTextField();
        examTitleField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        examTitleField.setPreferredSize(new Dimension(240, 32));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formTop.add(examTitleField, gbc);

        // Duration (Minutes)
        gbc.gridx = 2;
        gbc.weightx = 0.0;
        formTop.add(createFieldLabel("Duration (mins):"), gbc);

        durationSpinner = new JSpinner(new SpinnerNumberModel(30, 5, 240, 5));
        durationSpinner.setFont(new Font("SansSerif", Font.PLAIN, 13));
        durationSpinner.setPreferredSize(new Dimension(80, 32));
        gbc.gridx = 3;
        gbc.weightx = 0.0;
        formTop.add(durationSpinner, gbc);

        // Total Marks
        gbc.gridx = 4;
        gbc.weightx = 0.0;
        formTop.add(createFieldLabel("Total Marks:"), gbc);

        totalMarksSpinner = new JSpinner(new SpinnerNumberModel(20, 1, 500, 5));
        totalMarksSpinner.setFont(new Font("SansSerif", Font.PLAIN, 13));
        totalMarksSpinner.setPreferredSize(new Dimension(80, 32));
        gbc.gridx = 5;
        gbc.weightx = 0.0;
        formTop.add(totalMarksSpinner, gbc);

        builderCard.add(formTop, BorderLayout.NORTH);

        // Center Question Checkbox Table
        String[] qCols = {"Select", "Q-ID", "Question Prompt", "Correct Ans"};
        questionSelectModel = new DefaultTableModel(qCols, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) {
                    return Boolean.class; // Renders interactive checkbox
                }
                if (columnIndex == 1) {
                    return Integer.class;
                }
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0; // Only the checkbox column is editable
            }
        };

        questionSelectTable = new JTable(questionSelectModel);
        questionSelectTable.setRowHeight(28);
        questionSelectTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        questionSelectTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        questionSelectTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        questionSelectTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        questionSelectTable.getColumnModel().getColumn(0).setMaxWidth(70);
        questionSelectTable.getColumnModel().getColumn(1).setPreferredWidth(55);
        questionSelectTable.getColumnModel().getColumn(1).setMaxWidth(65);
        questionSelectTable.getColumnModel().getColumn(2).setPreferredWidth(460);
        questionSelectTable.getColumnModel().getColumn(3).setPreferredWidth(90);
        questionSelectTable.getColumnModel().getColumn(3).setMaxWidth(105);

        // Update selected counter whenever a checkbox is toggled
        questionSelectModel.addTableModelListener(e -> updateSelectedCounter());

        JPanel checklistWrapper = new JPanel(new BorderLayout(0, 6));
        checklistWrapper.setBackground(Color.WHITE);

        JPanel checklistHeader = new JPanel(new BorderLayout());
        checklistHeader.setBackground(Color.WHITE);

        JLabel pickLabel = new JLabel("Select Questions to Include in This Exam:");
        pickLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        pickLabel.setForeground(new Color(51, 65, 85));

        selectedCountLabel = new JLabel("Selected: 0 questions");
        selectedCountLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        selectedCountLabel.setForeground(new Color(37, 99, 235));

        checklistHeader.add(pickLabel, BorderLayout.WEST);
        checklistHeader.add(selectedCountLabel, BorderLayout.EAST);

        checklistWrapper.add(checklistHeader, BorderLayout.NORTH);
        checklistWrapper.add(new JScrollPane(questionSelectTable), BorderLayout.CENTER);

        builderCard.add(checklistWrapper, BorderLayout.CENTER);

        // Bottom Action Bar
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionBar.setBackground(Color.WHITE);

        JButton refreshQuestionsBtn = createActionButton("Refresh Question List", new Color(71, 85, 105));
        JButton clearSelectionBtn = createActionButton("Reset Form", new Color(100, 116, 139));
        JButton createExamBtn = createActionButton("Create Exam", new Color(37, 99, 235));

        refreshQuestionsBtn.addActionListener(e -> reloadAvailableQuestions());
        clearSelectionBtn.addActionListener(e -> resetForm());
        createExamBtn.addActionListener(e -> handleCreateExam());

        actionBar.add(refreshQuestionsBtn);
        actionBar.add(clearSelectionBtn);
        actionBar.add(createExamBtn);

        builderCard.add(actionBar, BorderLayout.SOUTH);

        // 2. Bottom Card: Created Exams Overview
        JPanel examsCard = new JPanel(new BorderLayout(0, 8));
        examsCard.setBackground(Color.WHITE);
        examsCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(216, 222, 232), 1),
            new EmptyBorder(14, 18, 14, 18)
        ));

        JLabel examsHeader = new JLabel("Published Exams");
        examsHeader.setFont(new Font("SansSerif", Font.BOLD, 14));
        examsHeader.setForeground(new Color(30, 41, 59));
        examsCard.add(examsHeader, BorderLayout.NORTH);

        String[] examCols = {"Exam ID", "Exam Title", "Duration (mins)", "Total Marks", "Questions Count", "Question IDs"};
        createdExamsModel = new DefaultTableModel(examCols, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        createdExamsTable = new JTable(createdExamsModel);
        createdExamsTable.setRowHeight(28);
        createdExamsTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        createdExamsTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        createdExamsTable.getColumnModel().getColumn(0).setPreferredWidth(70);
        createdExamsTable.getColumnModel().getColumn(0).setMaxWidth(85);
        createdExamsTable.getColumnModel().getColumn(1).setPreferredWidth(260);

        examsCard.add(new JScrollPane(createdExamsTable), BorderLayout.CENTER);

        // Split Pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, builderCard, examsCard);
        splitPane.setResizeWeight(0.60);
        splitPane.setBorder(null);
        splitPane.setDividerSize(8);

        add(splitPane, BorderLayout.CENTER);

        reloadAvailableQuestions();
    }

    /**
     * Pulls latest questions from QuestionBankPanel (or QuestionDAO once connected).
     */
    public void reloadAvailableQuestions() {
        questionSelectModel.setRowCount(0);
        List<Object[]> questions = questionBankPanel.getAvailableQuestionsSnapshot();
        for (Object[] q : questions) {
            questionSelectModel.addRow(new Object[]{
                Boolean.FALSE,
                q[0], // Question ID
                q[1], // Question Text
                q[6]  // Correct Option
            });
        }
        updateSelectedCounter();
    }

    private void updateSelectedCounter() {
        int count = 0;
        for (int i = 0; i < questionSelectModel.getRowCount(); i++) {
            Boolean checked = (Boolean) questionSelectModel.getValueAt(i, 0);
            if (Boolean.TRUE.equals(checked)) {
                count++;
            }
        }
        selectedCountLabel.setText("Selected: " + count + (count == 1 ? " question" : " questions"));
    }

    private void handleCreateExam() {
        String title = examTitleField.getText().trim();
        int duration = (int) durationSpinner.getValue();
        int totalMarks = (int) totalMarksSpinner.getValue();

        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter an Exam Title.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Duplicate exam title guard
        for (Object[] existing : mockExamsStore) {
            if (existing[1].toString().equalsIgnoreCase(title)) {
                JOptionPane.showMessageDialog(
                    this,
                    "An exam with this title already exists.",
                    "Duplicate Exam",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }
        }

        List<Integer> selectedQuestionIds = new ArrayList<>();
        for (int i = 0; i < questionSelectModel.getRowCount(); i++) {
            Boolean isSelected = (Boolean) questionSelectModel.getValueAt(i, 0);
            if (Boolean.TRUE.equals(isSelected)) {
                selectedQuestionIds.add((Integer) questionSelectModel.getValueAt(i, 1));
            }
        }

        if (selectedQuestionIds.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please select at least one question from the Question Bank.",
                "No Questions Selected",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Save exam (will call ExamDAO.createExam(exam, selectedQuestionIds) when wired to DB)
        Object[] examRecord = new Object[]{
            nextExamId++,
            title,
            duration,
            totalMarks,
            selectedQuestionIds.size(),
            selectedQuestionIds.toString()
        };
        mockExamsStore.add(examRecord);
        refreshCreatedExamsTable();
        resetForm();

        JOptionPane.showMessageDialog(
            this,
            "Exam \"" + title + "\" created with " + selectedQuestionIds.size() + " question(s)!",
            "Exam Published",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void refreshCreatedExamsTable() {
        createdExamsModel.setRowCount(0);
        for (Object[] row : mockExamsStore) {
            createdExamsModel.addRow(row);
        }
    }

    public void resetForm() {
        examTitleField.setText("");
        durationSpinner.setValue(30);
        totalMarksSpinner.setValue(20);
        for (int i = 0; i < questionSelectModel.getRowCount(); i++) {
            questionSelectModel.setValueAt(Boolean.FALSE, i, 0);
        }
        updateSelectedCounter();
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(new Color(51, 65, 85));
        return label;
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