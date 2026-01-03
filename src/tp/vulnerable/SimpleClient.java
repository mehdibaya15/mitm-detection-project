package tp.vulnerable;

import java.io.*;
import java.net.*;

public class SimpleClient {
    public static void main(String[] args) throws Exception {
        try (Socket s = new Socket("127.0.0.1", 6001);
             BufferedReader console = new BufferedReader(new InputStreamReader(System.in, "UTF-8"));
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), "UTF-8"));
             BufferedWriter out = new BufferedWriter(new OutputStreamWriter(s.getOutputStream(), "UTF-8"))) {
            
            System.out.print("Tapez (exit pour quitter) > ");
            for (String line; (line = console.readLine()) != null;) {
                if ("exit".equalsIgnoreCase(line)) break;
                out.write(line + "\r\n");
                out.flush();
                System.out.println("SERVEUR: " + in.readLine());
                System.out.print("> ");
            }
        }
    }
}