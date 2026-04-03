package cn.tdvb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class TdvbApplication {

    public static void main(String[] args) {
        SpringApplication.run(TdvbApplication.class, args);
    }
}

