package com.yunjivip.cloud.admin.test;

public class GeneratorTableMain {

    public static void main(String[] args) throws ClassNotFoundException {
        GeneratorTableFactory.generate(
                "127.0.0.1", 3306,
                "trans",
                "root", "yunji137"
        );
    }
}
