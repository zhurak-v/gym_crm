package com.zhurakv.gym_crm.configurations.web;

import com.zhurakv.gym_crm.controllers.logging.TransactionLoggingFilter;
import org.apache.catalina.Context;
import org.apache.tomcat.util.descriptor.web.FilterDef;
import org.apache.tomcat.util.descriptor.web.FilterMap;
import org.apache.catalina.startup.Tomcat;
import org.springframework.context.ApplicationContext;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;

public class TomcatServer {

    private final Tomcat tomcat;

    public TomcatServer(final int port, final ApplicationContext parentContext) throws Exception {
        this.tomcat = new Tomcat();
        this.tomcat.setPort(port);
        this.tomcat.setBaseDir("tomcat");

        final Context context = this.tomcat.addContext(
                "",
                System.getProperty("java.io.tmpdir")
        );

        final FilterDef filterDef = new FilterDef();
        filterDef.setFilterName("transactionLoggingFilter");
        filterDef.setFilter(new TransactionLoggingFilter());
        context.addFilterDef(filterDef);
        final FilterMap filterMap = new FilterMap();
        filterMap.setFilterName("transactionLoggingFilter");
        filterMap.addURLPattern("/*");
        context.addFilterMap(filterMap);

        final AnnotationConfigWebApplicationContext applicationContext =
                new AnnotationConfigWebApplicationContext();

        applicationContext.setParent(parentContext);
        applicationContext.register(WebConfiguration.class);

        final DispatcherServlet dispatcherServlet =
                new DispatcherServlet(applicationContext);

        Tomcat.addServlet(context, "dispatcherServlet", dispatcherServlet);
        context.addServletMappingDecoded("/", "dispatcherServlet");

        this.tomcat.getConnector();
    }

    public void start() throws Exception {
        this.tomcat.start();
        this.tomcat.getServer().await();
    }

}
