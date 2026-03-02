package com.right.digits.framework.java.functional.phmg.appn;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RightDigitsJavaFunctionalPgmgMicroServiceApplication {

    public static void main(String[] args) {

        SFTPClient.callSFTPServer();

        SpringApplication.run(RightDigitsJavaFunctionalPgmgMicroServiceApplication.class, args);
    }

}
