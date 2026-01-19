package vn.edu.doanhnguyen.securedocs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@ConfigurationPropertiesScan
@SpringBootApplication
public class SecureDocumentSystemApplication {
	public static void main(String[] args) {
		SpringApplication.run(SecureDocumentSystemApplication.class, args);
	}
}
