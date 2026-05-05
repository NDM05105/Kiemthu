package com.travel.demo.config;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CloudinaryConfig {
    @Bean
    public Cloudinary cloudinary() {
        return new Cloudinary(ObjectUtils.asMap(
                "cloud_name", "dkfbwiqyw",
                "api_key", "189315243197418",
                "api_secret", "mNrZGhQL4BjrOkP8eEKOK2qwjSQ",
                "secure", true));
    }

}
