package com.example.tcpsvc.tcp;

import com.example.tcpsvc.dto.TrackerMessageParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final Logger log = LoggerFactory.getLogger(ClientHandler.class);
    private final Socket socket;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (Socket s = socket;
             InputStream is = s.getInputStream();
             OutputStream os = s.getOutputStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(is));
             BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os))) {

            // Lecture simple ; on lit une ligne ou tout ce qui est disponible
            String line;
            // On lit jusqu'à EOF ou fermeture ; certains trackers envoient CRLF
            while ((line = reader.readLine()) != null) {
                log.info("Received from {}: {}", s.getRemoteSocketAddress(), line);
                // parser simple
                TrackerMessageParser.ParsedMessage parsed = TrackerMessageParser.parse(line);
                if (parsed != null && "LK".equalsIgnoreCase(parsed.getCommand())) {
                    // réponse attendue : [3G*<imei>*00D*LK,OK]
                    String response = String.format("[3G*%s*00D*LK,OK]\r\n", parsed.getImei());
                    writer.write(response);
                    writer.flush();
                    log.info("Replied to {}: {}", s.getRemoteSocketAddress(), response.trim());
                } else {
                    // Option : renvoyer un ACK générique ou ignorer
                    String fallback = "UNKNOWN\r\n";
                    writer.write(fallback);
                    writer.flush();
                    log.info("Replied fallback to {}: {}", s.getRemoteSocketAddress(), fallback.trim());
                }
                // Selon protocole, on peut choisir de garder la connexion ouverte ou la fermer.
                // Ici on continue la boucle (le device peut envoyer plusieurs trames).
            }
        } catch (IOException e) {
            log.warn("Connection closed with {} ({}).", socket.getRemoteSocketAddress(), e.getMessage());
        }
    }
}
