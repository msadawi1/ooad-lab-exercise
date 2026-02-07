package ui.evaluator;

import ui.MainFrame;
import model.*;
import service.*;
import data.DataStore;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class EvaluatorDashboard extends JPanel {
    private MainFrame mainFrame;
    private UserService userService;
    private SessionService sessionService;
    private EvaluationService evaluationService;

    // Font constants
    private static final Font LABEL_FONT = new Font("Arial", Font.PLAIN, 16);
    private static final Font FIELD_FONT = new Font("Arial", Font.PLAIN, 15);
    private static final Font BUTTON_FONT = new Font("Arial", Font.BOLD, 14);
    private static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 24);
    private static final Font TAB_FONT = new Font("Arial", Font.PLAIN, 16);

    private JTabbedPane tabbedPane;
    private JPanel assignedSessionsPanel;
    private JPanel evaluationPanel;

    // Assigned sessions table
    private JTable sessionsTable;
    private DefaultTableModel sessionsTableModel;

    // Presentations table
    private JTable presentationsTable;
    private DefaultTableModel presentationsTableModel;

    // Evaluation form
    private JLabel selectedPresentationLabel;
    private JSpinner problemClaritySpinner;
    private JSpinner methodologySpinner;
    private JSpinner resultsSpinner;
    private JSpinner presentationSpinner;
    private JTextArea commentsArea;
    private JButton submitEvaluationButton;

    private String selectedSubmissionId;
    private String selectedSessionId;

    public EvaluatorDashboard(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.userService = new UserService();
        this.sessionService = new SessionService();
        this.evaluationService = new EvaluationService();
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // Tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(TAB_FONT);

        assignedSessionsPanel = createAssignedSessionsPanel();
        evaluationPanel = createEvaluationPanel();

        tabbedPane.addTab("Assigned Sessions", assignedSessionsPanel);
        tabbedPane.addTab("Evaluate Presentation", evaluationPanel);

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(34, 139, 34));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("Evaluator Dashboard");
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

    private JPanel createAssignedSessionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Sessions table
        JPanel sessionsSection = new JPanel(new BorderLayout());
        sessionsSection.setBorder(BorderFactory.createTitledBorder("Your Assigned Sessions"));

        String[] sessionColumns = {"Session Name", "Date", "Time", "Venue", "Type", "Presentations"};
        sessionsTableModel = new DefaultTableModel(sessionColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        sessionsTable = new JTable(sessionsTableModel);
        sessionsTable.setFont(FIELD_FONT);
        sessionsTable.setRowHeight(30);
        sessionsTable.getTableHeader().setFont(LABEL_FONT);
        sessionsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadPresentationsForSession();
            }
        });
        JScrollPane sessionsScroll = new JScrollPane(sessionsTable);
        sessionsScroll.setPreferredSize(new Dimension(0, 180));
        sessionsSection.add(sessionsScroll, BorderLayout.CENTER);

        // Presentations table
        JPanel presentationsSection = new JPanel(new BorderLayout());
        presentationsSection.setBorder(BorderFactory.createTitledBorder("Presentations to Evaluate"));

        String[] presentationColumns = {"Title", "Presenter", "Type", "Status"};
        presentationsTableModel = new DefaultTableModel(presentationColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        presentationsTable = new JTable(presentationsTableModel);
        presentationsTable.setFont(FIELD_FONT);
        presentationsTable.setRowHeight(30);
        presentationsTable.getTableHeader().setFont(LABEL_FONT);
        JScrollPane presentationsScroll = new JScrollPane(presentationsTable);
        presentationsSection.add(presentationsScroll, BorderLayout.CENTER);

        JButton evaluateButton = new JButton("Evaluate Selected");
        evaluateButton.setFont(BUTTON_FONT);
        evaluateButton.addActionListener(e -> openEvaluationForm());
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(evaluateButton);
        presentationsSection.add(buttonPanel, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, sessionsSection, presentationsSection);
        splitPane.setResizeWeight(0.4);
        panel.add(splitPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createEvaluationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Selected presentation info
        selectedPresentationLabel = new JLabel("No presentation selected");
        selectedPresentationLabel.setFont(new Font("Arial", Font.BOLD, 16));
        selectedPresentationLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        panel.add(selectedPresentationLabel, BorderLayout.NORTH);

        // Evaluation form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Evaluation Rubric"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.anchor = GridBagConstraints.WEST;

        // Problem Clarity
        JLabel lbl1 = new JLabel("Problem Clarity (1-10):");
        lbl1.setFont(LABEL_FONT);
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(lbl1, gbc);
        problemClaritySpinner = new JSpinner(new SpinnerNumberModel(5, 1, 10, 1));
        problemClaritySpinner.setFont(FIELD_FONT);
        problemClaritySpinner.setPreferredSize(new Dimension(70, 30));
        gbc.gridx = 1;
        formPanel.add(problemClaritySpinner, gbc);
        JLabel desc1 = new JLabel("Clear definition of research problem");
        desc1.setFont(new Font("Arial", Font.ITALIC, 14));
        gbc.gridx = 2;
        formPanel.add(desc1, gbc);

        // Methodology
        JLabel lbl2 = new JLabel("Methodology (1-10):");
        lbl2.setFont(LABEL_FONT);
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(lbl2, gbc);
        methodologySpinner = new JSpinner(new SpinnerNumberModel(5, 1, 10, 1));
        methodologySpinner.setFont(FIELD_FONT);
        methodologySpinner.setPreferredSize(new Dimension(70, 30));
        gbc.gridx = 1;
        formPanel.add(methodologySpinner, gbc);
        JLabel desc2 = new JLabel("Appropriate research methods used");
        desc2.setFont(new Font("Arial", Font.ITALIC, 14));
        gbc.gridx = 2;
        formPanel.add(desc2, gbc);

        // Results
        JLabel lbl3 = new JLabel("Results (1-10):");
        lbl3.setFont(LABEL_FONT);
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(lbl3, gbc);
        resultsSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 10, 1));
        resultsSpinner.setFont(FIELD_FONT);
        resultsSpinner.setPreferredSize(new Dimension(70, 30));
        gbc.gridx = 1;
        formPanel.add(resultsSpinner, gbc);
        JLabel desc3 = new JLabel("Quality and significance of findings");
        desc3.setFont(new Font("Arial", Font.ITALIC, 14));
        gbc.gridx = 2;
        formPanel.add(desc3, gbc);

        // Presentation
        JLabel lbl4 = new JLabel("Presentation (1-10):");
        lbl4.setFont(LABEL_FONT);
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(lbl4, gbc);
        presentationSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 10, 1));
        presentationSpinner.setFont(FIELD_FONT);
        presentationSpinner.setPreferredSize(new Dimension(70, 30));
        gbc.gridx = 1;
        formPanel.add(presentationSpinner, gbc);
        JLabel desc4 = new JLabel("Communication and visual quality");
        desc4.setFont(new Font("Arial", Font.ITALIC, 14));
        gbc.gridx = 2;
        formPanel.add(desc4, gbc);

        // Comments
        JLabel lbl5 = new JLabel("Comments:");
        lbl5.setFont(LABEL_FONT);
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 1;
        formPanel.add(lbl5, gbc);

        commentsArea = new JTextArea(5, 40);
        commentsArea.setFont(FIELD_FONT);
        commentsArea.setLineWrap(true);
        commentsArea.setWrapStyleWord(true);
        JScrollPane commentsScroll = new JScrollPane(commentsArea);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(commentsScroll, gbc);

        // Submit button
        submitEvaluationButton = new JButton("Submit Evaluation");
        submitEvaluationButton.setFont(BUTTON_FONT);
        submitEvaluationButton.setBackground(new Color(60, 179, 113));
        submitEvaluationButton.setForeground(Color.WHITE);
        submitEvaluationButton.addActionListener(e -> submitEvaluation());
        submitEvaluationButton.setEnabled(false);

        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 12, 12, 12);
        formPanel.add(submitEvaluationButton, gbc);

        panel.add(formPanel, BorderLayout.CENTER);

        return panel;
    }

    private void loadPresentationsForSession() {
        presentationsTableModel.setRowCount(0);
        int selectedRow = sessionsTable.getSelectedRow();

        if (selectedRow < 0) return;

        User currentUser = userService.getCurrentUser();
        if (!(currentUser instanceof Evaluator)) return;

        Evaluator evaluator = (Evaluator) currentUser;
        List<Session> sessions = sessionService.getSessionsForEvaluator(evaluator.getId());

        if (selectedRow >= sessions.size()) return;

        Session session = sessions.get(selectedRow);
        selectedSessionId = session.getId();

        List<Submission> submissions = sessionService.getSessionSubmissions(session.getId());
        for (Submission sub : submissions) {
            User student = DataStore.getInstance().getUser(sub.getStudentId());
            String studentName = student != null ? student.getName() : "Unknown";
            boolean evaluated = evaluationService.hasEvaluated(evaluator.getId(), sub.getId());
            String status = evaluated ? "Evaluated" : "Pending";

            presentationsTableModel.addRow(new Object[]{
                    sub.getResearchTitle(),
                    studentName,
                    sub.getPresentationType().getDisplayName(),
                    status
            });
        }
    }

    private void openEvaluationForm() {
        int selectedRow = presentationsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a presentation to evaluate.",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        User currentUser = userService.getCurrentUser();
        if (!(currentUser instanceof Evaluator)) return;

        Evaluator evaluator = (Evaluator) currentUser;
        Session session = sessionService.getSession(selectedSessionId);
        if (session == null) return;

        List<Submission> submissions = sessionService.getSessionSubmissions(session.getId());
        if (selectedRow >= submissions.size()) return;

        Submission submission = submissions.get(selectedRow);
        selectedSubmissionId = submission.getId();

        User student = DataStore.getInstance().getUser(submission.getStudentId());
        String studentName = student != null ? student.getName() : "Unknown";

        selectedPresentationLabel.setText("Evaluating: " + submission.getResearchTitle() + " by " + studentName);
        submitEvaluationButton.setEnabled(true);

        // Load existing evaluation if any
        Evaluation existing = evaluationService.getEvaluationByEvaluatorAndSubmission(evaluator.getId(), submission.getId());
        if (existing != null) {
            problemClaritySpinner.setValue(existing.getProblemClarityScore());
            methodologySpinner.setValue(existing.getMethodologyScore());
            resultsSpinner.setValue(existing.getResultsScore());
            presentationSpinner.setValue(existing.getPresentationScore());
            commentsArea.setText(existing.getComments() != null ? existing.getComments() : "");
        } else {
            problemClaritySpinner.setValue(5);
            methodologySpinner.setValue(5);
            resultsSpinner.setValue(5);
            presentationSpinner.setValue(5);
            commentsArea.setText("");
        }

        tabbedPane.setSelectedIndex(1);
    }

    private void submitEvaluation() {
        if (selectedSubmissionId == null || selectedSessionId == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select a presentation first.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        User currentUser = userService.getCurrentUser();
        if (!(currentUser instanceof Evaluator)) return;

        int problemClarity = (Integer) problemClaritySpinner.getValue();
        int methodology = (Integer) methodologySpinner.getValue();
        int results = (Integer) resultsSpinner.getValue();
        int presentation = (Integer) presentationSpinner.getValue();
        String comments = commentsArea.getText().trim();

        evaluationService.createEvaluation(
                currentUser.getId(),
                selectedSubmissionId,
                selectedSessionId,
                problemClarity,
                methodology,
                results,
                presentation,
                comments
        );

        JOptionPane.showMessageDialog(this,
                "Evaluation submitted successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);

        // Reset form
        selectedSubmissionId = null;
        selectedPresentationLabel.setText("No presentation selected");
        submitEvaluationButton.setEnabled(false);
        problemClaritySpinner.setValue(5);
        methodologySpinner.setValue(5);
        resultsSpinner.setValue(5);
        presentationSpinner.setValue(5);
        commentsArea.setText("");

        refreshData();
        tabbedPane.setSelectedIndex(0);
    }

    public void refreshData() {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null || !(currentUser instanceof Evaluator)) {
            return;
        }

        Evaluator evaluator = (Evaluator) currentUser;
        sessionsTableModel.setRowCount(0);
        presentationsTableModel.setRowCount(0);

        List<Session> sessions = sessionService.getSessionsForEvaluator(evaluator.getId());
        for (Session session : sessions) {
            int presentationCount = session.getAssignedSubmissionIds().size();
            sessionsTableModel.addRow(new Object[]{
                    session.getSessionName(),
                    session.getDate(),
                    session.getStartTime() + " - " + session.getEndTime(),
                    session.getVenue(),
                    session.getSessionType().getDisplayName(),
                    presentationCount
            });
        }

        if (!sessions.isEmpty()) {
            sessionsTable.setRowSelectionInterval(0, 0);
            loadPresentationsForSession();
        }
    }
}
