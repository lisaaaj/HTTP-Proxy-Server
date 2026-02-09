package Proxy;

import java.io.File;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;



public class ProxyServer {

	//cache is a Map: the key is the URL and the value is the file name of the file that stores the cached content
	Map<String, String> cache;
	
	ServerSocket proxySocket;

	String logFileName = "log.txt";

	public static void main(String[] args) {
		new ProxyServer().startServer(Integer.parseInt(args[0]));
	}

void startServer(int proxyPort) {

    try {
        // Open a server socket to listen for browser connections
        proxySocket = new ServerSocket(proxyPort);
        System.out.println("Proxy server listening on port " + proxyPort);

        // Thread-safe in-memory map: URL → cached file name
        cache = new ConcurrentHashMap<>();

        // Create directory to store cached files
        File cacheDir = new File("cached");
        if (!cacheDir.exists() || !cacheDir.isDirectory()) {
            cacheDir.mkdirs();
        }

        // Continuously accept client connections
        while (true) {
            // Wait for a browser to connect
            Socket clientSocket = proxySocket.accept();
            System.out.println("New client connected: " +
                    clientSocket.getInetAddress());

            // Create a new thread to handle this client
            RequestHandler handler = new RequestHandler(clientSocket, this);

            // Start the thread
            handler.start();
        }

    } catch (IOException e) {
        e.printStackTrace();
    }
}

	public String getCache(String hashcode) {
		return cache.get(hashcode);
	}

	public void putCache(String hashcode, String fileName) {
		cache.put(hashcode, fileName);
	}

	public synchronized void writeLog(String info) {
        try {
            String timeStamp =
                    new SimpleDateFormat("MMM dd yyyy HH:mm:ss")
                            .format(new Date());

            String logLine = timeStamp + " " + info + "\n";

            Files.write(
                    Paths.get(logFileName),
                    logLine.getBytes(),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}

