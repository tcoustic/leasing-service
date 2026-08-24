package dev.tcoustic.leasing;

import org.springframework.boot.SpringApplication;

public class TestLeasingApplication {

    public static void main(String[] args) {
        SpringApplication.from(LeasingApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
