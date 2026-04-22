import javax.swing.*;
import java.awt.*;
import java.io.File;

public class JavaFiles {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DirectoryListerFrame frame = new DirectoryListerFrame();
            frame.setVisible(true);
        });
    }
}

class DirectoryListerFrame extends JFrame {
    private JTextArea textArea;
    private JButton startButton;
    private JButton quitButton;
    private JFileChooser fileChooser;

    public DirectoryListerFrame() {
        setTitle("Recursive Directory Lister");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setResizable(true);

        // Create the main panel with BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Title Label
        JLabel titleLabel = new JLabel("Recursive Directory Lister", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 102, 204));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(240, 240, 240));

        startButton = new JButton("Start");
        startButton.setPreferredSize(new Dimension(120, 40));
        startButton.setFont(new Font("Arial", Font.PLAIN, 14));
        startButton.setBackground(new Color(76, 175, 80));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        startButton.addActionListener(e -> onStartButtonClicked());

        quitButton = new JButton("Quit");
        quitButton.setPreferredSize(new Dimension(120, 40));
        quitButton.setFont(new Font("Arial", Font.PLAIN, 14));
        quitButton.setBackground(new Color(244, 67, 54));
        quitButton.setForeground(Color.WHITE);
        quitButton.setFocusPainted(false);
        quitButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        quitButton.addActionListener(e -> System.exit(0));

        buttonPanel.add(startButton);
        buttonPanel.add(quitButton);

        // Text Area with Scroll Pane
        textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font("Courier New", Font.PLAIN, 12));
        textArea.setBackground(new Color(245, 245, 245));
        textArea.setForeground(new Color(50, 50, 50));
        textArea.setLineWrap(false);
        textArea.setWrapStyleWord(false);

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        // Center Panel containing button panel and text area
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(buttonPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Add main panel to frame
        add(mainPanel);

        // Initialize file chooser
        fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        fileChooser.setAcceptAllFileFilterUsed(false);

        // Set UIManager for better look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void onStartButtonClicked() {
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedDirectory = fileChooser.getSelectedFile();
            textArea.setText(""); // Clear previous results
            textArea.append("Listing files in: " + selectedDirectory.getAbsolutePath() + "\n");
            textArea.append("=" + "=".repeat(79) + "\n\n");

            // Recursively list files
            listFilesRecursive(selectedDirectory, 0);

            textArea.setCaretPosition(0); // Scroll to top
        }
    }

    private void listFilesRecursive(File directory, int depth) {
        try {
            File[] files = directory.listFiles();
            if (files == null) {
                return;
            }

            // Sort files for better organization
            java.util.Arrays.sort(files);

            for (File file : files) {
                String indent = "  ".repeat(depth);
                if (file.isDirectory()) {
                    textArea.append(indent + "[DIR]  " + file.getName() + "\n");
                    // Recursively list subdirectories
                    listFilesRecursive(file, depth + 1);
                } else {
                    long size = file.length();
                    String sizeStr = formatFileSize(size);
                    textArea.append(indent + "[FILE] " + file.getName() + " (" + sizeStr + ")\n");
                }
            }
        } catch (SecurityException e) {
            textArea.append("  [ERROR] Permission denied: " + directory.getAbsolutePath() + "\n");
        }
    }

    private String formatFileSize(long size) {
        if (size <= 0) return "0 B";
        final String[] units = new String[]{"B", "KB", "MB", "GB", "TB"};
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
        return String.format("%.2f %s", size / Math.pow(1024, digitGroups), units[digitGroups]);
    }
}

