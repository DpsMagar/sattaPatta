package com.sattaPatta.Config;

import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private static final String UPLOAD_DIR = "src/main/resources/static/images/uploads";

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(new ItemCategoryConverter());
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path uploadPath = Paths.get(System.getProperty("user.dir"), UPLOAD_DIR);
        String uploadLocation = uploadPath.toUri().toString();

        registry.addResourceHandler("/images/uploads/**")
                .addResourceLocations(uploadLocation);
    }
}
