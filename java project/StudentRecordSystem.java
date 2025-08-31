import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

class Student {
    String name;
    int rollNo;
    int registrationNumber;
    String course;
    float cgpa;

    Student(String name, int rollNo, int registrationNumber, String course, float cgpa) {
        this.name = name;
        this.rollNo = rollNo;
        this.registrationNumber = registrationNumber;
        this.course = course;
        this.cgpa = cgpa;
    }

    @Override
    public String toString() {
        return rollNo + " | " + name + " | Reg#: " + registrationNumber + " | Course: " + course + " | CGPA: " + cgpa;
    }
}

public class StudentRecordSystem {

    static Student[] students = new Student[1000];
    static int studentCount = 0;

    static Student[] recentStack = new Student[500];
    static int top = -1;

    static Student[] examQueue = new Student[500];
    static int front = 0, rear = 0;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StudentRecordSystem::buildGUI);
    }

    private static void buildGUI() {
        JFrame frame = new JFrame("Student Record Management System");
        frame.setSize(950, 620);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(Color.BLACK);
        frame.getRootPane().setBorder(BorderFactory.createMatteBorder(10, 10, 10, 10, new Color(255, 140, 0)));

        JLabel heading = new JLabel("Student Record System", JLabel.CENTER);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 40));
        heading.setForeground(Color.WHITE);
        heading.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 4, 0, new Color(255, 204, 102)),
                new EmptyBorder(20, 10, 10, 10)));
        frame.add(heading, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(6, 2, 20, 20));
        buttonPanel.setBorder(new EmptyBorder(30, 40, 30, 40));
        buttonPanel.setBackground(Color.BLACK);

        String[] labels = {
                "Add Student", "View All Students", "Search by Reg No",
                "Sort by CGPA", "Top 3 Students", "Delete by Reg No",
                "Recent Additions", "Register for Exam", "View Exam Registrations",
                "Show CGPA Graph"
        };
        JButton[] buttons = new JButton[labels.length];
        Font btnFont = new Font("Segoe UI", Font.BOLD, 17);

        for (int i = 0; i < labels.length; i++) {
            buttons[i] = new JButton(labels[i]);
            buttons[i].setFont(btnFont);
            buttons[i].setFocusPainted(false);
            buttons[i].setBackground(new Color(40, 40, 40));
            buttons[i].setForeground(Color.WHITE);
            buttons[i].setCursor(new Cursor(Cursor.HAND_CURSOR));
            buttons[i].setBorder(new CompoundBorder(
                    new MatteBorder(0, 0, 5, 0, new Color(255, 140, 0)),
                    new EmptyBorder(12, 20, 12, 20)));

            buttons[i].addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                    ((JButton) e.getSource()).setBackground(new Color(255, 140, 0));
                }
                @Override public void mouseExited(java.awt.event.MouseEvent e) {
                    ((JButton) e.getSource()).setBackground(new Color(40, 40, 40));
                }
            });

            buttonPanel.add(buttons[i]);
        }

        buttons[0].addActionListener(e -> showAddForm());
        buttons[1].addActionListener(e -> showAllStudents());
        buttons[2].addActionListener(e -> searchByRegNumber());
        buttons[3].addActionListener(e -> sortByCGPA());
        buttons[4].addActionListener(e -> showTop3Students());
        buttons[5].addActionListener(e -> deleteByRegNumber());
        buttons[6].addActionListener(e -> showRecentAdditions());
        buttons[7].addActionListener(e -> examRegistration());
        buttons[8].addActionListener(e -> showExamQueue());
        buttons[9].addActionListener(e -> showBarGraph());

        frame.add(buttonPanel, BorderLayout.CENTER);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    static void showAddForm() {
        JFrame addFrame = new JFrame("Add Student");
        addFrame.setSize(420, 480);
        addFrame.setLayout(new GridLayout(6, 2, 8, 8));
        addFrame.getContentPane().setBackground(Color.BLACK);
        addFrame.getRootPane().setBorder(BorderFactory.createMatteBorder(8, 8, 8, 8, new Color(220, 190, 255)));

        JTextField nameField = new JTextField();
        JTextField rollField = new JTextField();
        JTextField regField = new JTextField();
        JTextField cgpaField = new JTextField();

        String[] courseOptions = {"Select Course", "B.Tech", "M.Tech", "BCA", "MCA", "BBA", "MBA", "B.Sc", "M.Sc"};
        JComboBox<String> courseDropdown = new JComboBox<>(courseOptions);
        courseDropdown.setForeground(Color.WHITE);
        courseDropdown.setBackground(new Color(30, 30, 30));
        courseDropdown.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        courseDropdown.setBorder(new MatteBorder(0, 0, 3, 0, new Color(220, 190, 255)));

        JTextField[] textFields = {nameField, rollField, regField, cgpaField};
        for (JTextField field : textFields) {
            field.setBackground(new Color(30, 30, 30));
            field.setForeground(Color.WHITE);
            field.setCaretColor(Color.WHITE);
            field.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            field.setBorder(new CompoundBorder(
                    new MatteBorder(0, 0, 3, 0, new Color(220, 190, 255)),
                    new EmptyBorder(5, 10, 5, 10)));
        }

        JLabel[] labels = {
                new JLabel("Name:"), new JLabel("Roll No:"), new JLabel("Registration No:"),
                new JLabel("Course:"), new JLabel("CGPA:")
        };
        for (JLabel lbl : labels) {
            lbl.setForeground(new Color(220, 200, 255));
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        }

        addFrame.add(labels[0]); addFrame.add(nameField);
        addFrame.add(labels[1]); addFrame.add(rollField);
        addFrame.add(labels[2]); addFrame.add(regField);
        addFrame.add(labels[3]); addFrame.add(courseDropdown);
        addFrame.add(labels[4]); addFrame.add(cgpaField);

        JButton submit = new JButton("Submit");
        submit.setBackground(new Color(200, 160, 255));
        submit.setForeground(Color.BLACK);
        submit.setFont(new Font("Segoe UI", Font.BOLD, 16));
        submit.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submit.setBorder(new CompoundBorder(
                new MatteBorder(2, 2, 4, 2, new Color(150, 100, 255)),
                new EmptyBorder(10, 20, 10, 20)));

        submit.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                int roll = Integer.parseInt(rollField.getText().trim());
                int reg = Integer.parseInt(regField.getText().trim());
                float cgpa = Float.parseFloat(cgpaField.getText().trim());
                String course = (String) courseDropdown.getSelectedItem();

                if (name.isEmpty()) { showMessage("Name cannot be empty"); return; }
                if ("Select Course".equals(course)) { showMessage("Please select a course"); return; }
                if (studentCount >= students.length) { showMessage("Student list is full"); return; }

                Student s = new Student(name, roll, reg, course, cgpa);
                students[studentCount++] = s;
                pushToStack(s);
                showMessage("Student added successfully");
                addFrame.dispose();
            } catch (NumberFormatException ex) {
                showMessage("Invalid number in Roll/Reg/CGPA field");
            }
        });

        addFrame.add(new JLabel());
        addFrame.add(submit);
        addFrame.setLocationRelativeTo(null);
        addFrame.setVisible(true);
    }

    static void showAllStudents() {
        if (studentCount == 0) { showMessage("No students added yet"); return; }
        JTextArea area = new JTextArea();
        styleResultArea(area);
        for (int i = 0; i < studentCount; i++) {
            area.append(students[i].toString() + "\n\n");
        }
        showResultFrame("All Students", area);
    }

    static void searchByRegNumber() {
        String input = JOptionPane.showInputDialog("Enter Registration Number:");
        if (input == null) return;
        try {
            int reg = Integer.parseInt(input);
            for (int i = 0; i < studentCount; i++) {
                if (students[i].registrationNumber == reg) {
                    JTextArea area = createStyledResultArea(students[i].toString());
                    showResultFrame("Student Found", area);
                    return;
                }
            }
            showMessage("Student not found");
        } catch (NumberFormatException e) {
            showMessage("Invalid Registration Number");
        }
    }

    static void deleteByRegNumber() {
        String input = JOptionPane.showInputDialog("Enter Registration Number to Delete:");
        if (input == null) return;
        try {
            int reg = Integer.parseInt(input);
            for (int i = 0; i < studentCount; i++) {
                if (students[i].registrationNumber == reg) {
                    System.arraycopy(students, i + 1, students, i, studentCount - i - 1);
                    students[--studentCount] = null;
                    showMessage("Student deleted");
                    return;
                }
            }
            showMessage("Student not found");
        } catch (NumberFormatException e) {
            showMessage("Invalid Registration Number");
        }
    }

    static void sortByCGPA() {
        for (int i = 0; i < studentCount - 1; i++) {
            for (int j = 0; j < studentCount - i - 1; j++) {
                if (students[j].cgpa < students[j + 1].cgpa) {
                    Student tmp = students[j];
                    students[j] = students[j + 1];
                    students[j + 1] = tmp;
                }
            }
        }
        showMessage("Students sorted by CGPA (high → low)");
    }

    static void showTop3Students() {
        if (studentCount == 0) { showMessage("No students added"); return; }
        sortByCGPA();
        JTextArea area = new JTextArea();
        styleResultArea(area);
        for (int i = 0; i < Math.min(3, studentCount); i++) {
            area.append((i + 1) + ". " + students[i].toString() + "\n\n");
        }
        showResultFrame("Top 3 Students", area);
    }

    static void showRecentAdditions() {
        if (top == -1) { showMessage("Stack empty"); return; }
        JTextArea area = new JTextArea();
        styleResultArea(area);
        for (int i = top; i >= 0; i--) {
            area.append(recentStack[i].toString() + "\n\n");
        }
        showResultFrame("Recent Additions", area);
    }

    static void examRegistration() {
        String input = JOptionPane.showInputDialog("Enter Registration Number for Exam:");
        if (input == null) return;
        try {
            int reg = Integer.parseInt(input);
            for (int i = 0; i < studentCount; i++) {
                if (students[i].registrationNumber == reg) {
                    if (rear >= examQueue.length) { showMessage("Exam queue is full"); return; }
                    examQueue[rear++] = students[i];
                    showMessage("Student registered for exam");
                    return;
                }
            }
            showMessage("Student not found");
        } catch (NumberFormatException e) {
            showMessage("Invalid Registration Number");
        }
    }

    static void showExamQueue() {
        if (front == rear) { showMessage("Exam queue empty"); return; }
        JTextArea area = new JTextArea();
        styleResultArea(area);
        for (int i = front; i < rear; i++) {
            area.append(examQueue[i].toString() + "\n\n");
        }
        showResultFrame("Exam Queue", area);
    }

    static void showBarGraph() {
        if (studentCount == 0) { showMessage("No students to graph"); return; }
        JFrame graphFrame = new JFrame("CGPA Bar Graph");
        graphFrame.setSize(820, 420);
        graphFrame.getContentPane().setBackground(Color.BLACK);
        graphFrame.add(new BarGraphPanel());
        graphFrame.setLocationRelativeTo(null);
        graphFrame.setVisible(true);
    }

    static class BarGraphPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            setBackground(Color.BLACK);
            g.setColor(Color.WHITE);
            g.drawLine(40, 250, 700, 250);
            g.drawLine(40, 250, 40, 50);

            g.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            for (int i = 0; i <= 10; i++) {
                int y = 250 - i * 20;
                g.drawLine(35, y, 40, y);
                g.drawString(String.valueOf(i), 20, y + 5);
            }

            int x = 60;
            for (int i = 0; i < studentCount; i++) {
                g.setColor(Color.CYAN);
                int height = (int) (students[i].cgpa * 20);
                g.fillRect(x, 250 - height, 40, height);
                g.setColor(Color.WHITE);
                g.drawString(students[i].name, x, 270);
                x += 70;
            }
        }
    }

    static void pushToStack(Student s) {
        if (top < recentStack.length - 1) {
            recentStack[++top] = s;
        }
    }

    static void styleResultArea(JTextArea area) {
        area.setBackground(new Color(25, 25, 25));
        area.setForeground(Color.WHITE);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        area.setEditable(false);
        area.setBorder(new EmptyBorder(10, 10, 10, 10));
    }

    static JTextArea createStyledResultArea(String text) {
        JTextArea area = new JTextArea(text);
        styleResultArea(area);
        return area;
    }

    static void showResultFrame(String title, JTextArea area) {
        JFrame resultFrame = new JFrame(title);
        resultFrame.setSize(540, 320);
        resultFrame.getContentPane().setBackground(Color.BLACK);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(90, 90, 255), 2));
        resultFrame.add(scroll);
        resultFrame.setLocationRelativeTo(null);
        resultFrame.setVisible(true);
    }

    static void showMessage(String msg) {
        UIManager.put("OptionPane.background", Color.BLACK);
        UIManager.put("Panel.background", Color.BLACK);
        UIManager.put("OptionPane.messageForeground", Color.WHITE);
        UIManager.put("OptionPane.messageFont", new Font("Segoe UI", Font.PLAIN, 16));
        JOptionPane.showMessageDialog(null, msg);
    }
}
