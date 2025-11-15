//C:\Users\aimen\Desktop\TP2_Chat_Client_Serveur\src\chat_multiclient\ServeurMultiClient.java
package chat_multiclient;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * Serveur de chat multi-client avec gestion threadée
 * Peut gérer plusieurs clients simultanément
 */
public class ServeurMultiClient {
    private static final int PORT = 12346;
    private ServerSocket serverSocket;
    private boolean enService;
    private final Set<GestionnaireClient> clients;
    private final ExecutorService poolThreads;

    public ServeurMultiClient() {
        this.enService = true;
        this.clients = ConcurrentHashMap.newKeySet();
        this.poolThreads = Executors.newCachedThreadPool();
    }

    public void demarrer() {
        try {
            serverSocket = new ServerSocket(PORT);
            System.out.println("=== Serveur Multi-Client démarré sur le port " + PORT + " ===");
            System.out.println("En attente de connexions clients...");

            while (enService) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Nouveau client connecté: " + clientSocket.getInetAddress());
                
                // Créer un nouveau gestionnaire de client
                GestionnaireClient gestionnaire = new GestionnaireClient(clientSocket, this);
                clients.add(gestionnaire);
                
                // Démarrer le gestionnaire dans un thread séparé
                poolThreads.execute(gestionnaire);
            }
        } catch (IOException e) {
            if (enService) {
                System.err.println("Erreur du serveur: " + e.getMessage());
            }
        } finally {
            arreter();
        }
    }

    public void diffuserMessage(String message, GestionnaireClient expediteur) {
        for (GestionnaireClient client : clients) {
            if (client != expediteur && client.estConnecte()) {
                client.envoyerMessage(message);
            }
        }
    }

    public void retirerClient(GestionnaireClient client) {
        clients.remove(client);
        System.out.println("Client retiré. Clients connectés: " + clients.size());
    }

    public void arreter() {
        enService = false;
        
        // Fermer toutes les connexions clients
        for (GestionnaireClient client : clients) {
            client.fermer();
        }
        clients.clear();
        
        poolThreads.shutdown();
        
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Erreur lors de l'arrêt du serveur: " + e.getMessage());
        }
        
        System.out.println("=== Serveur arrêté ===");
    }

    public static void main(String[] args) {
        ServeurMultiClient serveur = new ServeurMultiClient();
        
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nArrêt du serveur en cours...");
            serveur.arreter();
        }));

        serveur.demarrer();
    }
}