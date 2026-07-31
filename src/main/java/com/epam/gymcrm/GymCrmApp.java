package com.epam.gymcrm;

import com.epam.gymcrm.config.AppConfig;
import com.epam.gymcrm.config.WebConfig;
import com.epam.gymcrm.exception.GlobalExceptionHandler;
import org.apache.catalina.Context;
import org.apache.catalina.Wrapper;
import org.apache.catalina.startup.Tomcat;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;

import java.io.InputStream;
import java.nio.file.Files;
import java.util.Properties;

public class GymCrmApp {

    public static void main(String[] args) throws Exception {
        Properties props = loadProperties();
        int port = Integer.parseInt(props.getProperty("server.port"));
        String baseDirPrefix = props.getProperty("server.tomcat.basedir-prefix");
        String servletName = props.getProperty("server.servlet.name");
        String servletMapping = props.getProperty("server.servlet.mapping");

        ClassLoader appClassLoader = GymCrmApp.class.getClassLoader();

        Tomcat tomcat = new Tomcat();
        tomcat.setPort(port);
        tomcat.getConnector();

        String baseDir = Files.createTempDirectory(baseDirPrefix).toAbsolutePath().toString();
        tomcat.setBaseDir(baseDir);

        Context context = tomcat.addContext("", baseDir);
        context.setParentClassLoader(appClassLoader);

        AnnotationConfigWebApplicationContext appContext = new AnnotationConfigWebApplicationContext();
        appContext.setClassLoader(appClassLoader);
        appContext.register(AppConfig.class, WebConfig.class, GlobalExceptionHandler.class);

        DispatcherServlet dispatcherServlet = new DispatcherServlet(appContext);
        Wrapper wrapper = Tomcat.addServlet(context, servletName, dispatcherServlet);
        wrapper.setLoadOnStartup(1);
        wrapper.addMapping(servletMapping);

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
