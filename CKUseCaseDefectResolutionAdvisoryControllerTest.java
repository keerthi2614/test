package com.ltimindtree.knowledge;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.RestTemplate;

@SpringBootTest
@ActiveProfiles("test")
public class CKUseCaseChangeImpactAnalysisApplicationTest {

	@Autowired
	private CKUseCaseChangeImpactAnalysisApplication mainApplication;

	@MockitoBean
	private RestTemplate restTemplate;

	@Test
	void shouldLoadApplication() {
		assertThat(mainApplication).isNotNull();
	}

}
