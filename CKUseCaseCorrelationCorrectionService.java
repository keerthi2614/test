package com.ltimindtree.knowledge;

import com.ltimindtree.knowledge.controller.CKUseCaseDefectResolutionAdvisoryController;
import com.ltimindtree.knowledge.service.CKUseCaseDefectResolutionAdvisoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@ActiveProfiles("test")
public class CKUseCaseDefectResolutionAdvisoryTests {

	@MockitoBean
	private RestTemplate restTemplate;

	@Autowired
	private CKUseCaseDefectResolutionAdvisoryApplication mainApplication;

	@Autowired
	private CKUseCaseDefectResolutionAdvisoryService ckUseCaseDefectResolutionAdvisoryService;

	@Autowired
	private CKUseCaseDefectResolutionAdvisoryController ckUseCaseDefectResolutionAdvisoryController;

	@Test
	void shouldLoadApplication() {
		assertThat(mainApplication).isNotNull();
	}

	@Test
	void contextLoads() {
		assertNotNull(ckUseCaseDefectResolutionAdvisoryController);
		assertNotNull(ckUseCaseDefectResolutionAdvisoryService);
	}

}
