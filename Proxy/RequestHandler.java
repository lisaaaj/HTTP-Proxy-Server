package Proxy;

import java.io.*;
import java.net.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.SecureRandom;

public class RequestHandler extends Thread {

    private Socket clientSocket;
    private InputStream inFromClient;
    private OutputStream outToClient;
    private ProxyServer server;

    public RequestHandler(Socket clientSocket, ProxyServer proxyServer) {
        this.clientSocket = clientSocket;
        this.server = proxyServer;

        try {
            inFromClient = clientSocket.getInputStream();
            outToClient = clientSocket.getOutputStream();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        try {
            BufferedReader reader =
                    new BufferedReader(new InputStreamReader(inFromClient));

            // ✅ NO TIMEOUT while reading request line
            String requestLine = reader.readLine();

            if (requestLine == null) {
                clientSocket.close();
                return;
            }

            System.out.println("----- Browser Request -----");
            System.out.println(requestLine);

            // ✅ Ignore CONNECT cleanly
            if (requestLine.startsWith("CONNECT")) {
                System.out.println("Ignoring CONNECT request");
                clientSocket.close();
                return;
            }

            if (!requestLine.startsWith("GET")) {
                System.out.println("Unsupported request type");
                clientSocket.close();
                return;
            }

            // Now safe to discard headers
            String line;
            while ((line = reader.readLine()) != null && !line.isEmpty()) {}

            String[] parts = requestLine.split(" ");
            String url = parts[1];

            String browserIP = clientSocket.getInetAddress().getHostAddress();
            server.writeLog(browserIP + " " + url);

            URL parsedUrl = new URL(url);
            String host = parsedUrl.getHost();
            String path = parsedUrl.getPath();
            if (path == null || path.isEmpty()) path = "/";

            System.out.println("Host: " + host);
            System.out.println("Path: " + path);

            String cachedFile = server.getCache(url);
            if (cachedFile != null) {
                System.out.println("CACHE HIT");
                sendCachedInfoToClient(cachedFile);
                return;
            }

            System.out.println("CACHE MISS");

            String cacheFileName = "cached/" + generateRandomFileName() + ".dat";
            FileOutputStream cacheOut = new FileOutputStream(cacheFileName);

            Socket webSocket = new Socket(host, 80);
            webSocket.setSoTimeout(5000);

            BufferedWriter serverWriter =
                    new BufferedWriter(
                            new OutputStreamWriter(webSocket.getOutputStream()));

            serverWriter.write("GET " + path + " HTTP/1.0\r\n");
            serverWriter.write("Host: " + host + "\r\n");
            serverWriter.write("Connection: close\r\n");
            serverWriter.write("\r\n");
            serverWriter.flush();

            InputStream inFromServer = webSocket.getInputStream();
            byte[] buffer = new byte[4096];
            int bytesRead;

            while ((bytesRead = inFromServer.read(buffer)) != -1) {
                outToClient.write(buffer, 0, bytesRead);
                cacheOut.write(buffer, 0, bytesRead);
            }

            outToClient.flush();
            cacheOut.close();

            server.putCache(url, cacheFileName);

            inFromServer.close();
            webSocket.close();
            clientSocket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sendCachedInfoToClient(String fileName) {
        try {
            byte[] bytes = Files.readAllBytes(Paths.get(fileName));
            outToClient.write(bytes);
            outToClient.flush();
            clientSocket.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String generateRandomFileName() {
        String chars =
                "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
        SecureRandom r = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++)
            sb.append(chars.charAt(r.nextInt(chars.length())));
        return sb.toString();
    }
}
