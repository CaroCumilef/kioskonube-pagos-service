package cl.kioskonube.pagos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class KioskonubePagosServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(KioskonubePagosServiceApplication.class, args);
    }
}
