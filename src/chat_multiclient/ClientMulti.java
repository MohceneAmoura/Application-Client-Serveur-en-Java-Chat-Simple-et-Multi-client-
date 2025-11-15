//C:\Users\aimen\Desktop\TP2_Chat_Client_Serveur\src\chat_multiclient\ClientMulti.java
package chat_multiclient;

import java.io.*;
import java.net.*;
import java.util.Scanner;

/**
 * Client pour le chat multi-client
 */
public class ClientMulti {
    private static final String SERVEUR_HOST = "localhost";
    private static final int SERVEUR_PORT = 12346;
    
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private Scanner scanner;
    private boolean connecte;

    public ClientMulti() {
        this.scanner = new Scanner(System.in);
        this.connecte = false;
    }

    public void demarrer() {
        try {
            socket = new Socket(SERVEUR_HOST, SERVEUR_PORT);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            connecte = true;

            System.out.println("Connecté au serveur de chat multi-client");
            
            // Thread pour écouter les messages du serveur
            Thread ecouteThread = new Thread(this::ecouterMessages);
            ecouteThread.setDaemon(true);
            ecouteThread.start();
            
            // Boucle d'envoi de messages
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
            if (connecte) {
                System.err.println("Erreur de lecture: " + e.getMessage());
            }
        } finally {
            connecte = false;
            System.out.println("Déconnecté du serveur.");
        }
    }

    private void envoyerMessages() {
        while (connecte) {
            String message = scanner.nextLine();
            
            if (!connecte) break;
            
            if (message.equalsIgnoreCase("/exit")) {
                out.println("/exit");
                break;
            } else {
                out.println(message);
            }
        }
    }

    private void fermerConnexion() {
        connecte = false;
        try {
            if (out != null) out.close();
            if (in != null) in.close();
            if (socket != null) socket.close();
            if (scanner != null) scanner.close();
        } catch (IOException e) {
            System.err.println("Erreur lors de la fermeture: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        ClientMulti client = new ClientMulti();
        client.demarrer();
    }
}