package com.ltimindtree.knowledge;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan("com.ltimindtree")
@ComponentScan("com.ltimindtree.knowledge")
public class CKUseCaseDefectResolutionAdvisoryApplication {

	public static void main(String[] args) {
		SpringApplication.run(CKUseCaseDefectResolutionAdvisoryApplication.class, args);
	}

}// end of class CKUseCaseTestOptimizationApplication
