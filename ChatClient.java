import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

public class ChatClient {
    private JFrame frame = new JFrame("Chat Room");
    private JTextArea messageArea = new JTextArea(20, 50);
    private JTextField textField = new JTextField(40);
    private JButton sendButton = new JButton("Send");
    
    private BufferedReader in;
    private PrintWriter out;

    public ChatClient() {
        // GUI Setup
        messageArea.setEditable(false);
        frame.getContentPane().add(new JScrollPane(messageArea), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(textField);
        bottomPanel.add(sendButton);
        frame.getContentPane().add(bottomPanel, BorderLayout.SOUTH);

        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);

        // Action: Sending a message
        ActionListener sendAction = e -> {
            String message = textField.getText();
            if (!message.isEmpty()) {
                out.println(message); // Send to server
                textField.setText("");
            }
        };

        textField.addActionListener(sendAction); // Enter key
        sendButton.addActionListener(sendAction); // Click button

        runClient();
    }

    private void runClient() {
        try {
            // Connect to localhost on port 12345
            Socket socket = new Socket("127.0.0.1", 12345);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // Ask for username
            String name = JOptionPane.showInputDialog(frame, "Choose a screen name:", "Screen Name Selection", JOptionPane.PLAIN_MESSAGE);
            frame.setTitle("Chat Room - " + name);
            out.println(name + " has joined the chat.");

            // Start a new thread to read messages from server
            new Thread(() -> {
                try {
                    String line;
                    while ((line = in.readLine()) != null) {
                        messageArea.append(line + "\n");
                    }
                } catch (IOException e) {
                    messageArea.append("Connection lost.\n");
                }
            }).start();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Could not connect to server!");
        }
    }

    public static void main(String[] args) {
        // Run the GUI on the Event Dispatch Thread
        SwingUtilities.invokeLater(ChatClient::new);
    }
}