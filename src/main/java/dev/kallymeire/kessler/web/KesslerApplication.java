package dev.kallymeire.kessler.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "dev.kallymeire.kessler")
public class KesslerApplication {

    public static void main(String[] args) {
        SpringApplication.run(KesslerApplication.class, args);
    }
}
