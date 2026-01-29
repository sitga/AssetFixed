package com.company.assetfixed;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class AssetFixedApplication {
  public static void main(String[] args) {
    SpringApplication.run(AssetFixedApplication.class, args);
  }
}
