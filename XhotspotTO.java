package com.ltimindtree.knowledge;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan("com.ltimindtree")
@ComponentScan("com.ltimindtree.knowledge")
@RefreshScope
public class CKUseCaseChangeImpactAnalysisApplication {

	public static void main(String[] args) {
		SpringApplication.run(CKUseCaseChangeImpactAnalysisApplication.class, args);
	}

} //end of class CKUseCaseTestOptimizationApplication
