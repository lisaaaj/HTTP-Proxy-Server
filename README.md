# HTTP Proxy Server

## Overview
This is a simple multi-threaded HTTP proxy server written in Java.  
It forwards HTTP GET requests from a browser to the target server, caches responses on disk, and logs requests.  
HTTPS (CONNECT) requests are ignored.

## Requirements
- Java 8 or higher
- Firefox (recommended for testing)
- Windows/PowerShell users: Use `curl.exe` to test proxy

## Running the Proxy
1. Compile the Java files:
   ```bash
   javac ProxyServer.java RequestHandler.java
   java Proxy.ProxyServer 8080
Run the proxy server on a chosen port (e.g., 8080):

   
The terminal will display connection logs as browsers connect.
Configure your browser to use the proxy:
Host: localhost
Port: 8080
Use HTTP proxy for all protocols
Browse websites in the browser. Requests will be logged in log.txt and cached in the cached/ folder.

Notes
Only HTTP GET requests are supported.
HTTPS requests (CONNECT) are ignored.
Cache filenames are randomly generated for disk storage.
To properly test caching, use multiple browsers or clear the browser cache.
On Windows, PowerShell aliases curl to Invoke-WebRequest. Use curl.exe for testing:

curl.exe -x localhost:8080 http://example.com


File Structure
Proxy/
├── ProxyServer.java
├── RequestHandler.java
├── cached/       # Stores cached content (auto-generated)
└── log.txt       # Stores request logs (auto-generated)
