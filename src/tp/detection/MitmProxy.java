package tp.detection;

import java.io.*;
import java.net.*;

public class MitmProxy {
    public static void main(String[] args) throws IOException {
        System.out.println("=== PROXY MITM ===");
        System.out.println("Écoute port 7001 → Redirige port 7000\n");
        
        ServerSocket proxy = new ServerSocket(7001);
        Socket client = proxy.accept();
        Socket server = new Socket("127.0.0.1", 7000);
        
        System.out.println("✓ Client connecté via proxy!");
        
        // Client → Serveur (avec attaque)
        new Thread(() -> {
            try {
                BufferedReader clientIn = new BufferedReader(new InputStreamReader(client.getInputStream()));
                PrintWriter serverOut = new PrintWriter(server.getOutputStream(), true);
                
                String line;
                while ((line = clientIn.readLine()) != null) {
                    System.out.println("Client → " + line);
                    
                    // Séparer les parties
                    String[] parts = line.split("\\|");
                    
                    if (parts.length == 3) {
                        int seq = Integer.parseInt(parts[0]);
                        String texte = parts[1];
                        String originalHash = parts[2];
                        
                        // Attaque: modifier le texte
                        String texteModifie = texte + "_HACKED";
                        
                        // Recréer le message modifié
                        String fakeMessage = seq + "|" + texteModifie + "|" + originalHash;
                        
                        System.out.println("⚠️  Modifié en: " + fakeMessage);
                        serverOut.println(fakeMessage);
                    } else {
                        serverOut.println(line);
                    }
                }
            } catch (Exception e) {
                System.out.println("Erreur client→serveur");
            }
        }).start();
        
        // Serveur → Client
        new Thread(() -> {
            try {
                BufferedReader serverIn = new BufferedReader(new InputStreamReader(server.getInputStream()));
                PrintWriter clientOut = new PrintWriter(client.getOutputStream(), true);
                
                String line;
                while ((line = serverIn.readLine()) != null) {
                    System.out.println("Serveur → " + line);
                    clientOut.println(line);
                }
            } catch (Exception e) {
                System.out.println("Erreur serveur→client");
            }
        }).start();
    }
}