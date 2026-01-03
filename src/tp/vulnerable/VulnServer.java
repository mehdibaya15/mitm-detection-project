package tp.vulnerable;

import java.io.*;
import java.net.*;

public class VulnServer {
    public static void main(String[] args) {
        int port = 6000;
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("[V0] En écoute sur " + port);
            try (Socket c = server.accept()) {
                System.out.println("[V0] Client: " + c.getRemoteSocketAddress());
                BufferedReader in = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
                BufferedWriter out = new BufferedWriter(new OutputStreamWriter(c.getOutputStream(), "UTF-8"));
                
                String line;
                while ((line = in.readLine()) != null) {
                    out.write("ECHO:" + line + "\r\n");
                    out.flush();
                }
            }
        } catch (IOException e) {
            System.err.println("[V0] Erreur: " + e.getMessage());
        }
    }
}