package de.vzg.reposis.tools.mycore;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MyCoReRestConfig {

    @Bean
    @Qualifier("v1Service")
    public MyCoReRestClient myCoReRestServiceV1() {
        return new MyCoReRestClient("v1");
    }

    @Bean
    @Qualifier("v2Service")
    public MyCoReRestClient myCoReRestServiceV2() {
        return new MyCoReRestClient("v2");
    }
}