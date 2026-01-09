package project.meteo_sphere;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching

public class MeteoSphereApplication {

    public static void main(String[] args) {

        SpringApplication.run(MeteoSphereApplication.class, args);

    }

}
