package com.example.tcpsvc.tcp;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

//import javax.annotation.PostConstruct;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
public class TcpServer {
    private final Logger log = LoggerFactory.getLogger(TcpServer.class);

    @Value("${tcp.port:5008}")
    private int port;

    @Value("${tcp.backlog:50}")
    private int backlog;

    private ServerSocket serverSocket;
    private final ExecutorService workerPool = Executors.newCachedThreadPool();
    private volatile boolean running = true;

    @PostConstruct
    public void start() {
        workerPool.submit(() -> {
            try {
                serverSocket = new ServerSocket(port, backlog);
                log.info("TCP server started on port {}", port);
                while (running && !serverSocket.isClosed()) {
                    try {
                        Socket socket = serverSocket.accept();
                        log.debug("Accepted connection from {}", socket.getRemoteSocketAddress());
                        workerPool.submit(new ClientHandler(socket));
                    } catch (IOException e) {
                        if (running) {
                            log.error("Error accepting connection", e);
                        }
                    }
                }
            } catch (IOException e) {
                log.error("Cannot start TCP server on port " + port, e);
            }
        });
    }

    @PreDestroy
    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            workerPool.shutdownNow();
            log.info("TCP server stopped");
        } catch (IOException e) {
            log.error("Error closing server socket", e);
        }
    }
}
