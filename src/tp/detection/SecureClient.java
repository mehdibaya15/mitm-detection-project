package tp.detection;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class SecureClient {
    private static int seq = 0;
    private static final String SECRET_KEY = "MON_CLE_SECRETE_123";
    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);
        
        System.out.print("Connecter à (127.0.0.1): ");
        String ip = scanner.nextLine();
        if (ip.isEmpty()) ip = "127.0.0.1";
        
        System.out.print("Port (7000): ");
        String portStr = scanner.nextLine();
        int port = portStr.isEmpty() ? 7000 : Integer.parseInt(portStr);
        
        Socket socket = new Socket(ip, port);
        System.out.println("Connecté!");
        
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        
        while (true) {
            System.out.print("\nVous: ");
            String texte = scanner.nextLine();
            
            if (texte.equalsIgnoreCase("exit")) break;
            
            // Créer hash
            String dataToHash = seq + "|" + texte;
            String hash = simpleHash(dataToHash);
            
            // Message complet
            String message = seq + "|" + texte + "|" + hash;
            System.out.println("Envoi: " + message);
            
            // Envoyer
            out.println(message);
            
            // Lire réponse
            String reponse = in.readLine();
            if (reponse != null) {
                if (reponse.contains("ALERTE")) {
                    System.err.println("⚠️  " + reponse);
                } else {
                    System.out.println("Serveur: " + reponse);
                }
            }
            
            seq++;
        }
        
        scanner.close();
        socket.close();
        System.out.println("Déconnecté.");
    }
    
    private static String simpleHash(String input) {
    	String toHash = input + SECRET_KEY;
        int hash = toHash.hashCode();
        return Integer.toHexString(hash);
    }
}