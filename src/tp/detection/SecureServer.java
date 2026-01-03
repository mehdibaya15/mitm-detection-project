package tp.detection;

import java.io.*;
import java.net.*;

public class SecureServer {
	private static final String SECRET_KEY = "MON_CLE_SECRETE_123";
    public static void main(String[] args) throws IOException {
        ServerSocket server = new ServerSocket(7000);
        System.out.println("Serveur prêt (port 7000)");
        
        Socket client = server.accept();
        System.out.println("Client connecté!");
        
        BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
        PrintWriter out = new PrintWriter(client.getOutputStream(), true);
        
        while (true) {
            String message = in.readLine();
            if (message == null) break;
            
            System.out.println("Reçu: " + message);
            
            // Format: SEQ|DATA|HASH
            String[] parts = message.split("\\|");
            
            if (parts.length != 3) {
                out.println("ERREUR: Format");
                continue;
            }
            
            int seq = Integer.parseInt(parts[0]);
            String data = parts[1];
            String hashRecu = parts[2];
            
            // Vérifier hash
            String dataToHash = seq + "|" + data;
            String hashCorrect = simpleHash(dataToHash);
            
            if (!hashCorrect.equals(hashRecu)) {
                out.println("ALERTE: Hash invalide - Message modifié!");
                System.err.println("⚠️  MITM détecté!");
            } else {
                out.println("OK: " + data);
            }
        }
        
        client.close();
        server.close();
    }
    
    private static String simpleHash(String input) {
    	String toHash = input + SECRET_KEY;
        int hash = toHash.hashCode();
        return Integer.toHexString(hash);
    }
}