package chat_avec_interface;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

/**
 * Interface graphique pour le client de chat
 */
public class InterfaceClient extends JFrame {
    private JTextArea zoneChat;
    private JTextField champMessage;
    private JButton boutonEnvoyer;
    private PrintWriter out;
    private BufferedReader in;
    private Socket socket;
    private boolean connecte;

    public InterfaceClient() {
        initialiserInterface();
        connecterAuServeur();
    }

    private void initialiserInterface() {
        setTitle("Client de Chat");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);

        // Zone de chat
        zoneChat = new JTextArea();
        zoneChat.setEditable(false);
        zoneChat.setBackground(new Color(240, 240, 240));
        JScrollPane scrollPane = new JScrollPane(zoneChat);

        // Panel de saisie
        JPanel panelSaisie = new JPanel(new BorderLayout());
        champMessage = new JTextField();
        boutonEnvoyer = new JButton("Envoyer");

        panelSaisie.add(champMessage, BorderLayout.CENTER);
        panelSaisie.add(boutonEnvoyer, BorderLayout.EAST);

        // Disposition principale
        setLayout(new BorderLayout());
        add(scrollPane, BorderLayout.CENTER);
        add(panelSaisie, BorderLayout.SOUTH);

        // Gestion des événements
        boutonEnvoyer.addActionListener(e -> envoyerMessage());
        champMessage.addActionListener(e -> envoyerMessage());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                deconnecter();
            }
        });
    }

    private void connecterAuServeur() {
        try {
            socket = new Socket("localhost", 12346);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            connecte = true;

            // Thread pour écouter les messages
            new Thread(this::ecouterMessages).start();
            
            ajouterMessage("Système: Connecté au serveur");

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, 
                "Erreur de connexion: " + e.getMessage(), 
                "Erreur", 
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private void ecouterMessages() {
        try {
            String message;
            while ((message = in.readLine()) != null) {
                ajouterMessage(message);
            }
        } catch (IOException e) {
            if (connecte) {
                ajouterMessage("Système: Déconnecté du serveur");
            }
        } finally {
            connecte = false;
        }
    }

    private void envoyerMessage() {
        String message = champMessage.getText().trim();
        if (!message.isEmpty() && connecte) {
            out.println(message);
            champMessage.setText("");
            
            if (message.equalsIgnoreCase("/exit")) {
                deconnecter();
            }
        }
    }

    private void ajouterMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            zoneChat.append(message + "\n");
            zoneChat.setCaretPosition(zoneChat.getDocument().getLength());
        });
    }

    private void deconnecter() {
        connecte = false;
        try {
            if (out != null) out.close();
            if (in != null) in.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.exit(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new InterfaceClient().setVisible(true);
        });
    }
}