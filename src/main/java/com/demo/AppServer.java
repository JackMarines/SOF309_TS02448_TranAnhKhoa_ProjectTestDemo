package com.demo;

import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.core.StandardContext;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

import java.io.File;

/**
 * Khoi dong Embedded Tomcat tren cong 8080 (khong can cai dat Tomcat ngoai).
 * Chay bang: mvn exec:java hoac Run truc tiep ham main().
 */
public class AppServer {
    public static void main(String[] args) throws Exception {
        String webappDir = new File("src/main/webapp").getAbsolutePath();
        String classesDir = new File("target/classes").getAbsolutePath();

        Tomcat tomcat = new Tomcat();
        tomcat.setPort(8080);
        tomcat.getConnector();

        StandardContext ctx = (StandardContext) tomcat.addWebapp("", webappDir);
        ctx.setParentClassLoader(AppServer.class.getClassLoader());
        WebResourceRoot resources = new StandardRoot(ctx);
        resources.addPreResources(new DirResourceSet(resources, "/WEB-INF/classes", classesDir, "/"));
        ctx.setResources(resources);

        tomcat.start();
        System.out.println("====================================================");
        System.out.println("Mini Shop Servlet-JSP dang chay tai: http://localhost:8080");
        System.out.println("Tai khoan mau: admin / Admin@123 | sinhvien / Sv@12345");
        System.out.println("====================================================");
        tomcat.getServer().await();
    }
}
