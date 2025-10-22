package com.example.demo.iso;

import java.io.InputStream;

import org.jpos.iso.ISOException;
import org.jpos.iso.ISOPackager;
import org.jpos.iso.packager.GenericPackager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PackagerConfig {
	
    @Value("${iso.packager}")
    private String packagerPath;

    @Bean
    public ISOPackager isoPackager() throws Exception {
        // packagerPath relatif ke resources (classpath)
        return new GenericPackager(getClass().getClassLoader().getResourceAsStream(packagerPath));
    }
}
