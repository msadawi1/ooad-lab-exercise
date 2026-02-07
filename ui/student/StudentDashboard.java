package ui.student;

import data.DataStore;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;
import model.enums.PresentationType;
import service.*;
import ui.MainFrame;

public class StudentDashboard extends JPanel {
    private MainFrame mainFrame;
    private UserService userService;
    private SubmissionService submissionService;
    private EvaluationService evaluationService;
    private SessionService sessionService;

    // Font constants
    private static final Font LABEL_FONT = new Font("Arial", Font.PLAIN, 16);
    private static final Font FIELD_FONT = new Font("Arial", Font.PLAIN, 15);
    private static final Font BUTTON_FONT = new Font("Arial", Font.BOLD, 14);
    private static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 24);
    private static final Font TAB_FONT = new Font("Arial", Font.PLAIN, 16);

    private JTabbedPane tabbedPane;
    private JPanel registrationPanel;
    private JPanel statusPanel;
    private JPanel resultsPanel;

    // Registration form fields
    private JTextField titleField;
    private JTextArea abstractArea;
    private JTextField supervisorField;
    private JRadioButton oralRadio;
    private JRadioButton posterRadio;
    private JTextField filePathField;
    private JButton browseButton;
    private JButton submitButton;

    // Status display
    private JTextArea statusArea;

    // Results display
    private JTable evaluationsTable;
    private DefaultTableModel evaluationsTableModel;
    private JTextArea commentsArea;

    public StudentDashboard(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.userService = new UserService();
        this.submissionService = new SubmissionService();
        this.evaluationService = new EvaluationService();
        this.sessionService = new SessionService();
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // Tabbed pane for different sections
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(TAB_FONT);

        registrationPanel = createRegistrationPanel();
        statusPanel = createStatusPanel();
        resultsPanel = createResultsPanel();

        tabbedPane.addTab("Registration", registrationPanel);
        tabbedPane.addTab("Submission Status", statusPanel);
        tabbedPane.addTab("Evaluation Results", resultsPanel);

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(70, 130, 180));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("Student Dashboard");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(Color.WHITE);
        panel.add(titleLabel, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setOpaque(false);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(BUTTON_FONT);
        refreshButton.addActionListener(e -> refreshData());
        rightPanel.add(refreshButton);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(BUTTON_FONT);
        logoutButton.addActionListener(e -> mainFrame.logout());
        rightPanel.add(logoutButton);

        panel.add(rightPanel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createRegistrationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // Research Title
        JLabel lbl1 = new JLabel("Research Title:");
        lbl1.setFont(LABEL_FONT);
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(lbl1, gbc);

        titleField = new JTextField(40);
        titleField.setFont(FIELD_FONT);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(titleField, gbc);

        // Abstract
        JLabel lbl2 = new JLabel("Abstract:");
        lbl2.setFont(LABEL_FONT);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(lbl2, gbc);

        abstractArea = new JTextArea(6, 40);
        abstractArea.setFont(FIELD_FONT);
        abstractArea.setLineWrap(true);
        abstractArea.setWrapStyleWord(true);
        JScrollPane abstractScroll = new JScrollPane(abstractArea);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(abstractScroll, gbc);

        // Supervisor
        JLabel lbl3 = new JLabel("Supervisor Name:");
        lbl3.setFont(LABEL_FONT);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(lbl3, gbc);

        supervisorField = new JTextField(40);
        supervisorField.setFont(FIELD_FONT);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(supervisorField, gbc);

        // Presentation Type
        JLabel lbl4 = new JLabel("Presentation Type:");
        lbl4.setFont(LABEL_FONT);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(lbl4, gbc);

        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ButtonGroup typeGroup = new ButtonGroup();
        oralRadio = new JRadioButton("Oral Presentation");
        oralRadio.setFont(FIELD_FONT);
        posterRadio = new JRadioButton("Poster Presentation");
        posterRadio.setFont(FIELD_FONT);
        oralRadio.setSelected(true);
        typeGroup.add(oralRadio);
        typeGroup.add(posterRadio);
        typePanel.add(oralRadio);
        typePanel.add(posterRadio);
        gbc.gridx = 1;
        formPanel.add(typePanel, gbc);

        // File Upload
        JLabel lbl5 = new JLabel("Presentation File:");
        lbl5.setFont(LABEL_FONT);
        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(lbl5, gbc);

        JPanel filePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filePathField = new JTextField(30);
        filePathField.setFont(FIELD_FONT);
        filePathField.setEditable(false);
        browseButton = new JButton("Browse...");
        browseButton.setFont(BUTTON_FONT);
        browseButton.addActionListener(e -> browseFile());
        filePanel.add(filePathField);
        filePanel.add(browseButton);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        formPanel.add(filePanel, gbc);

        // Submit Button
        submitButton = new JButton("Submit Registration");
        submitButton.setFont(BUTTON_FONT);
        submitButton.setBackground(new Color(60, 179, 113));
        submitButton.setForeground(Color.BLACK);
        submitButton.addActionListener(e -> submitRegistration());
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(20, 10, 10, 10);
        formPanel.add(submitButton, gbc);

        panel.add(formPanel, BorderLayout.NORTH);

        return panel;
    }

    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel label = new JLabel("Your Submission Status");
        label.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(label, BorderLayout.NORTH);

        statusArea = new JTextArea();
        statusArea.setEditable(false);
        statusArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        statusArea.setBackground(new Color(250, 250, 250));
        JScrollPane scrollPane = new JScrollPane(statusArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createResultsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel label = new JLabel("Your Evaluation Results");
        label.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(label, BorderLayout.NORTH);

        // Evaluations table
        String[] columns = {"Evaluator", "Problem Clarity", "Methodology", "Results", "Presentation", "Total Score"};
        evaluationsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        evaluationsTable = new JTable(evaluationsTableModel);
        evaluationsTable.setFont(FIELD_FONT);
        evaluationsTable.setRowHeight(30);
        evaluationsTable.getTableHeader().setFont(LABEL_FONT);
        evaluationsTable.getSelectionModel().addListSelectionListener(e -> showSelectedComments());
        JScrollPane tableScroll = new JScrollPane(evaluationsTable);
        tableScroll.setPreferredSize(new Dimension(0, 200));

        // Comments area
        JPanel commentsPanel = new JPanel(new BorderLayout());
        commentsPanel.setBorder(BorderFactory.createTitledBorder("Evaluator Comments"));
        commentsArea = new JTextArea(5, 40);
        commentsArea.setFont(new Font("Arial", Font.PLAIN, 14));
        commentsArea.setEditable(false);
        commentsArea.setLineWrap(true);
        commentsArea.setWrapStyleWord(true);
        commentsPanel.add(new JScrollPane(commentsArea), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableScroll, commentsPanel);
        splitPane.setResizeWeight(0.6);
        panel.add(splitPane, BorderLayout.CENTER);

        return panel;
    }

    private void browseFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(java.io.File f) {
                if (f.isDirectory()) return true;
                String name = f.getName().toLowerCase();
                return name.endsWith(".pptx") || name.endsWith(".ppt") ||
                       name.endsWith(".pdf") || name.endsWith(".png") ||
                       name.endsWith(".jpg") || name.endsWith(".jpeg");
            }

            @Override
            public String getDescription() {
                return "Presentation Files (*.pptx, *.ppt, *.pdf, *.png, *.jpg)";
            }
        });

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            filePathField.setText(fileChooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void submitRegistration() {
        String title = titleField.getText().trim();
        String abstractText = abstractArea.getText().trim();
        String supervisor = supervisorField.getText().trim();
        PresentationType type = oralRadio.isSelected() ? PresentationType.ORAL : PresentationType.POSTER;
        String filePath = filePathField.getText().trim();

        if (title.isEmpty() || abstractText.isEmpty() || supervisor.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in all required fields (Title, Abstract, Supervisor).",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        User currentUser = userService.getCurrentUser();
        if (currentUser == null || !(currentUser instanceof Student)) {
            JOptionPane.showMessageDialog(this,
                    "Please login as a student first.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Student student = (Student) currentUser;

        // Check if already has a submission
        Submission existing = submissionService.getSubmissionByStudent(student.getId());
        if (existing != null) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "You already have a submission. Do you want to update it?",
                    "Update Submission",
                    JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                existing.setResearchTitle(title);
                existing.setAbstractText(abstractText);
                existing.setSupervisorName(supervisor);
                existing.setPresentationType(type);
                if (!filePath.isEmpty()) {
                    existing.setFilePath(filePath);
                }
                submissionService.updateSubmission(existing);
                JOptionPane.showMessageDialog(this,
                        "Submission updated successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } else {
            Submission submission = submissionService.createSubmission(
                    student.getId(), title, abstractText, supervisor, type);
            if (!filePath.isEmpty()) {
                submissionService.uploadFile(submission.getId(), filePath);
            }
            student.setSupervisorName(supervisor);
            JOptionPane.showMessageDialog(this,
                    "Registration submitted successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
        }

        refreshData();
        tabbedPane.setSelectedIndex(1); // Switch to status tab
    }

    private void showSelectedComments() {
        int selectedRow = evaluationsTable.getSelectedRow();
        if (selectedRow >= 0) {
            User currentUser = userService.getCurrentUser();
            if (currentUser instanceof Student) {
                Submission sub = submissionService.getSubmissionByStudent(currentUser.getId());
                if (sub != null) {
                    List<Evaluation> evaluations = evaluationService.getEvaluationsBySubmission(sub.getId());
                    if (selectedRow < evaluations.size()) {
                        Evaluation eval = evaluations.get(selectedRow);
                        commentsArea.setText(eval.getComments() != null ? eval.getComments() : "No comments provided.");
                    }
                }
            }
        }
    }

    public void refreshData() {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null || !(currentUser instanceof Student)) {
            return;
        }

        Student student = (Student) currentUser;
        Submission submission = submissionService.getSubmissionByStudent(student.getId());

        // Refresh status panel
        StringBuilder status = new StringBuilder();
        status.append("Student: ").append(student.getName()).append("\n");
        status.append("Email: ").append(student.getEmail()).append("\n\n");

        if (submission == null) {
            status.append("Status: No submission yet\n");
            status.append("Please register for the seminar using the Registration tab.\n");
        } else {
            status.append("=== SUBMISSION DETAILS ===\n\n");
            status.append("Research Title: ").append(submission.getResearchTitle()).append("\n");
            status.append("Presentation Type: ").append(submission.getPresentationType().getDisplayName()).append("\n");
            status.append("Supervisor: ").append(submission.getSupervisorName()).append("\n");
            status.append("File: ").append(submission.getFilePath() != null ? submission.getFilePath() : "Not uploaded").append("\n");
            status.append("Submission Date: ").append(submission.getSubmissionDate()).append("\n\n");

            if (submission.getAssignedSessionId() != null) {
                Session session = sessionService.getSession(submission.getAssignedSessionId());
                if (session != null) {
                    status.append("=== ASSIGNED SESSION ===\n\n");
                    status.append("Session: ").append(session.getSessionName()).append("\n");
                    status.append("Date: ").append(session.getDate()).append("\n");
                    status.append("Time: ").append(session.getStartTime()).append(" - ").append(session.getEndTime()).append("\n");
                    status.append("Venue: ").append(session.getVenue()).append("\n");

                    if (submission.getPresentationType() == PresentationType.POSTER && submission.getBoardId() != null) {
                        status.append("Board ID: ").append(submission.getBoardId()).append("\n");
                    }
                }
            } else {
                status.append("Session: Not yet assigned\n");
            }

            // Pre-fill registration form with existing data
            titleField.setText(submission.getResearchTitle());
            abstractArea.setText(submission.getAbstractText());
            supervisorField.setText(submission.getSupervisorName());
            if (submission.getPresentationType() == PresentationType.ORAL) {
                oralRadio.setSelected(true);
            } else {
                posterRadio.setSelected(true);
            }
            if (submission.getFilePath() != null) {
                filePathField.setText(submission.getFilePath());
            }
        }

        statusArea.setText(status.toString());
        statusArea.setCaretPosition(0);

        // Refresh evaluation results
        evaluationsTableModel.setRowCount(0);
        commentsArea.setText("");

        if (submission != null) {
            List<Evaluation> evaluations = evaluationService.getEvaluationsBySubmission(submission.getId());
            for (Evaluation eval : evaluations) {
                User evaluator = DataStore.getInstance().getUser(eval.getEvaluatorId());
                String evaluatorName = evaluator != null ? evaluator.getName() : "Unknown";
                evaluationsTableModel.addRow(new Object[]{
                        evaluatorName,
                        eval.getProblemClarityScore() + "/10",
                        eval.getMethodologyScore() + "/10",
                        eval.getResultsScore() + "/10",
                        eval.getPresentationScore() + "/10",
                        String.format("%.2f%%", eval.getTotalScore())
                });
            }

            if (!evaluations.isEmpty()) {
                double avgScore = evaluationService.calculateAverageScore(submission.getId());
                evaluationsTableModel.addRow(new Object[]{
                        "AVERAGE",
                        "-",
                        "-",
                        "-",
                        "-",
                        String.format("%.2f%%", avgScore)
                });
            }
        }
    }
}
