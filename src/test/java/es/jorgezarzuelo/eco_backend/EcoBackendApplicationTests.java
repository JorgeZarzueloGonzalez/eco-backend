package es.jorgezarzuelo.eco_backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@AutoConfigureMockMvc
class EcoBackendApplicationTests {

	@Autowired
	private MockMvcTester mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void unknownTrackReturns404(){
		var request = mockMvc.get().uri("/api/tracks/999999999");
		assertThat(request).hasStatus(HttpStatus.NOT_FOUND);
	}
}
