package com.nexts.global.nexts_field_management_system.iam_authentication_service;

import org.springframework.stereotype.Component;
import org.springframework.web.method.ControllerAdviceBean;
import org.springframework.web.servlet.DispatcherServlet;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class Debugger {

    @PostConstruct
    public void logSpringVersion() {
        try {
            Package pkg = ControllerAdviceBean.class.getPackage();
            String location = ControllerAdviceBean.class.getProtectionDomain()
                    .getCodeSource()
                    .getLocation()
                    .toString();

            log.info("Spring Web package version: {}", pkg.getImplementationVersion());
            log.info("Spring Web loaded from: {}", location);
        } catch (Exception e) {
            log.error("Could not determine Spring Web version", e);
        }
    }

    @PostConstruct
    public void logSpringWebMvcVersion() {
        try {
            Package pkg = DispatcherServlet.class.getPackage();
            String location = DispatcherServlet.class.getProtectionDomain()
                    .getCodeSource()
                    .getLocation()
                    .toString();

            log.info("Spring WebMVC package version: {}", pkg.getImplementationVersion());
            log.info("Spring WebMVC loaded from: {}", location);
        } catch (Exception e) {
            log.error("Could not determine Spring WebMVC version", e);
        }
    }
}
