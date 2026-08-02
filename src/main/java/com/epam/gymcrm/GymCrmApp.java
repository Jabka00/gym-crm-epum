package com.epam.gymcrm;

import com.epam.gymcrm.config.WebAppInitializer;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.springframework.web.SpringServletContainerInitializer;

import java.io.InputStream;
import java.nio.file.Files;
import java.util.Properties;
import java.util.Set;

public class GymCrmApp {

    public static void main(String[] args) throws Exception {
        Properties props = loadProperties();
        int port = Integer.parseInt(props.getProperty("server.port"));
        String baseDirPrefix = props.getProperty("server.tomcat.basedir-prefix");

        Tomcat tomcat = new Tomcat();
        tomcat.setPort(port);
        tomcat.getConnector();

        String baseDir = Files.createTempDirectory(baseDirPrefix).toAbsolutePath().toString();
        tomcat.setBaseDir(baseDir);

        Context context = tomcat.addContext("", baseDir);
        context.setParentClassLoader(GymCrmApp.class.getClassLoader());
        context.addServletContainerInitializer(
                new SpringServletContainerInitializer(),
                Set.of(WebAppInitializer.class)
        );

        tomcat.start();
        tomcat.getServer().await();
    }

    private static Properties loadProperties() throws Exception {
        Properties props = new Properties();
        try (InputStream in = GymCrmApp.class.getClassLoader().getResourceAsStream("application.properties")) {
            props.load(in);
        }
        return props;
    }
}
