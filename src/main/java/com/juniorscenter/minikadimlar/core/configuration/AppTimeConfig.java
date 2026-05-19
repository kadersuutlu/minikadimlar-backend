package com.juniorscenter.minikadimlar.core.configuration;

import com.juniorscenter.minikadimlar.core.utils.AppTime;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

import java.util.TimeZone;

@Configuration
public class AppTimeConfig {

    @PostConstruct
    public void setDefaultTimeZone() {
        TimeZone.setDefault(TimeZone.getTimeZone(AppTime.ZONE));
    }
}
