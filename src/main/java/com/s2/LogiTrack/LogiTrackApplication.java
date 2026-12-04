package com.s2.LogiTrack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
public class LogiTrackApplication {

	public static void main(String[] args) {
		SpringApplication.run(LogiTrackApplication.class, args);
		System.out.println("Funciona");
	}

	// Esta es la configuración de CORS que tenías en tu otra imagen
	@Configuration
	public static class MyConfiguration {

		@Bean
		public WebMvcConfigurer corsConfigurer() {
			return new WebMvcConfigurer() {
				@Override
				public void addCorsMappings(CorsRegistry registry) {
					registry.addMapping("/**")
							.allowedHeaders("HEAD", "GET", "POST", "DELETE", "PATCH", "PUT", "OPTIONS")
							.allowedMethods("HEAD", "GET", "POST", "DELETE", "PATCH", "PUT", "OPTIONS")
							.allowedOrigins("*"); // Añadido para permitir peticiones desde cualquier frontend
				}
			};
		}
	}
}