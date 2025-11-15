//C:\Users\aimen\Desktop\TP2_Chat_Client_Serveur\src\chat_multiclient\GestionnaireClient.java
package chat_multiclient;

import java.io.*;
import java.net.*;

/**
 * Gestionnaire individuel pour chaque client connecté
 * S'exécute dans son propre thread
 */
public class GestionnaireClient implements Runnable {
    private Socket socket;
    private ServeurMultiClient serveur;
    private BufferedReader in;
    private PrintWriter out;
    private String pseudo;
    private boolean connecte;

    public GestionnaireClient(Socket socket, ServeurMultiClient serveur) {
        this.socket = socket;
        this.serveur = serveur;
        this.connecte = true;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // Demander et valider le pseudo
            out.println("Bienvenue! Entrez votre pseudo:");
            pseudo = in.readLine();
            
            if (pseudo == null || pseudo.trim().isEmpty()) {
                pseudo = "Anonyme" + socket.getPort();
            }
            
            String messageConnexion = pseudo + " a rejoint le chat!";
            System.out.println(messageConnexion);
            serveur.diffuserMessage("SERVER: " + messageConnexion, this);
            out.println("Vous êtes connecté en tant que: " + pseudo);
            out.println("Tapez '/exit' pour quitter, '/list' pour voir les utilisateurs connectés");

            String message;
            while ((message = in.readLine()) != null && connecte) {
                if (message.equalsIgnoreCase("/exit")) {
                    break;
                } else if (message.equalsIgnoreCase("/list")) {
                    envoyerListeUtilisateurs();
                } else if (message.startsWith("/")) {
                    out.println("Commande inconnue: " + message);
                } else {
                    String messageComplet = pseudo + ": " + message;
                    System.out.println(messageComplet);
                    serveur.diffuserMessage(messageComplet, this);
                }
            }
        } catch (SocketException e) {
            System.out.println("Client déconnecté brusquement: " + pseudo);
        } catch (IOException e) {
            System.err.println("Erreur avec le client " + pseudo + ": " + e.getMessage());
        } finally {
            fermer();
        }
    }

    public void envoyerMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    private void envoyerListeUtilisateurs() {
        out.println("=== Utilisateurs connectés ===");
        // Note: Dans une version avancée, on pourrait maintenir une liste des pseudos
        out.println("Fonctionnalité à implémenter...");
    }

    public void fermer() {
        connecte = false;
        
        if (pseudo != null) {
            String messageDeconnexion = pseudo + " a quitté le chat!";
            System.out.println(messageDeconnexion);
            serveur.diffuserMessage("SERVER: " + messageDeconnexion, this);
        }
        
        serveur.retirerClient(this);
        
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            System.err.println("Erreur lors de la fermeture des ressources client: " + e.getMessage());
        }
    }

    public boolean estConnecte() {
        return connecte;
    }

    public String getPseudo() {
        return pseudo;
    }
}