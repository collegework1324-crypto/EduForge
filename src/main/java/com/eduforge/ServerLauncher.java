package com.eduforge;

import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;

import java.io.File;

public class ServerLauncher {

    public static void main(String[] args) throws Exception {
        int port = 8080;
        String portEnv = System.getenv("PORT");
        if (portEnv != null && !portEnv.trim().isEmpty()) {
            try {
                port = Integer.parseInt(portEnv.trim());
            } catch (NumberFormatException ignored) {}
        } else if (System.getProperty("server.port") != null) {
            try {
                port = Integer.parseInt(System.getProperty("server.port").trim());
            } catch (NumberFormatException ignored) {}
        } else if (args.length > 0) {
            try { port = Integer.parseInt(args[0]); } catch (NumberFormatException ignored) {}
        }

        Tomcat tomcat = new Tomcat();
        tomcat.setPort(port);
        tomcat.getConnector(); // Initialize default connector

        File webappDir = new File("src/main/webapp");
        if (!webappDir.exists()) {
            webappDir = new File("webapp");
        }
        if (!webappDir.exists()) {
            webappDir = new File("target/classes");
        }
        String webappDirLocation = webappDir.getAbsolutePath();
        Context ctx = tomcat.addWebapp("", webappDirLocation);

        System.out.println("=================================================================");
        System.out.println("                     EDUFORGE WEB PLATFORM                       ");
        System.out.println("                Learn • Practice • Master                        ");
        System.out.println("=================================================================");
        System.out.println(" Server starting on port: " + port);
        System.out.println(" Web root: " + webappDirLocation);
        System.out.println("=================================================================");

        tomcat.start();
        tomcat.getServer().await();
    }
}
