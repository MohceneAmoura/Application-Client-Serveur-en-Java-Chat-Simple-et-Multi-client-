//C:\Users\aimen\Desktop\TP2_Chat_Client_Serveur\src\chat_simple\ClientSimple.java
package chat_simple;

import java.io.*;
import java.net.*;
import java.util.Scanner;

/**
 * Client pour le chat simple
 * Permet à l'utilisateur d'envoyer des messages au serveur
 */
public class ClientSimple {
    private static final String SERVEUR_HOST = "localhost";
    private static final int SERVEUR_PORT = 12345;
    
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private Scanner scanner;

    public ClientSimple() {
        this.scanner = new Scanner(System.in);
    }

    public void demarrer() {
        try {
            // Connexion au serveur
            socket = new Socket(SERVEUR_HOST, SERVEUR_PORT);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            
            System.out.println("Connecté au serveur " + SERVEUR_HOST + ":" + SERVEUR_PORT);
            
            // Démarrer un thread pour écouter les messages du serveur
            Thread ecouteThread = new Thread(this::ecouterMessages);
            ecouteThread.start();
            
            // Boucle principale pour envoyer des messages
            envoyerMessages();
            
        } catch (UnknownHostException e) {
            System.err.println("Serveur inconnu: " + e.getMessage());
        } catch (ConnectException e) {
            System.err.println("Connexion refusée. Vérifiez que le serveur est démarré.");
        } catch (IOException e) {
            System.err.println("Erreur de connexion: " + e.getMessage());
        } finally {
            fermerConnexion();
        }
    }

    private void ecouterMessages() {
        try {
            String message;
            while ((message = in.readLine()) != null) {
                System.out.println(message);
            }
        } catch (IOException e) {
            if (!socket.isClosed()) {
                System.err.println("Erreur lors de la lecture des messages: " + e.getMessage());
            }
        }
    }

    private void envoyerMessages() {
        System.out.println("Tapez vos messages (tapez '/exit' ou 'bye' pour quitter):");
        
        while (true) {
            String message = scanner.nextLine();
            
            if (message.equalsIgnoreCase("/exit") || message.equalsIgnoreCase("bye")) {
                out.println(message);
                break;
            }
            
            out.println(message);
        }
    }

    private void fermerConnexion() {
        try {
            if (out != null) out.close();
            if (in != null) in.close();
            if (socket != null) socket.close();
            if (scanner != null) scanner.close();
        } catch (IOException e) {
            System.err.println("Erreur lors de la fermeture des ressources: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        ClientSimple client = new ClientSimple();
        client.demarrer();
    }
}