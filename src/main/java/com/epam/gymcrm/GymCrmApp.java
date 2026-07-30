package com.epam.gymcrm;

import com.epam.gymcrm.config.AppConfig;
import com.epam.gymcrm.config.WebConfig;
import com.epam.gymcrm.exception.GlobalExceptionHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.Context;
import org.apache.catalina.Wrapper;
import org.apache.catalina.startup.Tomcat;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;

import java.nio.file.Files;

@Slf4j
public class GymCrmApp {

    public static void main(String[] args) throws Exception {
        int port = 8081;
        ClassLoader appClassLoader = GymCrmApp.class.getClassLoader();

        Tomcat tomcat = new Tomcat();
        tomcat.setPort(port);
        tomcat.getConnector();

        String baseDir = Files.createTempDirectory("gym-crm-tomcat").toAbsolutePath().toString();
        tomcat.setBaseDir(baseDir);

        Context context = tomcat.addContext("", baseDir);
        context.setParentClassLoader(appClassLoader);

        AnnotationConfigWebApplicationContext appContext = new AnnotationConfigWebApplicationContext();
        appContext.setClassLoader(appClassLoader);
        appContext.register(AppConfig.class, WebConfig.class, GlobalExceptionHandler.class);

        DispatcherServlet dispatcherServlet = new DispatcherServlet(appContext);
        Wrapper wrapper = Tomcat.addServlet(context, "dispatcher", dispatcherServlet);
        wrapper.setLoadOnStartup(1);
        wrapper.addMapping("/");

        tomcat.start();
        log.info("Gym CRM started on http://localhost:{}", port);
        tomcat.getServer().await();
    }
}
