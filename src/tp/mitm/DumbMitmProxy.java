package tp.mitm;

import java.io.*;
import java.net.*;

public class DumbMitmProxy {
    public static void main(String[] args) throws Exception {
        int listenPort = 6001;
        String targetHost = "127.0.0.1";
        int targetPort = 6000;
        
        try (ServerSocket proxy = new ServerSocket(listenPort)) {
            System.out.println("[MITM] Proxy sur " + listenPort + " -> " + targetHost + ":" + targetPort);
            
            try (Socket client = proxy.accept();
                 Socket server = new Socket(targetHost, targetPort)) {
                
                Thread t1 = new Thread(() -> pipeWithTamper(client, server));
                Thread t2 = new Thread(() -> pipe(server, client));
                t1.start(); t2.start();
                t1.join(); t2.join();
            }
        }
    }
    
    static void pipe(Socket inSock, Socket outSock) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(inSock.getInputStream(), "UTF-8"));
             BufferedWriter out = new BufferedWriter(new OutputStreamWriter(outSock.getOutputStream(), "UTF-8"))) {
            String line;
            while ((line = in.readLine()) != null) {
                out.write(line + "\r\n");
                out.flush();
            }
        } catch (IOException ignore) {}
    }
    
    static void pipeWithTamper(Socket inSock, Socket outSock) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(inSock.getInputStream(), "UTF-8"));
             BufferedWriter out = new BufferedWriter(new OutputStreamWriter(outSock.getOutputStream(), "UTF-8"))) {
            String line;
            while ((line = in.readLine()) != null) {
                String tampered = line.replaceAll("\\b\\w+\\b", "*****");
                out.write(tampered + "\r\n");
                out.flush();
                System.out.println("[MITM] Altéré: '" + line + "' -> '" + tampered + "'");
            }
        } catch (IOException ignore) {}
    }
}