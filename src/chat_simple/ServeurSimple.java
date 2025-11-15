//C:\Users\aimen\Desktop\TP2_Chat_Client_Serveur\src\chat_simple\ServeurSimple.java
package chat_simple;

import java.io.*;
import java.net.*;

/**
 * Serveur de chat simple - Version monothread
 * Gère une connexion client à la fois
 */
public class ServeurSimple {
    private static final int PORT = 12345;
    private ServerSocket serverSocket;
    private boolean enService;

    public ServeurSimple() {
        this.enService = true;
    }

    public void demarrer() {
        try {
            serverSocket = new ServerSocket(PORT);
            System.out.println("Serveur démarré sur le port " + PORT);
            System.out.println("En attente de connexions clients...");

            while (enService) {
                // Attente d'une connexion client
                Socket clientSocket = serverSocket.accept();
                System.out.println("Nouveau client connecté: " + clientSocket.getInetAddress());
                
                // Gestion de la communication avec le client
                gererClient(clientSocket);
            }
        } catch (IOException e) {
            System.err.println("Erreur du serveur: " + e.getMessage());
        } finally {
            arreter();
        }
    }

    private void gererClient(Socket clientSocket) {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)
        ) {
            out.println("Bienvenue sur le serveur de chat! Tapez '/exit' pour quitter.");

            String messageClient;
            while ((messageClient = in.readLine()) != null) {
                System.out.println("Client dit: " + messageClient);
                
                // Vérifier si le client veut quitter
                if (messageClient.equalsIgnoreCase("/exit") || 
                    messageClient.equalsIgnoreCase("bye")) {
                    out.println("Au revoir! Déconnexion...");
                    break;
                }
                
                // Réponse du serveur
                String reponse = "Serveur: J'ai reçu votre message - '" + messageClient + "'";
                out.println(reponse);
                System.out.println("Serveur a répondu: " + reponse);
            }
            
            System.out.println("Client déconnecté: " + clientSocket.getInetAddress());
            
        } catch (IOException e) {
            System.err.println("Erreur de communication avec le client: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                System.err.println("Erreur lors de la fermeture du socket client: " + e.getMessage());
            }
        }
    }

    public void arreter() {
        enService = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Erreur lors de l'arrêt du serveur: " + e.getMessage());
        }
        System.out.println("Serveur arrêté.");
    }

    public static void main(String[] args) {
        ServeurSimple serveur = new ServeurSimple();
        
        // Ajouter un hook d'arrêt propre
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nArrêt du serveur en cours...");
            serveur.arreter();
        }));

        serveur.demarrer();
    }
}