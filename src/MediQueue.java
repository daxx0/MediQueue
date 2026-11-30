import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.DateTimeException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class MediQueue extends JFrame {

    private final Color BLUE = new Color(35, 105, 190);
    private final Color DARK_BLUE = new Color(25, 65, 115);
    private final Color LIGHT_BLUE = new Color(235, 244, 255);
    private final Color BACKGROUND = new Color(247, 249, 252);
    private final Color TEXT = new Color(45, 55, 70);
    private final Color BORDER = new Color(225, 232, 240);
    private final Color GREEN = new Color(35, 155, 110);
    private final Color ORANGE = new Color(220, 145, 35);

    // Prototype password only. A real system should use secure authentication.
    private final String STAFF_PASSWORD = "BSIT2104";

    private CardLayout cardLayout;
    private JPanel mainPanel;

    private int nextTicketNumber = 1;
    private String currentTicketNumber;

    private JTextField firstName, middleName, lastName, contact, address;
    private JComboBox<String> sex, month, reason;
    private JComboBox<Integer> day, year;

    private JPanel questionListPanel;
    private JLabel assessmentTitle, safetyNotice;
    private JTextArea additionalDetails, reviewSummary;

    private JLabel ticketNumberLabel, ticketNameLabel;
    private JLabel ticketReasonLabel, ticketDateLabel;

    private JTable queueTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> tableSorter;
    private JTextField searchField;
    private JComboBox<String> statusFilter;
    private JLabel totalCountLabel, waitingCountLabel, completedCountLabel;

    // Queue data is stored only while the application is running.
    private final List<Object[]> queueRecords = new ArrayList<>();
    private final List<JCheckBox> symptomOptions = new ArrayList<>();

    public MediQueue() {
        setTitle("MediQueue | Patient Management System");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(BACKGROUND);

        mainPanel.add(createHomeScreen(), "HOME");
        mainPanel.add(createRegistrationScreen(), "REGISTRATION");
        mainPanel.add(createAssessmentScreen(), "ASSESSMENT");
        mainPanel.add(createReviewScreen(), "REVIEW");
        mainPanel.add(createTicketScreen(), "TICKET");
        mainPanel.add(createDashboardScreen(), "DASHBOARD");

        add(mainPanel);
        cardLayout.show(mainPanel, "HOME");
    }

    // HOME SCREEN

    private JPanel createHomeScreen() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(20, 35, 20, 35));

        JLabel logo = new JLabel("MediQueue");
        logo.setFont(new Font("Arial", Font.BOLD, 26));
        logo.setForeground(BLUE);

        JLabel status = new JLabel("PATIENT MANAGEMENT SYSTEM");
        status.setFont(new Font("Arial", Font.BOLD, 11));
        status.setForeground(new Color(110, 120, 135));

        header.add(logo, BorderLayout.WEST);
        header.add(status, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(BACKGROUND);

        ShadowPanel card = new ShadowPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(45, 55, 45, 55));

        JLabel icon = new JLabel("✚");
        icon.setFont(new Font("Arial", Font.BOLD, 55));
        icon.setForeground(BLUE);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel welcome = new JLabel("Welcome to MediQueue");
        welcome.setFont(new Font("Arial", Font.BOLD, 32));
        welcome.setForeground(DARK_BLUE);
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel description = new JLabel(
            "<html><div style='text-align:center;'>"
            + "A simpler way to manage patient registration<br>"
            + "and organize hospital queues.</div></html>"
        );
        description.setFont(new Font("Arial", Font.PLAIN, 15));
        description.setForeground(new Color(110, 120, 135));
        description.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton registerButton = createButton("Register Patient", true);
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerButton.addActionListener(e -> {
            resetRegistrationFields();
            cardLayout.show(mainPanel, "REGISTRATION");
        });

        JButton dashboardButton = createButton("Staff Dashboard", false);
        dashboardButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        dashboardButton.addActionListener(e -> requestStaffDashboardAccess());

        JButton infoButton = createButton("System Information", false);
        infoButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoButton.addActionListener(e -> showModernMessage(
            "System Information",
            "MediQueue\nPatient Registration and Queue Management System\n"
            + "Version: 1.1 Prototype\nDeveloped using Java Swing\n\n"
            + "This academic prototype stores queue records in memory only."
        ));

        card.add(icon);
        card.add(Box.createVerticalStrut(15));
        card.add(welcome);
        card.add(Box.createVerticalStrut(12));
        card.add(description);
        card.add(Box.createVerticalStrut(30));
        card.add(registerButton);
        card.add(Box.createVerticalStrut(12));
        card.add(dashboardButton);
        card.add(Box.createVerticalStrut(12));
        card.add(infoButton);

        content.add(card);
        panel.add(content, BorderLayout.CENTER);

        JLabel footer = new JLabel(
            "MediQueue © 2026 | Academic Project Prototype",
            SwingConstants.CENTER
        );
        footer.setFont(new Font("Arial", Font.PLAIN, 11));
        footer.setForeground(Color.GRAY);
        footer.setBorder(new EmptyBorder(15, 10, 20, 10));
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    // REGISTRATION SCREEN

    private JPanel createRegistrationScreen() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND);

        JLabel title = new JLabel("Patient Registration");
        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(DARK_BLUE);
        title.setBorder(new EmptyBorder(25, 35, 15, 35));
        panel.add(title, BorderLayout.NORTH);

        ShadowPanel form = new ShadowPanel();
        form.setLayout(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(25, 40, 25, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        firstName = new JTextField(15);
        middleName = new JTextField(15);
        lastName = new JTextField(15);
        contact = new JTextField(15);
        address = new JTextField(15);

        sex = new JComboBox<>(new String[]{
            "Select Sex", "Male", "Female", "Prefer not to say"
        });

        month = new JComboBox<>(new String[]{
            "Month", "January", "February", "March", "April",
            "May", "June", "July", "August", "September",
            "October", "November", "December"
        });

        day = new JComboBox<>();
        for (int i = 1; i <= 31; i++) day.addItem(i);
        day.setSelectedIndex(-1);

        year = new JComboBox<>();
        for (int i = LocalDate.now().getYear(); i >= 1900; i--) year.addItem(i);
        year.setSelectedIndex(-1);

        reason = new JComboBox<>(new String[]{
            "Select Reason for Visit", "Fever", "Headache", "Chest Pain",
            "Difficulty Breathing", "Abdominal Pain", "Cough and Cold",
            "Dizziness", "Injury or Accident", "Vomiting or Diarrhea", "Other"
        });

        int row = 0;
        addField(form, gbc, row++, "First Name", firstName);
        addField(form, gbc, row++, "Middle Name", middleName);
        addField(form, gbc, row++, "Last Name", lastName);

        JPanel birthDate = new JPanel(new GridLayout(1, 3, 8, 0));
        birthDate.setBackground(Color.WHITE);
        birthDate.add(month);
        birthDate.add(day);
        birthDate.add(year);
        addField(form, gbc, row++, "Date of Birth", birthDate);
        addField(form, gbc, row++, "Sex", sex);
        addField(form, gbc, row++, "Contact Number", contact);
        addField(form, gbc, row++, "Home Address", address);
        addField(form, gbc, row++, "Reason for Visit", reason);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttons.setBackground(BACKGROUND);

        JButton backButton = createButton("Back", false);
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "HOME"));

        JButton continueButton = createButton("Continue", true);
        continueButton.addActionListener(e -> continueRegistration());

        buttons.add(backButton);
        buttons.add(continueButton);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(BACKGROUND);
        center.setBorder(new EmptyBorder(0, 35, 20, 35));
        center.add(form, BorderLayout.CENTER);
        center.add(buttons, BorderLayout.SOUTH);
        panel.add(center, BorderLayout.CENTER);

        return panel;
    }

    private void continueRegistration() {
        if (firstName.getText().trim().isEmpty()
            || lastName.getText().trim().isEmpty()
            || month.getSelectedIndex() == 0
            || day.getSelectedItem() == null
            || year.getSelectedItem() == null
            || sex.getSelectedIndex() == 0
            || reason.getSelectedIndex() == 0) {

            showModernMessage(
                "Incomplete Information",
                "Please complete all required fields before continuing."
            );
            return;
        }

        if (!isValidBirthDate()) {
            showModernMessage(
                "Invalid Date of Birth",
                "Please select a valid calendar date. Check the month, day, and year."
            );
            return;
        }

        String phone = contact.getText().trim();
        if (!phone.isEmpty()
            && !Pattern.matches("[0-9+() -]{7,20}", phone)) {
            showModernMessage(
                "Invalid Contact Number",
                "Use only digits, spaces, parentheses, plus signs, or hyphens."
            );
            return;
        }

        updateAssessmentScreen();
        cardLayout.show(mainPanel, "ASSESSMENT");
    }

    private boolean isValidBirthDate() {
        try {
            int monthNumber = month.getSelectedIndex();
            int dayNumber = (Integer) day.getSelectedItem();
            int yearNumber = (Integer) year.getSelectedItem();
            LocalDate selectedDate = LocalDate.of(yearNumber, monthNumber, dayNumber);
            return !selectedDate.isAfter(LocalDate.now());
        } catch (DateTimeException | NullPointerException ex) {
            return false;
        }
    }

    // SYMPTOM ASSESSMENT SCREEN

    private JPanel createAssessmentScreen() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(25, 35, 25, 35));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(BACKGROUND);

        JLabel title = new JLabel("Symptom Assessment");
        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(DARK_BLUE);

        assessmentTitle = new JLabel("Questions for your selected complaint");
        assessmentTitle.setFont(new Font("Arial", Font.PLAIN, 14));
        assessmentTitle.setForeground(Color.GRAY);

        safetyNotice = new JLabel(" ");
        safetyNotice.setFont(new Font("Arial", Font.BOLD, 12));
        safetyNotice.setOpaque(true);
        safetyNotice.setBorder(new EmptyBorder(12, 12, 12, 12));

        header.add(title);
        header.add(Box.createVerticalStrut(8));
        header.add(assessmentTitle);
        header.add(Box.createVerticalStrut(15));
        header.add(safetyNotice);
        panel.add(header, BorderLayout.NORTH);

        questionListPanel = new JPanel();
        questionListPanel.setLayout(new BoxLayout(questionListPanel, BoxLayout.Y_AXIS));
        questionListPanel.setBackground(Color.WHITE);
        questionListPanel.setBorder(new EmptyBorder(20, 25, 20, 25));

        JScrollPane scrollPane = new JScrollPane(questionListPanel);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        additionalDetails = new JTextArea(3, 20);
        additionalDetails.setLineWrap(true);
        additionalDetails.setWrapStyleWord(true);
        additionalDetails.setFont(new Font("Arial", Font.PLAIN, 13));

        JPanel detailsPanel = new JPanel(new BorderLayout(5, 5));
        detailsPanel.setBackground(BACKGROUND);
        JLabel detailsLabel = new JLabel("Additional Information (Optional)");
        detailsLabel.setFont(new Font("Arial", Font.BOLD, 13));
        detailsPanel.add(detailsLabel, BorderLayout.NORTH);
        detailsPanel.add(new JScrollPane(additionalDetails), BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setBackground(BACKGROUND);
        center.add(scrollPane, BorderLayout.CENTER);
        center.add(detailsPanel, BorderLayout.SOUTH);
        panel.add(center, BorderLayout.CENTER);

        JButton backButton = createButton("Back", false);
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "REGISTRATION"));

        JButton reviewButton = createButton("Review Answers", true);
        reviewButton.addActionListener(e -> {
            updateReviewSummary();
            cardLayout.show(mainPanel, "REVIEW");
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setBackground(BACKGROUND);
        buttons.add(backButton);
        buttons.add(reviewButton);
        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }

    private void updateAssessmentScreen() {
        String complaint = (String) reason.getSelectedItem();
        assessmentTitle.setText("Questions for: " + complaint);

        questionListPanel.removeAll();
        symptomOptions.clear();
        additionalDetails.setText("");

        JLabel instruction = new JLabel(
            "Which of the following are you experiencing?"
        );
        instruction.setFont(new Font("Arial", Font.BOLD, 15));
        instruction.setForeground(DARK_BLUE);
        questionListPanel.add(instruction);
        questionListPanel.add(Box.createVerticalStrut(15));

        for (String question : getSymptomsForReason(complaint)) {
            JCheckBox checkbox = new JCheckBox(question);
            checkbox.setFont(new Font("Arial", Font.PLAIN, 14));
            checkbox.setBackground(Color.WHITE);
            checkbox.setFocusPainted(false);
            symptomOptions.add(checkbox);
            questionListPanel.add(checkbox);
            questionListPanel.add(Box.createVerticalStrut(12));
        }

        if (complaint.equals("Chest Pain")
            || complaint.equals("Difficulty Breathing")) {
            safetyNotice.setText(
                "IMPORTANT: Alert hospital staff immediately if you are "
                + "experiencing these symptoms. Do not wait to complete this questionnaire."
            );
            safetyNotice.setForeground(new Color(170, 55, 35));
            safetyNotice.setBackground(new Color(255, 235, 230));
        } else {
            safetyNotice.setText(
                "Please answer honestly. Your responses will be organized for staff review."
            );
            safetyNotice.setForeground(DARK_BLUE);
            safetyNotice.setBackground(LIGHT_BLUE);
        }

        questionListPanel.revalidate();
        questionListPanel.repaint();
    }

    private String[] getSymptomsForReason(String complaint) {
        switch (complaint) {
            case "Fever":
                return new String[]{
                    "Feeling hot or experiencing chills", "Body aches", "Headache",
                    "Feeling weak or tired", "Loss of appetite", "Skin rash"
                };
            case "Headache":
                return new String[]{
                    "Pain around the forehead", "Pain around the temples",
                    "Pain at the back of the head", "Sensitivity to light",
                    "Nausea", "Blurred vision"
                };
            case "Chest Pain":
                return new String[]{
                    "Tightness or pressure in the chest", "Sharp chest pain",
                    "Pain spreading to the arm, back, or jaw", "Sweating",
                    "Dizziness", "Nausea"
                };
            case "Difficulty Breathing":
                return new String[]{
                    "Shortness of breath", "Difficulty taking a deep breath",
                    "Wheezing", "Chest tightness", "Coughing",
                    "Difficulty breathing while resting"
                };
            case "Abdominal Pain":
                return new String[]{
                    "Pain in the upper abdomen", "Pain in the lower abdomen",
                    "Stomach cramps", "Bloating", "Nausea", "Loss of appetite"
                };
            case "Cough and Cold":
                return new String[]{
                    "Dry cough", "Cough with phlegm", "Runny nose",
                    "Sore throat", "Sneezing", "Nasal congestion"
                };
            case "Dizziness":
                return new String[]{
                    "Feeling lightheaded", "Feeling like the room is spinning",
                    "Loss of balance", "Blurred vision", "Nausea", "Feeling weak"
                };
            case "Injury or Accident":
                return new String[]{
                    "Pain in the injured area", "Swelling", "Bleeding",
                    "Bruising", "Difficulty moving the affected area", "Visible wound"
                };
            case "Vomiting or Diarrhea":
                return new String[]{
                    "Vomiting", "Loose or watery stools", "Abdominal cramps",
                    "Nausea", "Feeling weak", "Difficulty keeping fluids down"
                };
            default:
                return new String[]{
                    "Pain or discomfort", "Feeling weak or tired",
                    "Changes in appetite", "Other symptoms"
                };
        }
    }

    // STAFF REVIEW SCREEN

    private JPanel createReviewScreen() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(25, 35, 25, 35));

        JLabel title = new JLabel("Staff Review Summary");
        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(DARK_BLUE);

        JLabel subtitle = new JLabel(
            "Review the patient's information and submitted symptoms."
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(BACKGROUND);
        header.add(title);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);
        panel.add(header, BorderLayout.NORTH);

        reviewSummary = new JTextArea();
        reviewSummary.setFont(new Font("Arial", Font.PLAIN, 14));
        reviewSummary.setForeground(TEXT);
        reviewSummary.setBackground(Color.WHITE);
        reviewSummary.setEditable(false);
        reviewSummary.setLineWrap(true);
        reviewSummary.setWrapStyleWord(true);
        reviewSummary.setMargin(new Insets(25, 25, 25, 25));

        JScrollPane scrollPane = new JScrollPane(reviewSummary);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));
        panel.add(scrollPane, BorderLayout.CENTER);

        JButton backButton = createButton("Back to Assessment", false);
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "ASSESSMENT"));

        JButton confirmButton = createButton("Generate Queue Ticket", true);
        confirmButton.addActionListener(e -> generateQueueTicket());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setBackground(BACKGROUND);
        buttons.add(backButton);
        buttons.add(confirmButton);
        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }

    private void updateReviewSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("PATIENT INFORMATION\n");
        summary.append("========================================\n\n");

        summary.append("Full Name: ").append(getFullName()).append("\n");
        summary.append("Date of Birth: ")
            .append(month.getSelectedItem()).append(" ")
            .append(day.getSelectedItem()).append(", ")
            .append(year.getSelectedItem()).append("\n");
        summary.append("Sex: ").append(sex.getSelectedItem()).append("\n");
        summary.append("Contact Number: ")
            .append(contact.getText().trim().isEmpty()
                ? "Not provided" : contact.getText().trim()).append("\n");
        summary.append("Home Address: ")
            .append(address.getText().trim().isEmpty()
                ? "Not provided" : address.getText().trim()).append("\n");
        summary.append("Reason for Visit: ").append(reason.getSelectedItem()).append("\n\n");

        summary.append("SELECTED SYMPTOMS\n");
        summary.append("========================================\n\n");

        boolean hasSymptoms = false;
        for (JCheckBox option : symptomOptions) {
            if (option.isSelected()) {
                summary.append("- ").append(option.getText()).append("\n");
                hasSymptoms = true;
            }
        }
        if (!hasSymptoms) summary.append("No symptoms selected.\n");

        summary.append("\nADDITIONAL INFORMATION\n");
        summary.append("========================================\n\n");
        if (additionalDetails.getText().trim().isEmpty()) {
            summary.append("No additional information provided.\n");
        } else {
            summary.append(additionalDetails.getText().trim()).append("\n");
        }

        summary.append("\n----------------------------------------\n");
        summary.append("FOR STAFF REVIEW ONLY\n");
        summary.append("This summary is not a medical diagnosis ");
        summary.append("or an automated triage decision.");

        reviewSummary.setText(summary.toString());
        reviewSummary.setCaretPosition(0);
    }

    private String getFullName() {
        String fullName = firstName.getText().trim();
        if (!middleName.getText().trim().isEmpty()) {
            fullName += " " + middleName.getText().trim();
        }
        return fullName + " " + lastName.getText().trim();
    }

    // QUEUE TICKET SCREEN

    private JPanel createTicketScreen() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(25, 35, 25, 35));

        JLabel title = new JLabel("Queue Ticket Generated");
        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(DARK_BLUE);

        JLabel subtitle = new JLabel(
            "The patient's registration has been recorded for this session."
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(BACKGROUND);
        header.add(title);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);
        panel.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(BACKGROUND);

        ShadowPanel ticketCard = new ShadowPanel();
        ticketCard.setLayout(new BoxLayout(ticketCard, BoxLayout.Y_AXIS));
        ticketCard.setBackground(Color.WHITE);
        ticketCard.setBorder(new EmptyBorder(35, 65, 35, 65));

        JLabel brand = centeredLabel("MediQueue", 22, Font.BOLD, BLUE);
        JLabel ticketCaption = centeredLabel("YOUR QUEUE NUMBER", 12, Font.BOLD, Color.GRAY);
        ticketNumberLabel = centeredLabel("MQ-2026-001", 48, Font.BOLD, BLUE);
        ticketNameLabel = centeredLabel("Patient Name", 19, Font.BOLD, DARK_BLUE);
        ticketReasonLabel = centeredLabel("Reason for Visit", 14, Font.PLAIN, TEXT);
        ticketDateLabel = centeredLabel("Registration Date and Time", 12, Font.PLAIN, Color.GRAY);

        JSeparator separator = new JSeparator();
        separator.setMaximumSize(new Dimension(450, 1));

        JLabel note = new JLabel(
            "<html><div style='text-align:center;'>"
            + "Please keep this ticket for reference.<br>"
            + "Hospital staff will assist you with the next steps."
            + "</div></html>"
        );
        note.setFont(new Font("Arial", Font.PLAIN, 13));
        note.setForeground(TEXT);
        note.setAlignmentX(Component.CENTER_ALIGNMENT);

        ticketCard.add(brand);
        ticketCard.add(Box.createVerticalStrut(25));
        ticketCard.add(ticketCaption);
        ticketCard.add(Box.createVerticalStrut(8));
        ticketCard.add(ticketNumberLabel);
        ticketCard.add(Box.createVerticalStrut(20));
        ticketCard.add(separator);
        ticketCard.add(Box.createVerticalStrut(20));
        ticketCard.add(ticketNameLabel);
        ticketCard.add(Box.createVerticalStrut(8));
        ticketCard.add(ticketReasonLabel);
        ticketCard.add(Box.createVerticalStrut(8));
        ticketCard.add(ticketDateLabel);
        ticketCard.add(Box.createVerticalStrut(25));
        ticketCard.add(note);

        center.add(ticketCard);
        panel.add(center, BorderLayout.CENTER);

        JButton dashboardButton = createButton("View Staff Dashboard", false);
        dashboardButton.addActionListener(e -> requestStaffDashboardAccess());

        JButton newPatientButton = createButton("Register New Patient", true);
        newPatientButton.addActionListener(e -> {
            resetRegistrationFields();
            cardLayout.show(mainPanel, "REGISTRATION");
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setBackground(BACKGROUND);
        buttons.add(dashboardButton);
        buttons.add(newPatientButton);
        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }

    private JLabel centeredLabel(String text, int size, int style, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", style, size));
        label.setForeground(color);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private void generateQueueTicket() {
        String yearNow = String.valueOf(LocalDateTime.now().getYear());
        currentTicketNumber = "MQ-" + yearNow + "-"
            + String.format("%03d", nextTicketNumber++);

        String fullName = getFullName();
        String dateTime = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("MMMM dd, yyyy | hh:mm a")
        );

        ticketNumberLabel.setText(currentTicketNumber);
        ticketNameLabel.setText(fullName);
        ticketReasonLabel.setText("Reason for Visit: " + reason.getSelectedItem());
        ticketDateLabel.setText("Registered: " + dateTime);

        Object[] record = {
            currentTicketNumber, fullName, reason.getSelectedItem(), dateTime, "Waiting"
        };
        queueRecords.add(record);

        refreshDashboard();
        cardLayout.show(mainPanel, "TICKET");
    }

    // STAFF DASHBOARD

    private JPanel createDashboardScreen() {
        JPanel panel = new JPanel(new BorderLayout(15, 18));
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(25, 35, 25, 35));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BACKGROUND);

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setBackground(BACKGROUND);

        JLabel title = new JLabel("Staff Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(DARK_BLUE);

        JLabel subtitle = new JLabel("Monitor and manage the current patient queue.");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        heading.add(title);
        heading.add(Box.createVerticalStrut(8));
        heading.add(subtitle);

        JButton homeButton = createButton("Back to Home", false);
        homeButton.addActionListener(e -> cardLayout.show(mainPanel, "HOME"));
        header.add(heading, BorderLayout.WEST);
        header.add(homeButton, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        totalCountLabel = createCountLabel("0");
        waitingCountLabel = createCountLabel("0");
        completedCountLabel = createCountLabel("0");

        JPanel statistics = new JPanel(new GridLayout(1, 3, 15, 0));
        statistics.setBackground(BACKGROUND);
        statistics.add(createStatCard("TOTAL PATIENTS", totalCountLabel, BLUE));
        statistics.add(createStatCard("WAITING", waitingCountLabel, ORANGE));
        statistics.add(createStatCard("COMPLETED", completedCountLabel, GREEN));

        String[] columns = {
            "Queue Number", "Patient Name", "Reason for Visit",
            "Registration Time", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        queueTable = new JTable(tableModel);
        queueTable.setFont(new Font("Arial", Font.PLAIN, 12));
        queueTable.setForeground(TEXT);
        queueTable.setBackground(Color.WHITE);
        queueTable.setRowHeight(36);
        queueTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        queueTable.setShowVerticalLines(false);
        queueTable.setGridColor(BORDER);
        queueTable.setFillsViewportHeight(true);

        queueTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        queueTable.getTableHeader().setBackground(LIGHT_BLUE);
        queueTable.getTableHeader().setForeground(DARK_BLUE);
        queueTable.getTableHeader().setPreferredSize(new Dimension(100, 40));

        queueTable.getColumnModel().getColumn(0).setPreferredWidth(115);
        queueTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        queueTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        queueTable.getColumnModel().getColumn(3).setPreferredWidth(180);
        queueTable.getColumnModel().getColumn(4).setPreferredWidth(100);

        tableSorter = new TableRowSorter<>(tableModel);
        queueTable.setRowSorter(tableSorter);

        JScrollPane tableScroll = new JScrollPane(queueTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(BORDER));

        ShadowPanel tableCard = new ShadowPanel();
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(new EmptyBorder(18, 18, 18, 18));

        JLabel tableTitle = new JLabel("Patient Queue");
        tableTitle.setFont(new Font("Arial", Font.BOLD, 17));
        tableTitle.setForeground(DARK_BLUE);

        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setBackground(Color.WHITE);

        searchField = new JTextField();
        searchField.setFont(new Font("Arial", Font.PLAIN, 13));
        searchField.setToolTipText("Search queue number, patient name, or reason");
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            new EmptyBorder(9, 10, 9, 10)
        ));

        statusFilter = new JComboBox<>(new String[]{
            "All Patients", "Waiting", "Completed"
        });
        statusFilter.setFont(new Font("Arial", Font.PLAIN, 12));

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(statusFilter, BorderLayout.EAST);

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyDashboardFilters(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyDashboardFilters(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyDashboardFilters(); }
        });
        statusFilter.addActionListener(e -> applyDashboardFilters());

        JPanel tableHeader = new JPanel(new BorderLayout(0, 10));
        tableHeader.setBackground(Color.WHITE);
        tableHeader.add(tableTitle, BorderLayout.NORTH);
        tableHeader.add(searchPanel, BorderLayout.SOUTH);

        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(tableScroll, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 18));
        center.setBackground(BACKGROUND);
        center.add(statistics, BorderLayout.NORTH);
        center.add(tableCard, BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);

        JButton refreshButton = createButton("Refresh Queue", false);
        refreshButton.addActionListener(e -> refreshDashboard());

        JButton completeButton = createButton("Mark as Completed", true);
        completeButton.addActionListener(e -> markPatientCompleted());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setBackground(BACKGROUND);
        actions.add(refreshButton);
        actions.add(completeButton);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private void applyDashboardFilters() {
        if (tableSorter == null) return;

        List<RowFilter<Object, Object>> filters = new ArrayList<>();

        String search = searchField.getText().trim();
        if (!search.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(search)));
        }

        String selectedStatus = (String) statusFilter.getSelectedItem();
        if (selectedStatus != null && !selectedStatus.equals("All Patients")) {
            filters.add(RowFilter.regexFilter(
                "^" + Pattern.quote(selectedStatus) + "$", 4
            ));
        }

        if (filters.isEmpty()) {
            tableSorter.setRowFilter(null);
        } else {
            tableSorter.setRowFilter(RowFilter.andFilter(filters));
        }
    }

    private JPanel createStatCard(String title, JLabel count, Color accent) {
        ShadowPanel card = new ShadowPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(18, 15, 18, 15));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Arial", Font.BOLD, 11));
        heading.setForeground(Color.GRAY);
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        count.setForeground(accent);
        count.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(heading);
        card.add(Box.createVerticalStrut(8));
        card.add(count);
        return card;
    }

    private JLabel createCountLabel(String value) {
        JLabel label = new JLabel(value);
        label.setFont(new Font("Arial", Font.BOLD, 30));
        label.setForeground(DARK_BLUE);
        return label;
    }

    // STAFF AUTHENTICATION

    private void requestStaffDashboardAccess() {
        JPasswordField passwordField = new JPasswordField(15);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            new EmptyBorder(9, 10, 9, 10)
        ));

        JPanel passwordPanel = new JPanel(new BorderLayout(10, 12));
        passwordPanel.setBackground(Color.WHITE);
        passwordPanel.setBorder(new EmptyBorder(15, 10, 15, 10));

        JLabel message = new JLabel("Enter the staff password to continue.");
        message.setFont(new Font("Arial", Font.PLAIN, 13));
        message.setForeground(TEXT);
        passwordPanel.add(message, BorderLayout.NORTH);
        passwordPanel.add(passwordField, BorderLayout.CENTER);

        JDialog dialog = new JDialog(this, "Staff Authentication", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JButton loginButton = createButton("Log In", true);
        JButton cancelButton = createButton("Cancel", false);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(cancelButton);
        buttonPanel.add(loginButton);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(20, 22, 18, 22));
        content.add(passwordPanel, BorderLayout.CENTER);
        content.add(buttonPanel, BorderLayout.SOUTH);

        loginButton.addActionListener(e -> {
            char[] entered = passwordField.getPassword();
            boolean correct = new String(entered).equals(STAFF_PASSWORD);
            java.util.Arrays.fill(entered, ' ');
            passwordField.setText("");

            if (correct) {
                dialog.dispose();
                refreshDashboard();
                cardLayout.show(mainPanel, "DASHBOARD");
            } else {
                showModernMessage(
                    "Access Denied",
                    "Incorrect password. You cannot access the Staff Dashboard."
                );
                passwordField.requestFocusInWindow();
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());
        dialog.getRootPane().setDefaultButton(loginButton);
        dialog.setContentPane(content);
        dialog.setSize(410, 220);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void refreshDashboard() {
        if (tableModel == null) return;

        tableModel.setRowCount(0);
        int waiting = 0;
        int completed = 0;

        for (Object[] record : queueRecords) {
            tableModel.addRow(record);
            if ("Waiting".equals(record[4])) waiting++;
            if ("Completed".equals(record[4])) completed++;
        }

        totalCountLabel.setText(String.valueOf(queueRecords.size()));
        waitingCountLabel.setText(String.valueOf(waiting));
        completedCountLabel.setText(String.valueOf(completed));

        applyDashboardFilters();
    }

    private void markPatientCompleted() {
        int selectedViewRow = queueTable.getSelectedRow();

        if (selectedViewRow == -1) {
            showModernMessage(
                "No Patient Selected",
                "Please select a patient from the queue table first."
            );
            return;
        }

        // Convert the visible row to its original model row in case the table is sorted.
        int modelRow = queueTable.convertRowIndexToModel(selectedViewRow);
        Object[] selectedRecord = queueRecords.get(modelRow);

        if ("Completed".equals(selectedRecord[4])) {
            showModernMessage(
                "Already Completed",
                "This patient's queue status is already completed."
            );
            return;
        }

        selectedRecord[4] = "Completed";
        refreshDashboard();

        showModernMessage(
            "Status Updated",
            "Patient " + selectedRecord[0] + " has been marked as completed."
        );
    }

    // RESET FORM

    private void resetRegistrationFields() {
        firstName.setText("");
        middleName.setText("");
        lastName.setText("");
        contact.setText("");
        address.setText("");

        month.setSelectedIndex(0);
        day.setSelectedIndex(-1);
        year.setSelectedIndex(-1);
        sex.setSelectedIndex(0);
        reason.setSelectedIndex(0);

        if (additionalDetails != null) additionalDetails.setText("");
        symptomOptions.clear();
    }

    // MODERN MESSAGE DIALOG

    private void showModernMessage(String title, String message) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(430, 245);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Arial", Font.BOLD, 21));
        heading.setForeground(DARK_BLUE);

        JTextArea messageArea = new JTextArea(message);
        messageArea.setFont(new Font("Arial", Font.PLAIN, 14));
        messageArea.setForeground(TEXT);
        messageArea.setBackground(Color.WHITE);
        messageArea.setEditable(false);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setFocusable(false);

        JButton okButton = createButton("OK", true);
        okButton.setPreferredSize(new Dimension(110, 42));
        okButton.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(okButton);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(messageArea, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setContentPane(panel);
        dialog.getRootPane().setDefaultButton(okButton);
        dialog.setVisible(true);
    }

    // FORM FIELD HELPER

    private void addField(
        JPanel panel, GridBagConstraints gbc, int row,
        String label, JComponent field
    ) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.35;

        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font("Arial", Font.BOLD, 13));
        fieldLabel.setForeground(TEXT);
        panel.add(fieldLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        field.setFont(new Font("Arial", Font.PLAIN, 13));
        panel.add(field, gbc);
    }

    private JButton createButton(String text, boolean primary) {
        return new ModernButton(text, primary);
    }

    // CUSTOM SHADOW PANEL

    private class ShadowPanel extends JPanel {
        public ShadowPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int width = getWidth();
            int height = getHeight();

            g2.setColor(new Color(20, 40, 70, 10));
            g2.fillRoundRect(5, 8, width - 10, height - 13, 22, 22);

            g2.setColor(new Color(20, 40, 70, 8));
            g2.fillRoundRect(3, 5, width - 10, height - 13, 22, 22);

            g2.setColor(getBackground());
            g2.fillRoundRect(2, 2, width - 10, height - 13, 22, 22);

            g2.setColor(new Color(225, 232, 240));
            g2.drawRoundRect(2, 2, width - 10, height - 13, 22, 22);

            g2.dispose();
            super.paintComponent(graphics);
        }
    }

    // CUSTOM ROUNDED BUTTON

    private class ModernButton extends JButton {
        private final boolean primary;

        public ModernButton(String text, boolean primary) {
            super(text);
            this.primary = primary;

            setFont(new Font("Arial", Font.BOLD, 14));
            setForeground(primary ? Color.WHITE : BLUE);
            setBackground(primary ? BLUE : LIGHT_BLUE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(13, 28, 13, 28));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int width = getWidth();
            int height = getHeight();
            boolean hovered = getModel().isRollover();
            boolean pressed = getModel().isPressed();
            int shadowOffset = pressed ? 1 : 4;

            Color buttonColor;
            if (primary) {
                buttonColor = hovered ? new Color(25, 85, 165) : BLUE;
            } else {
                buttonColor = hovered ? new Color(218, 234, 253) : LIGHT_BLUE;
            }

            if (!pressed) {
                g2.setColor(new Color(20, 50, 90, 28));
                g2.fillRoundRect(
                    2, shadowOffset, width - 5,
                    height - shadowOffset - 1, 15, 15
                );
            }

            g2.setColor(buttonColor);
            g2.fillRoundRect(
                2, 0, width - 5, height - shadowOffset - 2, 15, 15
            );

            if (!primary) {
                g2.setColor(new Color(210, 225, 245));
                g2.drawRoundRect(
                    2, 0, width - 5, height - shadowOffset - 2, 15, 15
                );
            }

            g2.dispose();
            super.paintComponent(graphics);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MediQueue app = new MediQueue();
            app.setVisible(true);
        });
    }
}
