package es.jorgezarzuelo.eco_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class EcoBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(EcoBackendApplication.class, args);
	}

}
