import com.formdev.flatlaf.FlatDarkLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.geom.Rectangle2D;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.Comparator;
import java.util.stream.Collectors;


public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FlatDarkLaf.setup();
            MainAppFrame frame = new MainAppFrame();
            frame.setVisible(true);
        });
    }
}

class Question implements Serializable {
    private static final long serialVersionUID = 1L;
    private String questionText;
    private String[] options;
    private int correctOptionIndex;

    public Question(String questionText, String[] options, int correctOptionIndex) {
        this.questionText = questionText;
        this.options = options;
        this.correctOptionIndex = correctOptionIndex;
    }

    public String getQuestionText() { return questionText; }
    public String[] getOptions() { return options; }
    public int getCorrectOptionIndex() { return correctOptionIndex; }
}

class Topic implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private boolean isCompleted;
    private ArrayList<Question> pyqQuestions;

    public Topic(String name) {
        this.name = name;
        this.isCompleted = false;
        this.pyqQuestions = new ArrayList<>();
    }

    public String getName() { return name; }
    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }
    public ArrayList<Question> getPyqQuestions() { return pyqQuestions; }
    public void addPyqQuestion(Question q) { pyqQuestions.add(q); }
}

class Subject implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private ArrayList<Topic> topics;

    public Subject(String name) {
        this.name = name;
        this.topics = new ArrayList<>();
    }

    public void addTopic(Topic topic) { topics.add(topic); }
    public String getName() { return name; }
    public ArrayList<Topic> getTopics() { return topics; }

    public double getCompletionPercentage() {
        if (topics.isEmpty()) return 0.0;
        long completedCount = topics.stream().filter(Topic::isCompleted).count();
        return ((double) completedCount / topics.size()) * 100.0;
    }
}

class ScheduleEntry implements Serializable {
    private static final long serialVersionUID = 1L;
    private String subjectName;
    private String topicName;
    private Date date;
    private long durationInSeconds;

    public ScheduleEntry(String subjectName, String topicName, Date date, long durationInSeconds) {
        this.subjectName = subjectName;
        this.topicName = topicName;
        this.date = date;
        this.durationInSeconds = durationInSeconds;
    }

    public String getSubjectName() { return subjectName; }
    public String getTopicName() { return topicName; }
    public Date getDate() { return date; }
    public long getDurationInSeconds() { return durationInSeconds; }

    public String getFormattedDuration() {
        long hours = durationInSeconds / 3600;
        long minutes = (durationInSeconds % 3600) / 60;
        long seconds = durationInSeconds % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }
}

class ScheduledSession implements Serializable {
    private static final long serialVersionUID = 2L;
    private String subjectName;
    private String topicName;
    private Date scheduledDate;

    public ScheduledSession(String subjectName, String topicName, Date scheduledDate) {
        this.subjectName = subjectName;
        this.topicName = topicName;
        this.scheduledDate = scheduledDate;
    }

    public String getSubjectName() { return subjectName; }
    public String getTopicName() { return topicName; }
    public Date getScheduledDate() { return scheduledDate; }
}

class RoutineEntry implements Serializable {
    private static final long serialVersionUID = 3L;
    private Date time;
    private String task;
    private transient boolean notificationShown;

    public RoutineEntry(Date time, String task) {
        this.time = time;
        this.task = task;
        this.notificationShown = false;
    }

    public Date getTime() { return time; }
    public String getTask() { return task; }
    public boolean isNotificationShown() { return notificationShown; }
    public void setNotificationShown(boolean shown) { this.notificationShown = shown; }
    public void setTime(Date time) { this.time = time; }
    public void setTask(String task) { this.task = task; }
}

class DataManager {
    private static Map<String, Subject> subjects = new LinkedHashMap<>();
    private static ArrayList<ScheduleEntry> scheduleEntries = new ArrayList<>();
    private static ArrayList<ScheduledSession> scheduledSessions = new ArrayList<>();
    private static ArrayList<RoutineEntry> dailyRoutine = new ArrayList<>();
    private static ArrayList<RoutineEntry> defaultRoutine = new ArrayList<>();
    private static Date examDate;
    private static final String DATA_FILE = System.getProperty("user.home") + File.separator + "gate_prep_data.ser";

    static {
        loadData();
        if (subjects.isEmpty()) {
            initializeData();
        }
    }

    private static void initializeData() {
        String[] coaTopics = {"Machine instructions and addressing modes", "ALU, data-path and control unit", "Instruction pipelining", "Memory hierarchy: cache, main memory", "I/O interface (interrupt and DMA)"};
        addInitialSubject("Computer Organization & Architecture", coaTopics);
        String[] dsTopics = {"Arrays & Matrices", "Linked Lists", "Stacks & Queues", "Trees, BST, AVL Trees", "Heaps", "Graphs", "Hashing"};
        addInitialSubject("Data Structures", dsTopics);
    }

    private static void addInitialSubject(String subjectName, String[] topicNames) {
        Subject subject = new Subject(subjectName);
        for (String topicName : topicNames) {
            subject.addTopic(new Topic(topicName));
        }
        subjects.put(subjectName, subject);
    }

    public static Map<String, Subject> getSubjects() { return subjects; }
    public static ArrayList<ScheduleEntry> getScheduleEntries() { return scheduleEntries; }
    public static ArrayList<ScheduledSession> getScheduledSessions() { return scheduledSessions; }
    public static ArrayList<RoutineEntry> getDailyRoutine() { return dailyRoutine; }
    public static ArrayList<RoutineEntry> getDefaultRoutine() { return defaultRoutine; }
    public static Date getExamDate() { return examDate; }
    public static void setExamDate(Date date) { examDate = date; }

    public static void addScheduleEntry(ScheduleEntry entry) { scheduleEntries.add(entry); }
    public static void addScheduledSession(ScheduledSession session) { scheduledSessions.add(session); }
    public static void addRoutineEntry(RoutineEntry entry) { dailyRoutine.add(entry); }
    public static void setDailyRoutine(ArrayList<RoutineEntry> routine) { dailyRoutine = routine; }
    public static void setDefaultRoutine(ArrayList<RoutineEntry> routine) { defaultRoutine = routine; }

    public static void addSubject(String name) {
        if (name != null && !name.trim().isEmpty() && !subjects.containsKey(name)) {
            subjects.put(name, new Subject(name));
        }
    }

    public static void addTopic(String subjectName, String topicName) {
        if (topicName != null && !topicName.trim().isEmpty()) {
            Subject subject = subjects.get(subjectName);
            if (subject != null) {
                subject.addTopic(new Topic(topicName));
            }
        }
    }

    public static void addQuestionToTopic(String subjectName, String topicName, Question question) {
        Subject subject = subjects.get(subjectName);
        if (subject != null) {
            subject.getTopics().stream()
                    .filter(t -> t.getName().equals(topicName))
                    .findFirst()
                    .ifPresent(topic -> topic.addPyqQuestion(question));
        }
    }

    public static void deleteSubject(String subjectName) { subjects.remove(subjectName); }
    public static void deleteScheduleEntry(ScheduleEntry entry) { scheduleEntries.remove(entry); }
    public static void deleteScheduledSession(ScheduledSession session) { scheduledSessions.remove(session); }
    public static void deleteRoutineEntry(RoutineEntry entry) { dailyRoutine.remove(entry); }

    public static double getOverallCompletionPercentage() {
        int totalTopics = 0;
        int completedTopics = 0;
        for (Subject subject : subjects.values()) {
            totalTopics += subject.getTopics().size();
            completedTopics += subject.getTopics().stream().filter(Topic::isCompleted).count();
        }
        if (totalTopics == 0) return 0.0;
        return ((double) completedTopics / totalTopics) * 100.0;
    }

    public static void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(subjects);
            oos.writeObject(scheduleEntries);
            oos.writeObject(scheduledSessions);
            oos.writeObject(examDate);
            oos.writeObject(dailyRoutine);
            oos.writeObject(defaultRoutine);
        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static void loadData() {
        File dataFile = new File(DATA_FILE);
        if (dataFile.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(dataFile))) {
                subjects = (Map<String, Subject>) ois.readObject();
                scheduleEntries = (ArrayList<ScheduleEntry>) ois.readObject();
                scheduledSessions = (ArrayList<ScheduledSession>) ois.readObject();
                examDate = (Date) ois.readObject();
                dailyRoutine = (ArrayList<RoutineEntry>) ois.readObject();
                defaultRoutine = (ArrayList<RoutineEntry>) ois.readObject();
            } catch (Exception e) {
                System.err.println("Error loading data or old data file found: " + e.getMessage());
                if (subjects == null) subjects = new LinkedHashMap<>();
                if (scheduleEntries == null) scheduleEntries = new ArrayList<>();
                if (scheduledSessions == null) scheduledSessions = new ArrayList<>();
                if (dailyRoutine == null) dailyRoutine = new ArrayList<>();
                if (defaultRoutine == null) defaultRoutine = new ArrayList<>();
            }
        } else {
            System.out.println("Data file not found. Starting with a fresh slate.");
        }
    }
}

class MainAppFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainContentPanel;
    private DashboardPanel dashboardPanel;
    private PYQPanel pyqPanel;
    private SchedulePanel schedulePanel;
    private SchedulerPanel schedulerPanel;
    private AnalyticsPanel analyticsPanel;
    private ProgressPanel progressPanel;
    private ExamSettingsPanel examSettingsPanel;
    private RoutinePanel routinePanel;
    private JTabbedPane tabbedPane;
    private CalculatorDialog calculatorDialog;
    private StopwatchDialog stopwatchDialog;
    private Timer notificationTimer;

    public MainAppFrame() {
        setTitle("GATE CSE Preparation Dashboard by Kunal Kumar");
        setSize(1200, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout());

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.CENTER));
        topBar.setBackground(new Color(50, 50, 50));
        JButton calculatorButton = new JButton("Calculator");
        calculatorButton.addActionListener(e -> {
            if (calculatorDialog == null) {
                calculatorDialog = new CalculatorDialog(this);
            }
            calculatorDialog.setVisible(true);
        });
        JButton stopwatchButton = new JButton("Stopwatch");
        stopwatchButton.addActionListener(e -> {
            if (stopwatchDialog == null) {
                stopwatchDialog = new StopwatchDialog(this);
            }
            stopwatchDialog.setVisible(true);
        });

        topBar.add(calculatorButton);
        topBar.add(stopwatchButton);
        rootPanel.add(topBar, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);

        tabbedPane = new JTabbedPane();
        dashboardPanel = new DashboardPanel(this);
        pyqPanel = new PYQPanel(this);
        schedulePanel = new SchedulePanel(this);
        schedulerPanel = new SchedulerPanel(this);
        analyticsPanel = new AnalyticsPanel(this);
        progressPanel = new ProgressPanel();
        examSettingsPanel = new ExamSettingsPanel(this);
        routinePanel = new RoutinePanel(this);

        tabbedPane.addTab("Dashboard", dashboardPanel);
        tabbedPane.addTab("Daily Routine", routinePanel);
        tabbedPane.addTab("Exam Settings", examSettingsPanel);
        tabbedPane.addTab("Scheduler", schedulerPanel);
        tabbedPane.addTab("Session Log", schedulePanel);
        tabbedPane.addTab("Analytics", analyticsPanel);
        tabbedPane.addTab("Overall Progress", progressPanel);
        tabbedPane.addTab("Previous Year Questions", pyqPanel);

        mainContentPanel.add(tabbedPane, "TABS");
        rootPanel.add(mainContentPanel, BorderLayout.CENTER);

        add(rootPanel);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                DataManager.saveData();
            }
        });

        startNotificationTimer();
    }

    private void startNotificationTimer() {
        notificationTimer = new Timer(60000, e -> checkRoutineNotifications()); // Check every minute
        notificationTimer.start();
    }

    private void checkRoutineNotifications() {
        Calendar now = Calendar.getInstance();
        int currentHour = now.get(Calendar.HOUR_OF_DAY);
        int currentMinute = now.get(Calendar.MINUTE);

        for (RoutineEntry entry : DataManager.getDailyRoutine()) {
            if (!entry.isNotificationShown()) {
                Calendar entryTime = Calendar.getInstance();
                entryTime.setTime(entry.getTime());
                int entryHour = entryTime.get(Calendar.HOUR_OF_DAY);
                int entryMinute = entryTime.get(Calendar.MINUTE);

                if (currentHour == entryHour && currentMinute == entryMinute) {
                    JOptionPane.showMessageDialog(this, "Reminder: It's time for your task!\n\n" + entry.getTask(), "Daily Routine Reminder", JOptionPane.INFORMATION_MESSAGE);
                    entry.setNotificationShown(true);
                }
            }
        }
    }

    public StopwatchDialog getStopwatch() {
        if (stopwatchDialog == null) {
            stopwatchDialog = new StopwatchDialog(this);
        }
        return stopwatchDialog;
    }

    public void refreshAllTabs() {
        dashboardPanel.refreshDashboardView();
        pyqPanel.refreshSubjects();
        schedulePanel.refreshData();
        schedulerPanel.refreshData();
        analyticsPanel.refreshData();
        progressPanel.updateProgress();
        examSettingsPanel.refreshData();
        routinePanel.refreshData();
    }

    public void showQuiz(String subject) {
        QuizPanel quizPanel = new QuizPanel(subject, this);
        mainContentPanel.add(quizPanel, "QUIZ");
        cardLayout.show(mainContentPanel, "QUIZ");
    }

    public void showScore(int score, int total) {
        ScorePanel scorePanel = new ScorePanel(score, total, this);
        mainContentPanel.add(scorePanel, "SCORE");
        cardLayout.show(mainContentPanel, "SCORE");
    }

    public void showTabs() {
        refreshAllTabs();
        cardLayout.show(mainContentPanel, "TABS");
    }
}

class DashboardPanel extends JPanel {
    private MainAppFrame parentFrame;
    private JProgressBar overallProgressBar;
    private JPanel subjectsListPanel;
    private JLabel countdownLabel;
    private Timer countdownTimer;

    public DashboardPanel(MainAppFrame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(new Color(43, 43, 43));

        JPanel headerPanel = createHeader();
        add(headerPanel, BorderLayout.NORTH);

        subjectsListPanel = new JPanel();
        subjectsListPanel.setLayout(new BoxLayout(subjectsListPanel, BoxLayout.Y_AXIS));
        subjectsListPanel.setBackground(new Color(43, 43, 43));
        JScrollPane scrollPane = new JScrollPane(subjectsListPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        JPanel footerPanel = createFooter();
        add(footerPanel, BorderLayout.SOUTH);

        startCountdownTimer();
        refreshDashboardView();
    }

    private JPanel createHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel titleLabel = new JLabel("My Preparation Dashboard");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setBorder(new EmptyBorder(10, 10, 20, 10));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JPanel overallProgressPanel = new JPanel();
        overallProgressPanel.setOpaque(false);
        overallProgressPanel.setLayout(new BoxLayout(overallProgressPanel, BoxLayout.X_AXIS));
        overallProgressPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel progressLabel = new JLabel("Overall Progress: ");
        progressLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        overallProgressBar = new JProgressBar(0, 100);
        overallProgressBar.setStringPainted(true);
        overallProgressBar.setPreferredSize(new Dimension(200, 25));
        overallProgressPanel.add(progressLabel);
        overallProgressPanel.add(Box.createHorizontalStrut(10));
        overallProgressPanel.add(overallProgressBar);
        headerPanel.add(overallProgressPanel, BorderLayout.EAST);
        return headerPanel;
    }

    private JPanel createFooter() {
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setOpaque(false);
        footerPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        JLabel nameLabel = new JLabel("Created by Kunal Kumar");
        nameLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        footerPanel.add(nameLabel, BorderLayout.WEST);

        countdownLabel = new JLabel("Set exam date in settings...");
        countdownLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        countdownLabel.setHorizontalAlignment(SwingConstants.CENTER);
        footerPanel.add(countdownLabel, BorderLayout.CENTER);

        JButton addSubjectButton = new JButton("Add New Subject");
        addSubjectButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addSubjectButton.addActionListener(e -> {
            String subjectName = JOptionPane.showInputDialog(parentFrame, "Enter the name of the new subject:", "Add Subject", JOptionPane.PLAIN_MESSAGE);
            if (subjectName != null && !subjectName.trim().isEmpty()) {
                DataManager.addSubject(subjectName.trim());
                DataManager.saveData();
                parentFrame.refreshAllTabs();
            }
        });
        footerPanel.add(addSubjectButton, BorderLayout.EAST);
        return footerPanel;
    }

    private void startCountdownTimer() {
        countdownTimer = new Timer(1000, e -> updateCountdown());
        countdownTimer.start();
    }

    private void updateCountdown() {
        Date examDate = DataManager.getExamDate();
        if (examDate == null) {
            countdownLabel.setText("Please set exam date in Exam Settings tab");
            return;
        }

        long diff = examDate.getTime() - new Date().getTime();
        if (diff < 0) {
            countdownLabel.setText("The exam date has passed!");
            return;
        }

        long days = diff / (24 * 60 * 60 * 1000);
        diff %= (24 * 60 * 60 * 1000);
        long hours = diff / (60 * 60 * 1000);
        diff %= (60 * 60 * 1000);
        long minutes = diff / (60 * 1000);
        diff %= (60 * 1000);
        long seconds = diff / 1000;

        countdownLabel.setText(String.format("Time Left for Exam: %d Days : %02d:%02d:%02d", days, hours, minutes, seconds));
    }

    public void refreshDashboardView() {
        subjectsListPanel.removeAll();
        Map<String, Subject> subjects = DataManager.getSubjects();
        for (Subject subject : subjects.values()) {
            subjectsListPanel.add(new SubjectPanel(subject, this, parentFrame));
            subjectsListPanel.add(Box.createVerticalStrut(10));
        }
        updateProgress();
        updateCountdown();
        revalidate();
        repaint();
    }

    public void updateProgress() {
        double overallPercentage = DataManager.getOverallCompletionPercentage();
        overallProgressBar.setValue((int) overallPercentage);
        overallProgressBar.setString(String.format("%.1f%%", overallPercentage));
        for (Component comp : subjectsListPanel.getComponents()) {
            if (comp instanceof SubjectPanel) {
                ((SubjectPanel) comp).updateProgress();
            }
        }
    }
}

class SubjectPanel extends RoundedPanel {
    private Subject subject;
    private DashboardPanel dashboard;
    private MainAppFrame parentFrame;
    private JProgressBar subjectProgressBar;
    private JPanel topicsPanel;

    public SubjectPanel(Subject subject, DashboardPanel dashboard, MainAppFrame parentFrame) {
        this.subject = subject;
        this.dashboard = dashboard;
        this.parentFrame = parentFrame;

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel subjectNameLabel = new JLabel(subject.getName());
        subjectNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.add(subjectNameLabel, BorderLayout.WEST);
        subjectProgressBar = new JProgressBar(0, 100);
        subjectProgressBar.setStringPainted(true);
        subjectProgressBar.setPreferredSize(new Dimension(120, 22));
        header.add(subjectProgressBar, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        topicsPanel = new JPanel(new GridLayout(0, 2, 20, 8));
        topicsPanel.setOpaque(false);
        topicsPanel.setBorder(new EmptyBorder(15, 0, 15, 0));
        add(topicsPanel, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        JButton deleteButton = new JButton("Delete");
        styleFooterButton(deleteButton, new Color(255, 69, 58));
        deleteButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(parentFrame, "Are you sure you want to delete '" + subject.getName() + "'?", "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                DataManager.deleteSubject(subject.getName());
                DataManager.saveData();
                parentFrame.refreshAllTabs();
            }
        });
        JButton addTopicButton = new JButton("Add Topic");
        styleFooterButton(addTopicButton, new Color(10, 132, 255));
        addTopicButton.addActionListener(e -> {
            String topicName = JOptionPane.showInputDialog(parentFrame, "Enter topic for " + subject.getName() + ":", "Add Topic", JOptionPane.PLAIN_MESSAGE);
            if (topicName != null && !topicName.trim().isEmpty()) {
                DataManager.addTopic(subject.getName(), topicName.trim());
                DataManager.saveData();
                refreshTopics();
                dashboard.updateProgress();
            }
        });
        JButton startQuizButton = new JButton("Take Quiz");
        startQuizButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        startQuizButton.setBackground(new Color(76, 217, 100));
        startQuizButton.setForeground(Color.WHITE);
        startQuizButton.addActionListener(e -> parentFrame.showQuiz(subject.getName()));
        footer.add(deleteButton);
        footer.add(addTopicButton);
        footer.add(startQuizButton);
        add(footer, BorderLayout.SOUTH);

        refreshTopics();
        updateProgress();
    }

    private void styleFooterButton(JButton button, Color color) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
    }

    private void refreshTopics() {
        topicsPanel.removeAll();
        for (Topic topic : subject.getTopics()) {
            JCheckBox topicCheckBox = new JCheckBox(topic.getName());
            topicCheckBox.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            topicCheckBox.setOpaque(false);
            topicCheckBox.setSelected(topic.isCompleted());
            topicCheckBox.addActionListener(e -> {
                topic.setCompleted(topicCheckBox.isSelected());
                dashboard.updateProgress();
                DataManager.saveData();
            });
            topicsPanel.add(topicCheckBox);
        }
        topicsPanel.revalidate();
        topicsPanel.repaint();
    }

    public void updateProgress() {
        double percentage = subject.getCompletionPercentage();
        subjectProgressBar.setValue((int) percentage);
        subjectProgressBar.setString(String.format("%.1f%%", percentage));
    }
}

class PYQPanel extends JPanel {
    private MainAppFrame parentFrame;
    private JList<String> subjectList;
    private DefaultListModel<String> subjectListModel;
    private JPanel contentPanel;

    public PYQPanel(MainAppFrame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new BorderLayout());

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(250);

        subjectListModel = new DefaultListModel<>();
        subjectList = new JList<>(subjectListModel);
        subjectList.setFont(new Font("Segoe UI", Font.BOLD, 16));
        subjectList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        subjectList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateContent();
            }
        });
        JScrollPane subjectScrollPane = new JScrollPane(subjectList);
        splitPane.setLeftComponent(subjectScrollPane);

        contentPanel = new JPanel();
        contentPanel.setBackground(new Color(43, 43, 43));
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        JScrollPane contentScrollPane = new JScrollPane(contentPanel);
        contentScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        splitPane.setRightComponent(contentScrollPane);

        add(splitPane, BorderLayout.CENTER);
        refreshSubjects();
    }

    public void refreshSubjects() {
        subjectListModel.clear();
        DataManager.getSubjects().keySet().forEach(subjectListModel::addElement);
        if (!subjectListModel.isEmpty()) {
            subjectList.setSelectedIndex(0);
        }
        updateContent();
    }

    private void updateContent() {
        contentPanel.removeAll();
        String selectedSubjectName = subjectList.getSelectedValue();
        if (selectedSubjectName == null) {
            contentPanel.revalidate();
            contentPanel.repaint();
            return;
        }

        Subject subject = DataManager.getSubjects().get(selectedSubjectName);
        if (subject != null) {
            for (Topic topic : subject.getTopics()) {
                contentPanel.add(new PYQTopicPanel(subject, topic, this));
                contentPanel.add(Box.createVerticalStrut(10));
            }
        }
        contentPanel.revalidate();
        contentPanel.repaint();
    }
}

class PYQTopicPanel extends RoundedPanel {
    private Subject subject;
    private Topic topic;
    private JPanel questionsContainer;

    public PYQTopicPanel(Subject subject, Topic topic, PYQPanel parentPanel) {
        this.subject = subject;
        this.topic = topic;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(10, 15, 10, 15));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel topicLabel = new JLabel(topic.getName());
        topicLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        header.add(topicLabel, BorderLayout.WEST);

        JButton addQuestionButton = new JButton("Add Question");
        addQuestionButton.addActionListener(e -> {
            AddQuestionDialog dialog = new AddQuestionDialog((JFrame) SwingUtilities.getWindowAncestor(this));
            dialog.setVisible(true);
            if (dialog.getQuestion() != null) {
                DataManager.addQuestionToTopic(subject.getName(), topic.getName(), dialog.getQuestion());
                DataManager.saveData();
                refreshQuestions();
            }
        });
        header.add(addQuestionButton, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        questionsContainer = new JPanel();
        questionsContainer.setLayout(new BoxLayout(questionsContainer, BoxLayout.Y_AXIS));
        questionsContainer.setOpaque(false);
        add(questionsContainer, BorderLayout.CENTER);

        refreshQuestions();
    }

    private void refreshQuestions() {
        questionsContainer.removeAll();
        ArrayList<Question> questions = topic.getPyqQuestions();
        if (questions.isEmpty()) {
            JLabel noQuestionsLabel = new JLabel("No questions added for this topic yet.");
            noQuestionsLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            noQuestionsLabel.setBorder(new EmptyBorder(10, 5, 10, 5));
            questionsContainer.add(noQuestionsLabel);
        } else {
            for (int i = 0; i < questions.size(); i++) {
                questionsContainer.add(new QuestionDisplayPanel(questions.get(i), i + 1));
                questionsContainer.add(Box.createVerticalStrut(5));
            }
        }
        revalidate();
        repaint();
    }
}

class AddQuestionDialog extends JDialog {
    private JTextArea questionText;
    private JTextField[] optionFields = new JTextField[4];
    private JComboBox<String> correctOptionBox;
    private Question question = null;

    public AddQuestionDialog(JFrame parent) {
        super(parent, "Add New Question", true);
        setSize(500, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));
        getRootPane().setBorder(new EmptyBorder(10, 10, 10, 10));

        questionText = new JTextArea(5, 40);
        questionText.setLineWrap(true);
        questionText.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(questionText);
        add(new JLabel("Question:"), BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        JPanel optionsPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        for (int i = 0; i < 4; i++) {
            optionsPanel.add(new JLabel("Option " + (char)('A' + i) + ":"));
            optionFields[i] = new JTextField(20);
            optionsPanel.add(optionFields[i]);
        }
        optionsPanel.add(new JLabel("Correct Answer:"));
        correctOptionBox = new JComboBox<>(new String[]{"A", "B", "C", "D"});
        optionsPanel.add(correctOptionBox);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> {
            String qText = questionText.getText();
            String[] options = new String[4];
            for (int i = 0; i < 4; i++) {
                options[i] = optionFields[i].getText();
            }
            int correctIndex = correctOptionBox.getSelectedIndex();
            if (qText.trim().isEmpty() || options[0].trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Question and at least one option cannot be empty.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            question = new Question(qText, options, correctIndex);
            dispose();
        });
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(optionsPanel, BorderLayout.CENTER);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(southPanel, BorderLayout.SOUTH);
    }

    public Question getQuestion() {
        return question;
    }
}

class QuestionDisplayPanel extends JPanel {
    public QuestionDisplayPanel(Question q, int index) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
        setBorder(new EmptyBorder(5, 5, 5, 5));

        JLabel qLabel = new JLabel("<html><body style='width: 400px;'><b>Q" + index + ": </b>" + q.getQuestionText() + "</body></html>");
        qLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        add(qLabel);

        String[] options = q.getOptions();
        for (int i = 0; i < options.length; i++) {
            JLabel optLabel = new JLabel(((char)('A' + i)) + ") " + options[i]);
            if (i == q.getCorrectOptionIndex()) {
                optLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
                optLabel.setForeground(new Color(100, 221, 125));
            } else {
                optLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            }
            add(optLabel);
        }
    }
}

class QuestionBank {
    private static final Map<String, ArrayList<Question>> subjectQuestions = new LinkedHashMap<>();

    static {
        ArrayList<Question> dataStructures = new ArrayList<>();
        dataStructures.add(new Question("What is the time complexity of searching for an element in a balanced binary search tree?", new String[]{"O(n)", "O(log n)", "O(n log n)", "O(1)"}, 1));
        dataStructures.add(new Question("Which of the following is not a stable sorting algorithm?", new String[]{"Bubble Sort", "Merge Sort", "Quick Sort", "Insertion Sort"}, 2));
        subjectQuestions.put("Data Structures", dataStructures);

        ArrayList<Question> algorithms = new ArrayList<>();
        algorithms.add(new Question("Dijkstra's algorithm is used to solve:", new String[]{"All pairs shortest path problem", "Single source shortest path problem", "Network flow problem", "Sorting problem"}, 1));
        algorithms.add(new Question("The worst-case time complexity of Merge Sort is:", new String[]{"O(n^2)", "O(n log n)", "O(n)", "O(log n)"}, 1));
        subjectQuestions.put("Algorithms", algorithms);

        ArrayList<Question> operatingSystems = new ArrayList<>();
        operatingSystems.add(new Question("What is a semaphore?", new String[]{"A hardware device", "A system call", "A synchronization tool", "A file system"}, 2));
        operatingSystems.add(new Question("The 'Belady's Anomaly' is associated with which page replacement algorithm?", new String[]{"FIFO", "LRU", "Optimal", "LFU"}, 0));
        subjectQuestions.put("Operating Systems", operatingSystems);
    }

    public static ArrayList<Question> getQuestions(String subject) {
        ArrayList<Question> practiceQuestions = subjectQuestions.getOrDefault(subject, new ArrayList<>());
        ArrayList<Question> allQuestions = new ArrayList<>(practiceQuestions);

        Subject subjectData = DataManager.getSubjects().get(subject);
        if (subjectData != null) {
            for (Topic topic : subjectData.getTopics()) {
                allQuestions.addAll(topic.getPyqQuestions());
            }
        }

        Collections.shuffle(allQuestions);
        return allQuestions;
    }
}

class QuizPanel extends JPanel {
    private MainAppFrame parentFrame;
    private ArrayList<Question> questions;
    private int currentQuestionIndex = 0;
    private int score = 0;
    private int[] userAnswers;
    private JLabel questionLabel;
    private JRadioButton[] optionButtons;
    private ButtonGroup optionsGroup;
    private JLabel timerLabel;
    private Timer timer;
    private int timeLeft = 600;

    public QuizPanel(String subject, MainAppFrame parentFrame) {
        this.parentFrame = parentFrame;
        this.questions = QuestionBank.getQuestions(subject);
        if (this.questions.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "No quiz questions available for this subject yet.", "Quiz Not Found", JOptionPane.INFORMATION_MESSAGE);
            parentFrame.showTabs();
            return;
        }
        this.userAnswers = new int[questions.size()];
        for(int i=0; i<userAnswers.length; i++) userAnswers[i] = -1;

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Quiz: " + subject);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        timerLabel = new JLabel("Time Left: 10:00");
        timerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        topPanel.add(title, BorderLayout.WEST);
        topPanel.add(timerLabel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        questionLabel = new JLabel("Question text.");
        questionLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        centerPanel.add(questionLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        optionsGroup = new ButtonGroup();
        optionButtons = new JRadioButton[4];
        for (int i = 0; i < 4; i++) {
            optionButtons[i] = new JRadioButton();
            optionButtons[i].setFont(new Font("Segoe UI", Font.PLAIN, 16));
            optionsGroup.add(optionButtons[i]);
            centerPanel.add(optionButtons[i]);
            centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }
        add(centerPanel, BorderLayout.CENTER);

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton nextButton = new JButton("Next");
        nextButton.addActionListener(e -> nextQuestion());
        navPanel.add(nextButton);

        JButton submitButton = new JButton("Submit");
        submitButton.addActionListener(e -> showFinalScore());
        navPanel.add(submitButton);
        add(navPanel, BorderLayout.SOUTH);

        startTimer();
        loadQuestion();
    }

    private void startTimer() {
        timer = new Timer(1000, e -> {
            timeLeft--;
            timerLabel.setText(String.format("Time Left: %02d:%02d", timeLeft / 60, timeLeft % 60));
            if (timeLeft <= 0) {
                timer.stop();
                JOptionPane.showMessageDialog(this, "Time's up!");
                showFinalScore();
            }
        });
        timer.start();
    }

    private void loadQuestion() {
        if (currentQuestionIndex < questions.size()) {
            optionsGroup.clearSelection();
            Question q = questions.get(currentQuestionIndex);
            questionLabel.setText("<html><body style='width: 650px;'>" + (currentQuestionIndex + 1) + ". " + q.getQuestionText() + "</body></html>");
            String[] options = q.getOptions();
            for (int i = 0; i < 4; i++) {
                optionButtons[i].setText( (i < options.length) ? options[i] : "");
                optionButtons[i].setVisible(i < options.length && options[i] != null && !options[i].isEmpty());
            }
            if (userAnswers[currentQuestionIndex] != -1) {
                optionButtons[userAnswers[currentQuestionIndex]].setSelected(true);
            }
        } else {
            showFinalScore();
        }
    }

    private void nextQuestion() {
        for (int i = 0; i < 4; i++) {
            if (optionButtons[i].isSelected()) {
                userAnswers[currentQuestionIndex] = i;
                break;
            }
        }
        currentQuestionIndex++;
        if (currentQuestionIndex < questions.size()) {
            loadQuestion();
        } else {
            showFinalScore();
        }
    }

    private void showFinalScore() {
        timer.stop();
        if (currentQuestionIndex < questions.size()) {
            for (int i = 0; i < 4; i++) {
                if (optionButtons[i].isSelected()) {
                    userAnswers[currentQuestionIndex] = i;
                    break;
                }
            }
        }
        score = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (userAnswers[i] == questions.get(i).getCorrectOptionIndex()) {
                score++;
            }
        }
        parentFrame.showScore(score, questions.size());
    }
}

class ScorePanel extends JPanel {
    public ScorePanel(int score, int totalQuestions, MainAppFrame parentFrame) {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;

        JLabel resultLabel = new JLabel("Quiz Completed!");
        resultLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        gbc.gridy = 0;
        add(resultLabel, gbc);

        JLabel scoreLabel = new JLabel(String.format("Your Score: %d / %d", score, totalQuestions));
        scoreLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        gbc.gridy = 1;
        add(scoreLabel, gbc);

        JButton homeButton = new JButton("Back to Dashboard");
        homeButton.addActionListener(e -> parentFrame.showTabs());
        gbc.gridy = 2;
        add(homeButton, gbc);
    }
}

class ProgressPanel extends JPanel {
    private JProgressBar overallProgressBar;
    private JLabel topicsCompletedLabel;
    private JLabel topicsRemainingLabel;
    private JPanel subjectProgressPanel;

    public ProgressPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(new Color(43, 43, 43));

        JLabel titleLabel = new JLabel("Overall Syllabus Completion");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(new EmptyBorder(0, 0, 20, 0));
        add(titleLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 20));
        centerPanel.setOpaque(false);

        JPanel overallPanel = new JPanel();
        overallPanel.setOpaque(false);
        overallPanel.setLayout(new BoxLayout(overallPanel, BoxLayout.Y_AXIS));

        overallProgressBar = new JProgressBar(0, 100);
        overallProgressBar.setStringPainted(true);
        overallProgressBar.setFont(new Font("Segoe UI", Font.BOLD, 24));
        overallProgressBar.setPreferredSize(new Dimension(500, 40));
        overallProgressBar.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 5));
        statsPanel.setOpaque(false);
        topicsCompletedLabel = new JLabel("Completed: 0");
        topicsCompletedLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        topicsRemainingLabel = new JLabel("Remaining: 0");
        topicsRemainingLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        statsPanel.add(topicsCompletedLabel);
        statsPanel.add(topicsRemainingLabel);

        overallPanel.add(overallProgressBar);
        overallPanel.add(Box.createVerticalStrut(10));
        overallPanel.add(statsPanel);

        centerPanel.add(overallPanel, BorderLayout.NORTH);

        subjectProgressPanel = new JPanel();
        subjectProgressPanel.setOpaque(false);
        subjectProgressPanel.setLayout(new BoxLayout(subjectProgressPanel, BoxLayout.Y_AXIS));

        JScrollPane scrollPane = new JScrollPane(subjectProgressPanel);
        scrollPane.setBorder(BorderFactory.createTitledBorder(new EmptyBorder(10,0,0,0), "Subject-wise Progress", TitledBorder.CENTER, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 18)));
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        centerPanel.add(scrollPane, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        updateProgress();
    }

    public void updateProgress() {
        int totalTopics = 0;
        int completedTopics = 0;

        subjectProgressPanel.removeAll();

        Map<String, Subject> subjects = DataManager.getSubjects();
        for (Subject subject : subjects.values()) {
            totalTopics += subject.getTopics().size();
            completedTopics += subject.getTopics().stream().filter(Topic::isCompleted).count();

            JPanel singleSubjectPanel = new JPanel(new BorderLayout(10, 0));
            singleSubjectPanel.setOpaque(false);
            singleSubjectPanel.setBorder(new EmptyBorder(5, 20, 5, 20));
            singleSubjectPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

            JLabel subjectLabel = new JLabel(subject.getName());
            subjectLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));

            JProgressBar subjectBar = new JProgressBar(0, 100);
            subjectBar.setStringPainted(true);
            double percentage = subject.getCompletionPercentage();
            subjectBar.setValue((int) percentage);
            subjectBar.setString(String.format("%.1f%%", percentage));

            singleSubjectPanel.add(subjectLabel, BorderLayout.WEST);
            singleSubjectPanel.add(subjectBar, BorderLayout.CENTER);

            subjectProgressPanel.add(singleSubjectPanel);
        }

        double overallPercentage = (totalTopics == 0) ? 0 : ((double) completedTopics / totalTopics) * 100.0;
        overallProgressBar.setValue((int) overallPercentage);
        overallProgressBar.setString(String.format("%.1f%% Complete", overallPercentage));

        topicsCompletedLabel.setText("Topics Completed: " + completedTopics);
        topicsRemainingLabel.setText("Topics Remaining: " + (totalTopics - completedTopics));

        subjectProgressPanel.revalidate();
        subjectProgressPanel.repaint();
    }
}

class SchedulePanel extends JPanel {
    private MainAppFrame parentFrame;
    private JPanel entriesPanel;

    public SchedulePanel(MainAppFrame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(new Color(43, 43, 43));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel titleLabel = new JLabel("My Session Log");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JButton addSessionButton = new JButton("Log New Session");
        addSessionButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addSessionButton.addActionListener(e -> logNewSession());
        headerPanel.add(addSessionButton, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        entriesPanel = new JPanel();
        entriesPanel.setLayout(new BoxLayout(entriesPanel, BoxLayout.Y_AXIS));
        entriesPanel.setBackground(new Color(43, 43, 43));
        JScrollPane scrollPane = new JScrollPane(entriesPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        refreshData();
    }

    private void logNewSession() {
        Map<String, Subject> subjectsMap = DataManager.getSubjects();
        if (subjectsMap.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please add a subject first.", "No Subjects", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String[] subjectNames = subjectsMap.keySet().toArray(new String[0]);
        String selectedSubjectName = (String) JOptionPane.showInputDialog(this, "Select Subject:", "Log Study Session", JOptionPane.QUESTION_MESSAGE, null, subjectNames, subjectNames[0]);
        if (selectedSubjectName == null) return;

        Subject selectedSubject = subjectsMap.get(selectedSubjectName);
        List<String> topicNames = selectedSubject.getTopics().stream().map(Topic::getName).collect(Collectors.toList());
        if (topicNames.isEmpty()) {
            JOptionPane.showMessageDialog(this, "This subject has no topics. Please add one first.", "No Topics", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String selectedTopicName = (String) JOptionPane.showInputDialog(this, "Select Topic for " + selectedSubjectName + ":", "Log Study Session", JOptionPane.QUESTION_MESSAGE, null, topicNames.toArray(), topicNames.get(0));
        if (selectedTopicName == null) return;

        String durationStr = JOptionPane.showInputDialog(this, "Enter duration in minutes:", "Log Study Session", JOptionPane.PLAIN_MESSAGE);
        if (durationStr == null) return;
        try {
            long durationInMinutes = Long.parseLong(durationStr);
            long durationInSeconds = durationInMinutes * 60;

            ScheduleEntry entry = new ScheduleEntry(selectedSubjectName, selectedTopicName, new Date(), durationInSeconds);
            DataManager.addScheduleEntry(entry);
            DataManager.saveData();
            parentFrame.refreshAllTabs();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid duration. Please enter a number.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshData() {
        entriesPanel.removeAll();
        ArrayList<ScheduleEntry> entries = DataManager.getScheduleEntries();

        if (entries.isEmpty()) {
            JPanel emptyPanel = new JPanel(new GridBagLayout());
            emptyPanel.setOpaque(false);
            JLabel emptyLabel = new JLabel("No study sessions logged yet. Use the stopwatch or 'Log New Session' to begin!");
            emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 16));
            emptyPanel.add(emptyLabel);
            entriesPanel.add(emptyPanel);
        } else {
            entries.sort(Comparator.comparing(ScheduleEntry::getDate).reversed());
            for (ScheduleEntry entry : entries) {
                entriesPanel.add(new ScheduleEntryPanel(entry, parentFrame));
                entriesPanel.add(Box.createVerticalStrut(10));
            }
        }
        revalidate();
        repaint();
    }
}

class ScheduleEntryPanel extends RoundedPanel {
    public ScheduleEntryPanel(ScheduleEntry entry, MainAppFrame parentFrame) {
        setLayout(new BorderLayout(15, 10));
        setBorder(new EmptyBorder(15, 20, 15, 20));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));

        JLabel subjectLabel = new JLabel(entry.getSubjectName());
        subjectLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        infoPanel.add(subjectLabel);

        JLabel topicLabel = new JLabel(entry.getTopicName());
        topicLabel.setFont(new Font("Segoe UI", Font.ITALIC, 16));
        infoPanel.add(topicLabel);

        JPanel detailsPanel = new JPanel(new BorderLayout(10, 10));
        detailsPanel.setOpaque(false);

        JPanel timePanel = new JPanel();
        timePanel.setOpaque(false);
        timePanel.setLayout(new BoxLayout(timePanel, BoxLayout.Y_AXIS));

        SimpleDateFormat sdf = new SimpleDateFormat("EEE, MMM d, yyyy 'at' h:mm a");
        JLabel dateLabel = new JLabel(sdf.format(entry.getDate()));
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel durationLabel = new JLabel("Duration: " + entry.getFormattedDuration());
        durationLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        timePanel.add(durationLabel);
        timePanel.add(dateLabel);

        JButton deleteButton = new JButton("Delete");
        deleteButton.setBackground(new Color(255, 69, 58));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(parentFrame, "Are you sure you want to delete this log entry?", "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                DataManager.deleteScheduleEntry(entry);
                DataManager.saveData();
                parentFrame.refreshAllTabs();
            }
        });

        detailsPanel.add(timePanel, BorderLayout.CENTER);
        detailsPanel.add(deleteButton, BorderLayout.EAST);

        add(infoPanel, BorderLayout.CENTER);
        add(detailsPanel, BorderLayout.EAST);
    }
}

class SchedulerPanel extends JPanel {
    private MainAppFrame parentFrame;
    private JPanel sessionsPanel;

    public SchedulerPanel(MainAppFrame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(new Color(43, 43, 43));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel titleLabel = new JLabel("Upcoming Study Sessions");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JButton addSessionButton = new JButton("Schedule New Session");
        addSessionButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addSessionButton.addActionListener(e -> scheduleNewSession());
        headerPanel.add(addSessionButton, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        sessionsPanel = new JPanel();
        sessionsPanel.setLayout(new BoxLayout(sessionsPanel, BoxLayout.Y_AXIS));
        sessionsPanel.setBackground(new Color(43, 43, 43));
        JScrollPane scrollPane = new JScrollPane(sessionsPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        refreshData();
    }

    private void scheduleNewSession() {
        AddScheduleDialog dialog = new AddScheduleDialog(parentFrame);
        dialog.setVisible(true);
        if (dialog.getScheduledSession() != null) {
            DataManager.addScheduledSession(dialog.getScheduledSession());
            DataManager.saveData();
            parentFrame.refreshAllTabs();
        }
    }

    public void refreshData() {
        sessionsPanel.removeAll();
        ArrayList<ScheduledSession> sessions = DataManager.getScheduledSessions();

        if (sessions.isEmpty()) {
            JPanel emptyPanel = new JPanel(new GridBagLayout());
            emptyPanel.setOpaque(false);
            JLabel emptyLabel = new JLabel("No upcoming sessions. Click 'Schedule New Session' to plan your studies!");
            emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 16));
            emptyPanel.add(emptyLabel);
            sessionsPanel.add(emptyPanel);
        } else {
            sessions.sort(Comparator.comparing(ScheduledSession::getScheduledDate));
            for (ScheduledSession session : sessions) {
                sessionsPanel.add(new ScheduledSessionPanel(session, parentFrame));
                sessionsPanel.add(Box.createVerticalStrut(10));
            }
        }
        revalidate();
        repaint();
    }
}

class ScheduledSessionPanel extends RoundedPanel {
    public ScheduledSessionPanel(ScheduledSession session, MainAppFrame parentFrame) {
        setLayout(new BorderLayout(15, 10));
        setBorder(new EmptyBorder(15, 20, 15, 20));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));

        JLabel subjectLabel = new JLabel(session.getSubjectName());
        subjectLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        infoPanel.add(subjectLabel);

        JLabel topicLabel = new JLabel(session.getTopicName());
        topicLabel.setFont(new Font("Segoe UI", Font.ITALIC, 16));
        infoPanel.add(topicLabel);

        SimpleDateFormat sdf = new SimpleDateFormat("EEE, MMM d, yyyy 'at' h:mm a");
        JLabel dateLabel = new JLabel("Scheduled for: " + sdf.format(session.getScheduledDate()));
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        infoPanel.add(dateLabel);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        JButton completeButton = new JButton("Mark as Complete");
        completeButton.setBackground(new Color(76, 217, 100));
        completeButton.setForeground(Color.WHITE);
        completeButton.addActionListener(e -> {
            String durationStr = JOptionPane.showInputDialog(parentFrame, "Enter duration of the session in minutes:", "Log Completed Session", JOptionPane.PLAIN_MESSAGE);
            if (durationStr != null && !durationStr.isEmpty()) {
                try {
                    long durationInMinutes = Long.parseLong(durationStr);
                    long durationInSeconds = durationInMinutes * 60;
                    ScheduleEntry entry = new ScheduleEntry(session.getSubjectName(), session.getTopicName(), session.getScheduledDate(), durationInSeconds);
                    DataManager.addScheduleEntry(entry);
                    DataManager.deleteScheduledSession(session);
                    DataManager.saveData();
                    parentFrame.refreshAllTabs();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(parentFrame, "Invalid duration. Please enter a number.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JButton deleteButton = new JButton("Delete");
        deleteButton.setBackground(new Color(255, 69, 58));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(parentFrame, "Delete this scheduled session?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                DataManager.deleteScheduledSession(session);
                DataManager.saveData();
                parentFrame.refreshAllTabs();
            }
        });

        buttonPanel.add(completeButton);
        buttonPanel.add(deleteButton);

        add(infoPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.EAST);
    }
}

class AddScheduleDialog extends JDialog {
    private ScheduledSession scheduledSession = null;
    private JComboBox<String> subjectBox, topicBox;
    private JSpinner dateSpinner;

    public AddScheduleDialog(JFrame parent) {
        super(parent, "Schedule New Session", true);
        setSize(450, 250);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));
        getRootPane().setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        gbc.gridy = 0;
        formPanel.add(new JLabel("Subject:"), gbc);
        gbc.gridx = 1;
        subjectBox = new JComboBox<>(DataManager.getSubjects().keySet().toArray(new String[0]));
        formPanel.add(subjectBox, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Topic:"), gbc);
        gbc.gridx = 1;
        topicBox = new JComboBox<>();
        formPanel.add(topicBox, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Date & Time:"), gbc);
        gbc.gridx = 1;
        dateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor timeEditor = new JSpinner.DateEditor(dateSpinner, "EEE, MMM d, yyyy 'at' h:mm a");
        dateSpinner.setEditor(timeEditor);
        dateSpinner.setValue(new Date());

        formPanel.add(dateSpinner, gbc);

        subjectBox.addActionListener(e -> updateTopicBox());
        updateTopicBox();

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Schedule");
        saveButton.addActionListener(e -> {
            String subject = (String) subjectBox.getSelectedItem();
            String topic = (String) topicBox.getSelectedItem();
            Date date = (Date) dateSpinner.getValue();
            if (subject != null && topic != null) {
                scheduledSession = new ScheduledSession(subject, topic, date);
                dispose();
            }
        });
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void updateTopicBox() {
        String subjectName = (String) subjectBox.getSelectedItem();
        if (subjectName != null) {
            Subject subject = DataManager.getSubjects().get(subjectName);
            if (subject != null) {
                topicBox.removeAllItems();
                subject.getTopics().forEach(topic -> topicBox.addItem(topic.getName()));
            }
        }
    }

    public ScheduledSession getScheduledSession() {
        return scheduledSession;
    }
}

class AnalyticsPanel extends JPanel {
    private final BarChartPanel chartPanel;
    private final JComboBox<String> subjectSelector;
    private final JRadioButton subjectViewRadio;
    private final JLabel totalTimeLabel;
    private final JLabel totalSessionsLabel;
    private final JLabel mostStudiedLabel;

    public AnalyticsPanel(MainAppFrame parentFrame) {
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(new Color(43, 43, 43));

        JPanel controlPanel = new JPanel();
        controlPanel.setOpaque(false);
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
        controlPanel.setPreferredSize(new Dimension(300, 0));

        JPanel viewModePanel = new RoundedPanel();
        viewModePanel.setLayout(new BoxLayout(viewModePanel, BoxLayout.Y_AXIS));
        viewModePanel.setBorder(BorderFactory.createCompoundBorder(
                new TitledBorder(new EmptyBorder(0,0,0,0), "Chart Options", TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 16)),
                new EmptyBorder(10, 10, 10, 10))
        );

        JLabel viewLabel = new JLabel("View Data By:");
        viewLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        subjectViewRadio = new JRadioButton("Subject", true);
        subjectViewRadio.setOpaque(false);
        JRadioButton topicViewRadio = new JRadioButton("Topic");
        topicViewRadio.setOpaque(false);
        ButtonGroup viewGroup = new ButtonGroup();
        viewGroup.add(subjectViewRadio);
        viewGroup.add(topicViewRadio);

        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        radioPanel.setOpaque(false);
        radioPanel.add(subjectViewRadio);
        radioPanel.add(topicViewRadio);

        subjectSelector = new JComboBox<>();
        subjectSelector.setEnabled(false);

        viewModePanel.add(viewLabel);
        viewModePanel.add(Box.createVerticalStrut(5));
        viewModePanel.add(radioPanel);
        viewModePanel.add(Box.createVerticalStrut(10));
        viewModePanel.add(new JLabel("Select Subject for Topic View:"));
        viewModePanel.add(Box.createVerticalStrut(5));
        viewModePanel.add(subjectSelector);

        JPanel metricsPanel = new RoundedPanel();
        metricsPanel.setLayout(new BoxLayout(metricsPanel, BoxLayout.Y_AXIS));
        metricsPanel.setBorder(BorderFactory.createCompoundBorder(
                new TitledBorder(new EmptyBorder(0,0,0,0), "Overall Statistics", TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 16)),
                new EmptyBorder(10, 10, 10, 10))
        );
        totalTimeLabel = createMetricLabel("Total Study Time:");
        totalSessionsLabel = createMetricLabel("Total Sessions Logged:");
        mostStudiedLabel = createMetricLabel("Most Studied Subject:");
        metricsPanel.add(totalTimeLabel);
        metricsPanel.add(Box.createVerticalStrut(8));
        metricsPanel.add(totalSessionsLabel);
        metricsPanel.add(Box.createVerticalStrut(8));
        metricsPanel.add(mostStudiedLabel);

        controlPanel.add(viewModePanel);
        controlPanel.add(Box.createVerticalStrut(15));
        controlPanel.add(metricsPanel);
        controlPanel.add(Box.createVerticalGlue());

        chartPanel = new BarChartPanel();
        add(controlPanel, BorderLayout.WEST);
        add(chartPanel, BorderLayout.CENTER);

        ActionListener refreshListener = e -> refreshData();
        subjectViewRadio.addActionListener(refreshListener);
        topicViewRadio.addActionListener(refreshListener);
        subjectSelector.addActionListener(refreshListener);

        refreshData();
    }

    private JLabel createMetricLabel(String title) {
        JLabel label = new JLabel("<html><b>" + title + "</b><br>N/A</html>");
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        return label;
    }

    public void refreshData() {
        subjectSelector.setEnabled(!subjectViewRadio.isSelected());
        updateSubjectSelector();
        updateMetrics();
        updateChart();
    }

    private void updateSubjectSelector() {
        Object selected = subjectSelector.getSelectedItem();
        DefaultComboBoxModel<String> model = (DefaultComboBoxModel<String>) subjectSelector.getModel();
        model.removeAllElements();
        DataManager.getSubjects().keySet().stream().sorted().forEach(model::addElement);
        if (selected != null) {
            subjectSelector.setSelectedItem(selected);
        } else if (subjectSelector.getItemCount() > 0) {
            subjectSelector.setSelectedIndex(0);
        }
    }

    private void updateMetrics() {
        ArrayList<ScheduleEntry> entries = DataManager.getScheduleEntries();
        int sessionCount = entries.size();
        long totalSeconds = entries.stream().mapToLong(ScheduleEntry::getDurationInSeconds).sum();

        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;

        totalTimeLabel.setText(String.format("<html><b>Total Study Time:</b><br>%d hours, %d minutes</html>", hours, minutes));
        totalSessionsLabel.setText(String.format("<html><b>Total Sessions Logged:</b><br>%d</html>", sessionCount));

        String mostStudied = "N/A";
        if (!entries.isEmpty()) {
            mostStudied = entries.stream()
                    .collect(Collectors.groupingBy(ScheduleEntry::getSubjectName, Collectors.summingLong(ScheduleEntry::getDurationInSeconds)))
                    .entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("N/A");
        }
        mostStudiedLabel.setText(String.format("<html><b>Most Studied Subject:</b><br>%s</html>", mostStudied));
    }

    private void updateChart() {
        Map<String, Double> dataForChart = new LinkedHashMap<>();
        String chartTitle;

        if (subjectViewRadio.isSelected()) {
            chartTitle = "Time Spent Per Subject (Hours)";
            Map<String, Long> subjectDurations = DataManager.getScheduleEntries().stream()
                    .collect(Collectors.groupingBy(ScheduleEntry::getSubjectName, Collectors.summingLong(ScheduleEntry::getDurationInSeconds)));

            subjectDurations.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> dataForChart.put(entry.getKey(), entry.getValue() / 3600.0));

        } else {
            String selectedSubject = (String) subjectSelector.getSelectedItem();
            if (selectedSubject != null) {
                chartTitle = "Time Spent Per Topic for '" + selectedSubject + "' (Hours)";
                Map<String, Long> topicDurations = DataManager.getScheduleEntries().stream()
                        .filter(entry -> selectedSubject.equals(entry.getSubjectName()))
                        .collect(Collectors.groupingBy(ScheduleEntry::getTopicName, Collectors.summingLong(ScheduleEntry::getDurationInSeconds)));

                topicDurations.entrySet().stream()
                        .sorted(Map.Entry.comparingByKey())
                        .forEach(entry -> dataForChart.put(entry.getKey(), entry.getValue() / 3600.0));
            } else {
                chartTitle = "Select a Subject to View Topic Analytics";
            }
        }
        chartPanel.setData(dataForChart, chartTitle);
    }

    private static class BarChartPanel extends JPanel {
        private Map<String, Double> data;
        private String title;
        private final Color[] barColors = {
                new Color(255, 99, 132), new Color(54, 162, 235), new Color(255, 206, 86),
                new Color(75, 192, 192), new Color(153, 102, 255), new Color(255, 159, 64),
                new Color(99, 255, 132), new Color(235, 54, 162)
        };

        public BarChartPanel() {
            setBackground(new Color(60, 63, 65));
        }

        public void setData(Map<String, Double> data, String title) {
            this.data = data;
            this.title = title;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
            g2.drawString(title, 20, 30);

            if (data == null || data.isEmpty()) {
                g2.setFont(new Font("Segoe UI", Font.ITALIC, 18));
                String msg = title.startsWith("Select a Subject") ? "Please select a subject from the left panel." : "No study time logged for this view.";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, getHeight() / 2);
                return;
            }

            int padding = 20;
            int labelPadding = 50;
            int bottomPadding = 100;

            double maxValue = data.values().stream().max(Double::compare).orElse(1.0);
            if (maxValue == 0) maxValue = 1.0;

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.setColor(Color.GRAY);
            for (int i = 0; i <= 4; i++) {
                int y = getHeight() - bottomPadding - (i * (getHeight() - bottomPadding - (padding + 30)) / 4);
                g2.drawLine(labelPadding, y, getWidth() - padding, y);
                String label = String.format("%.1f h", (maxValue / 4.0) * i);
                g2.setColor(Color.LIGHT_GRAY);
                g2.drawString(label, padding, y + 5);
            }

            int barCount = data.size();
            int barWidth = (getWidth() - labelPadding - padding * 2) / barCount;
            int barGap = (int)(barWidth * 0.2);

            int x = labelPadding + padding;
            int colorIndex = 0;
            for (Map.Entry<String, Double> entry : data.entrySet()) {
                int barHeight = (int) (((getHeight() - bottomPadding - (padding + 30)) / maxValue) * entry.getValue());
                int y = getHeight() - bottomPadding - barHeight;

                Color color1 = barColors[colorIndex % barColors.length];
                Color color2 = color1.darker();
                g2.setPaint(new GradientPaint(x, y, color1, x, y + barHeight, color2));
                g2.fillRect(x + barGap/2, y, barWidth - barGap, barHeight);

                g2.setColor(getForeground());
                String valueLabel = String.format("%.1f", entry.getValue());
                FontMetrics fm = g2.getFontMetrics();
                Rectangle2D labelBounds = fm.getStringBounds(valueLabel, g2);
                g2.drawString(valueLabel, x + (barWidth / 2) - ((int)labelBounds.getWidth() / 2), y - 5);

                g2.translate(x + barWidth/2, getHeight() - bottomPadding + 10);
                g2.rotate(Math.toRadians(45));
                g2.drawString(entry.getKey(), 0, 0);
                g2.rotate(-Math.toRadians(45));
                g2.translate(-(x + barWidth/2), -(getHeight() - bottomPadding + 10));

                x += barWidth;
                colorIndex++;
            }
        }
    }
}

class CalculatorDialog extends JDialog {
    public CalculatorDialog(Frame owner) {
        super(owner, "Scientific Calculator", false);
        add(new CalculatorPanel());
        pack();
        setLocationRelativeTo(owner);
    }
}

class StopwatchDialog extends JDialog {
    private MainAppFrame parentFrame;
    private Timer timer;
    private long startTime;
    private long elapsedTime = 0;
    private boolean isRunning = false;

    private JLabel timeLabel;
    private JButton startStopButton;
    private JButton resetButton;
    private JButton logButton;

    public StopwatchDialog(MainAppFrame owner) {
        super(owner, "Stopwatch", false);
        this.parentFrame = owner;
        setSize(350, 200);
        setLocationRelativeTo(owner);
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        timeLabel = new JLabel("00:00:00.0");
        timeLabel.setFont(new Font("Segoe UI Mono", Font.BOLD, 48));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        gbc.insets = new Insets(10, 10, 10, 10);
        add(timeLabel, gbc);

        startStopButton = new JButton("Start");
        resetButton = new JButton("Reset");
        logButton = new JButton("Log Session");
        logButton.setEnabled(false);

        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        add(startStopButton, gbc);
        gbc.gridx = 1;
        add(resetButton, gbc);
        gbc.gridx = 2;
        add(logButton, gbc);

        timer = new Timer(100, e -> updateTimer());

        startStopButton.addActionListener(e -> {
            if (isRunning) {
                stop();
            } else {
                start();
            }
        });

        resetButton.addActionListener(e -> reset());

        logButton.addActionListener(e -> logSession());
    }

    private void start() {
        startTime = System.currentTimeMillis() - elapsedTime;
        timer.start();
        isRunning = true;
        startStopButton.setText("Stop");
        logButton.setEnabled(false);
    }

    private void stop() {
        timer.stop();
        isRunning = false;
        startStopButton.setText("Start");
        if (elapsedTime > 0) {
            logButton.setEnabled(true);
        }
    }

    private void reset() {
        stop();
        elapsedTime = 0;
        updateTimerDisplay();
        logButton.setEnabled(false);
    }

    private void updateTimer() {
        elapsedTime = System.currentTimeMillis() - startTime;
        updateTimerDisplay();
    }

    private void updateTimerDisplay() {
        long totalSeconds = elapsedTime / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        long tenths = (elapsedTime % 1000) / 100;
        timeLabel.setText(String.format("%02d:%02d:%02d.%d", hours, minutes, seconds, tenths));
    }

    private void logSession() {
        Map<String, Subject> subjectsMap = DataManager.getSubjects();
        if (subjectsMap.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please add a subject first.", "No Subjects", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String[] subjectNames = subjectsMap.keySet().toArray(new String[0]);
        String selectedSubjectName = (String) JOptionPane.showInputDialog(this, "Select Subject:", "Log Study Session", JOptionPane.QUESTION_MESSAGE, null, subjectNames, subjectNames[0]);
        if (selectedSubjectName == null) return;

        Subject selectedSubject = subjectsMap.get(selectedSubjectName);
        List<String> topicNames = selectedSubject.getTopics().stream().map(Topic::getName).collect(Collectors.toList());
        if (topicNames.isEmpty()) {
            JOptionPane.showMessageDialog(this, "This subject has no topics. Please add one first.", "No Topics", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String selectedTopicName = (String) JOptionPane.showInputDialog(this, "Select Topic for " + selectedSubjectName + ":", "Log Study Session", JOptionPane.QUESTION_MESSAGE, null, topicNames.toArray(), topicNames.get(0));
        if (selectedTopicName == null) return;

        ScheduleEntry entry = new ScheduleEntry(selectedSubjectName, selectedTopicName, new Date(), elapsedTime / 1000);
        DataManager.addScheduleEntry(entry);
        DataManager.saveData();
        parentFrame.refreshAllTabs();
        JOptionPane.showMessageDialog(this, "Session logged successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        reset();
    }
}

class CalculatorPanel extends JPanel {
    private JTextField display;
    private String currentInput = "0";
    private String operator = "";
    private double firstOperand = 0;
    private boolean startNewNumber = true;
    private boolean isRadians = false;
    private double memory = 0;

    public CalculatorPanel() {
        setLayout(new BorderLayout(5, 5));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        display = new JTextField("0", 12);
        display.setEditable(false);
        display.setFont(new Font("Segoe UI", Font.BOLD, 28));
        display.setHorizontalAlignment(JTextField.RIGHT);
        add(display, BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.insets = new Insets(2, 2, 2, 2);

        JRadioButton degButton = new JRadioButton("Deg", true);
        JRadioButton radButton = new JRadioButton("Rad");
        ButtonGroup group = new ButtonGroup();
        group.add(degButton);
        group.add(radButton);
        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        radioPanel.add(degButton);
        radioPanel.add(radButton);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        mainPanel.add(radioPanel, gbc);

        degButton.addActionListener(e -> isRadians = false);
        radButton.addActionListener(e -> isRadians = true);

        String[] memoryButtons = {"MC", "MR", "MS", "M+", "M-"};
        gbc.gridwidth = 1;
        for (int i = 0; i < memoryButtons.length; i++) {
            gbc.gridx = i;
            gbc.gridy = 1;
            mainPanel.add(createButton(memoryButtons[i], new Color(58, 58, 60), e -> handleMemory(e.getActionCommand())), gbc);
        }

        String[][] buttons = {
                {"sinh", "cosh", "tanh", "Exp", "(", ")", "←", "C", "+/-", "√"},
                {"sinh⁻¹", "cosh⁻¹", "tanh⁻¹", "log₂", "ln", "log", "7", "8", "9", "/"},
                {"π", "e", "n!", "logᵧx", "eˣ", "10ˣ", "4", "5", "6", "*"},
                {"sin", "cos", "tan", "xʸ", "x³", "x²", "1", "2", "3", "-"},
                {"sin⁻¹", "cos⁻¹", "tan⁻¹", "ʸ√x", "³√x", "|x|", "0", ".", "%", "+"}
        };

        for (int row = 0; row < buttons.length; row++) {
            for (int col = 0; col < buttons[row].length; col++) {
                gbc.gridx = col;
                gbc.gridy = row + 2;
                Color color = (col < 6) ? new Color(58, 58, 60) : new Color(88, 88, 90);
                if ("0123456789.".contains(buttons[row][col])) color = new Color(100, 100, 102);
                if ("C←".contains(buttons[row][col])) color = new Color(213, 61, 51);

                JButton btn = createButton(buttons[row][col], color, e -> handleFunction(e.getActionCommand()));
                if("()Exp".contains(buttons[row][col])){
                    btn.setEnabled(false);
                }
                mainPanel.add(btn, gbc);
            }
        }

        gbc.gridx = 10;
        gbc.gridy = 6;
        gbc.gridheight = 2;
        JButton equalsButton = createButton("=", new Color(76, 217, 100), e -> handleFunction("="));
        mainPanel.add(equalsButton, gbc);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JButton createButton(String text, Color bgColor, ActionListener listener) {
        JButton button = new JButton("<html>" + text.replace("⁻¹", "<sup>-1</sup>").replace("³", "<sup>3</sup>").replace("²", "<sup>2</sup>") + "</html>");
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusable(false);
        button.addActionListener(listener);
        return button;
    }

    private void handleMemory(String command) {
        double displayValue = Double.parseDouble(currentInput);
        switch (command) {
            case "MC": memory = 0; break;
            case "MR": currentInput = String.valueOf(memory); startNewNumber = true; break;
            case "MS": memory = displayValue; break;
            case "M+": memory += displayValue; break;
            case "M-": memory -= displayValue; break;
        }
        updateDisplay();
    }

    private void handleFunction(String command) {
        try {
            if ("0123456789.".contains(command)) {
                if (startNewNumber) {
                    currentInput = command.equals(".") ? "0." : command;
                    startNewNumber = false;
                } else {
                    if (command.equals(".") && currentInput.contains(".")) return;
                    currentInput += command;
                }
            } else if ("+-*/xʸlogᵧxʸ√x".contains(command)) {
                if (!operator.isEmpty() && !startNewNumber) {
                    handleFunction("=");
                }
                firstOperand = Double.parseDouble(currentInput);
                operator = command;
                startNewNumber = true;
            } else if (command.equals("=")) {
                if (operator.isEmpty()) return;
                double secondOperand = Double.parseDouble(currentInput);
                double result = 0;
                switch (operator) {
                    case "+": result = firstOperand + secondOperand; break;
                    case "-": result = firstOperand - secondOperand; break;
                    case "*": result = firstOperand * secondOperand; break;
                    case "/":
                        if (secondOperand == 0) throw new ArithmeticException("Division by zero");
                        result = firstOperand / secondOperand;
                        break;
                    case "xʸ": result = Math.pow(firstOperand, secondOperand); break;
                    case "logᵧx": result = Math.log(firstOperand) / Math.log(secondOperand); break;
                    case "ʸ√x": result = Math.pow(firstOperand, 1.0 / secondOperand); break;
                }
                currentInput = String.valueOf(result);
                operator = "";
                startNewNumber = true;
            } else {
                double value = Double.parseDouble(currentInput);
                double result = 0;
                boolean calculated = true;

                double angle = isRadians ? value : Math.toRadians(value);
                double invAngle = value;

                switch (command) {
                    case "C": currentInput = "0"; operator = ""; firstOperand = 0; startNewNumber = true; break;
                    case "←":
                        currentInput = currentInput.length() > 1 ? currentInput.substring(0, currentInput.length() - 1) : "0";
                        if(currentInput.equals("-")) currentInput = "0";
                        if(currentInput.equals("0")) startNewNumber = true;
                        break;
                    case "+/-": currentInput = String.valueOf(value * -1); break;
                    case "√": result = Math.sqrt(value); break;
                    case "x²": result = Math.pow(value, 2); break;
                    case "x³": result = Math.pow(value, 3); break;
                    case "10ˣ": result = Math.pow(10, value); break;
                    case "eˣ": result = Math.exp(value); break;
                    case "sin": result = Math.sin(angle); break;
                    case "cos": result = Math.cos(angle); break;
                    case "tan": result = Math.tan(angle); break;
                    case "sin⁻¹": result = Math.asin(invAngle); if(!isRadians) result = Math.toDegrees(result); break;
                    case "cos⁻¹": result = Math.acos(invAngle); if(!isRadians) result = Math.toDegrees(result); break;
                    case "tan⁻¹": result = Math.atan(invAngle); if(!isRadians) result = Math.toDegrees(result); break;
                    case "sinh": result = Math.sinh(value); break;
                    case "cosh": result = Math.cosh(value); break;
                    case "tanh": result = Math.tanh(value); break;
                    case "sinh⁻¹": result = Math.log(value + Math.sqrt(value * value + 1.0)); break;
                    case "cosh⁻¹": result = Math.log(value + Math.sqrt(value * value - 1.0)); break;
                    case "tanh⁻¹": result = 0.5 * Math.log((1.0 + value) / (1.0 - value)); break;
                    case "ln": result = Math.log(value); break;
                    case "log": result = Math.log10(value); break;
                    case "log₂": result = Math.log(value) / Math.log(2); break;
                    case "n!": result = factorial(value); break;
                    case "π": result = Math.PI; break;
                    case "e": result = Math.E; break;
                    case "³√x": result = Math.cbrt(value); break;
                    case "|x|": result = Math.abs(value); break;
                    case "%": result = value / 100.0; break;
                    default: calculated = false; break;
                }
                if (calculated) {
                    currentInput = String.valueOf(result);
                    startNewNumber = true;
                }
            }
        } catch (Exception e) {
            currentInput = "Error";
            startNewNumber = true;
        }
        updateDisplay();
    }

    private double factorial(double n) {
        if (n < 0 || n != Math.floor(n)) return Double.NaN;
        if (n > 20) return Double.POSITIVE_INFINITY;
        if (n == 0) return 1;
        double result = 1;
        for (int i = 1; i <= n; i++) {
            result *= i;
        }
        return result;
    }

    private void updateDisplay() {
        String textToDisplay = currentInput;
        if (textToDisplay.equals("Error") || textToDisplay.equals("NaN") || textToDisplay.equals("Infinity")) {
            display.setText(textToDisplay);
            return;
        }
        if (textToDisplay.endsWith(".0")) {
            textToDisplay = textToDisplay.substring(0, textToDisplay.length() - 2);
        }
        if (textToDisplay.length() > 15) {
            textToDisplay = String.format("%.9E", Double.parseDouble(textToDisplay));
        }
        display.setText(textToDisplay);
    }
}

class RoundedPanel extends JPanel {
    private int cornerRadius = 20;

    public RoundedPanel() {
        super();
        setOpaque(false);
        setBackground(new Color(60, 63, 65));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Dimension arcs = new Dimension(cornerRadius, cornerRadius);
        int width = getWidth();
        int height = getHeight();
        Graphics2D graphics = (Graphics2D) g;
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        graphics.setColor(getBackground());
        graphics.fillRoundRect(0, 0, width - 1, height - 1, arcs.width, arcs.height);
    }
}

class ExamSettingsPanel extends JPanel {
    private MainAppFrame parentFrame;
    private JSpinner dateSpinner;
    private JLabel currentlySetLabel;

    public ExamSettingsPanel(MainAppFrame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new GridBagLayout());
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(new Color(43, 43, 43));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;

        JLabel titleLabel = new JLabel("Exam Settings");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(titleLabel, gbc);

        currentlySetLabel = new JLabel("No exam date has been set.");
        currentlySetLabel.setFont(new Font("Segoe UI", Font.ITALIC, 16));
        gbc.gridy = 1;
        add(currentlySetLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 2;
        add(new JLabel("Set New Exam Date & Time:"), gbc);

        gbc.gridx = 1;
        dateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor timeEditor = new JSpinner.DateEditor(dateSpinner, "EEE, MMM d, yyyy 'at' h:mm a");
        dateSpinner.setEditor(timeEditor);
        dateSpinner.setValue(new Date());
        add(dateSpinner, gbc);

        JButton saveButton = new JButton("Save Date");
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        saveButton.addActionListener(e -> {
            Date selectedDate = (Date) dateSpinner.getValue();
            DataManager.setExamDate(selectedDate);
            DataManager.saveData();
            JOptionPane.showMessageDialog(parentFrame, "Exam date saved successfully!");
            parentFrame.refreshAllTabs();
        });
        add(saveButton, gbc);

        refreshData();
    }

    public void refreshData() {
        Date examDate = DataManager.getExamDate();
        if (examDate != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("EEE, MMM d, yyyy 'at' h:mm a");
            currentlySetLabel.setText("Current Exam Date: " + sdf.format(examDate));
            currentlySetLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            dateSpinner.setValue(examDate);
        } else {
            currentlySetLabel.setText("No exam date has been set.");
            currentlySetLabel.setFont(new Font("Segoe UI", Font.ITALIC, 16));
        }
    }
}

class RoutinePanel extends JPanel {
    private MainAppFrame parentFrame;
    private JPanel entriesPanel;

    public RoutinePanel(MainAppFrame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(new Color(43, 43, 43));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel titleLabel = new JLabel("Daily Routine");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        entriesPanel = new JPanel();
        entriesPanel.setLayout(new BoxLayout(entriesPanel, BoxLayout.Y_AXIS));
        entriesPanel.setBackground(new Color(43, 43, 43));
        JScrollPane scrollPane = new JScrollPane(entriesPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        JButton addTaskButton = new JButton("Add Task");
        addTaskButton.addActionListener(e -> addTask());
        JButton copyButton = new JButton("Copy for Tomorrow");
        copyButton.addActionListener(e -> copyForTomorrow());
        JButton defaultButton = new JButton("Set as Default");
        defaultButton.addActionListener(e -> setAsDefault());
        JButton loadDefaultButton = new JButton("Load Default");
        loadDefaultButton.addActionListener(e -> loadDefault());

        buttonPanel.add(loadDefaultButton);
        buttonPanel.add(defaultButton);
        buttonPanel.add(copyButton);
        buttonPanel.add(addTaskButton);
        add(buttonPanel, BorderLayout.SOUTH);

        refreshData();
    }

    private void addTask() {
        AddRoutineDialog dialog = new AddRoutineDialog(parentFrame);
        dialog.setVisible(true);
        if (dialog.getRoutineEntry() != null) {
            DataManager.addRoutineEntry(dialog.getRoutineEntry());
            DataManager.saveData();
            refreshData();
        }
    }

    private void copyForTomorrow() {
        ArrayList<RoutineEntry> tomorrowRoutine = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, 1);

        for (RoutineEntry entry : DataManager.getDailyRoutine()) {
            Calendar entryCal = Calendar.getInstance();
            entryCal.setTime(entry.getTime());
            cal.set(Calendar.HOUR_OF_DAY, entryCal.get(Calendar.HOUR_OF_DAY));
            cal.set(Calendar.MINUTE, entryCal.get(Calendar.MINUTE));
            tomorrowRoutine.add(new RoutineEntry(cal.getTime(), entry.getTask()));
        }
        DataManager.setDailyRoutine(tomorrowRoutine);
        DataManager.saveData();
        refreshData();
        JOptionPane.showMessageDialog(parentFrame, "Routine copied to tomorrow!");
    }

    private void setAsDefault() {
        DataManager.setDefaultRoutine(new ArrayList<>(DataManager.getDailyRoutine()));
        DataManager.saveData();
        JOptionPane.showMessageDialog(parentFrame, "Current routine set as default.");
    }

    private void loadDefault() {
        DataManager.setDailyRoutine(new ArrayList<>(DataManager.getDefaultRoutine()));
        DataManager.saveData();
        refreshData();
    }

    public void refreshData() {
        entriesPanel.removeAll();
        ArrayList<RoutineEntry> routine = DataManager.getDailyRoutine();
        routine.sort(Comparator.comparing(RoutineEntry::getTime));
        if (routine.isEmpty()) {
            JLabel emptyLabel = new JLabel("No tasks in your routine. Add one to get started!");
            emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 16));
            entriesPanel.add(emptyLabel);
        } else {
            for (RoutineEntry entry : routine) {
                entriesPanel.add(new RoutineEntryPanel(entry, this));
                entriesPanel.add(Box.createVerticalStrut(5));
            }
        }
        revalidate();
        repaint();
    }
}

class RoutineEntryPanel extends RoundedPanel {
    private RoutineEntry entry;
    private RoutinePanel parentPanel;

    public RoutineEntryPanel(RoutineEntry entry, RoutinePanel parentPanel) {
        this.entry = entry;
        this.parentPanel = parentPanel;
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 15, 10, 15));

        SimpleDateFormat sdf = new SimpleDateFormat("h:mm a");
        JLabel timeLabel = new JLabel(sdf.format(entry.getTime()));
        timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(timeLabel, BorderLayout.WEST);

        JLabel taskLabel = new JLabel(entry.getTask());
        taskLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        add(taskLabel, BorderLayout.CENTER);

        JButton deleteButton = new JButton("Delete");
        deleteButton.addActionListener(e -> {
            DataManager.deleteRoutineEntry(entry);
            DataManager.saveData();
            parentPanel.refreshData();
        });
        add(deleteButton, BorderLayout.EAST);
    }
}

class AddRoutineDialog extends JDialog {
    private RoutineEntry routineEntry = null;
    private JSpinner timeSpinner;
    private JTextField taskField;

    public AddRoutineDialog(JFrame parent) {
        super(parent, "Add Routine Task", true);
        setSize(400, 200);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));
        getRootPane().setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Time:"), gbc);

        gbc.gridx = 1; gbc.gridy = 0;
        timeSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor de = new JSpinner.DateEditor(timeSpinner, "h:mm a");
        timeSpinner.setEditor(de);
        formPanel.add(timeSpinner, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Task:"), gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        taskField = new JTextField(20);
        formPanel.add(taskField, gbc);

        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> {
            Date time = (Date) timeSpinner.getValue();
            String task = taskField.getText();
            if (!task.trim().isEmpty()) {
                routineEntry = new RoutineEntry(time, task);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Task description cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    public RoutineEntry getRoutineEntry() {
        return routineEntry;
    }
}