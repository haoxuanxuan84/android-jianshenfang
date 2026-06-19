package com.example.jianshenfang_server;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.jianshenfang_server.mapper")
public class JianshenfangServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(JianshenfangServerApplication.class, args);
    }

}
