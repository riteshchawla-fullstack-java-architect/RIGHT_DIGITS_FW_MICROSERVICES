package com.right.digits.framework.java.functional.phmg.appn;

import org.springframework.boot.SpringApplication;

public class TestRightDigitsJavaFunctionalPgmgMicroServiceApplication {

    public static void main(String[] args) {
        SpringApplication.from(RightDigitsJavaFunctionalPgmgMicroServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
