package org.example.api;

import org.example.persistence.UrlMappingDocument;
import org.example.service.TinyUrlService;
import org.example.service.UrlNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TinyUrlController.class)
class TinyUrlControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TinyUrlService tinyUrlService;

    @Test
    void shouldCreateTinyUrlForValidRequest() throws Exception {
        UrlMappingDocument saved = new UrlMappingDocument(
                "abc1234",
                "https://example.com/very/long/path",
                42L,
                1_700_000_000_000L
        );
        given(tinyUrlService.createMapping("https://example.com/very/long/path")).willReturn(saved);

        mockMvc.perform(post("/api/tiny-url")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"url":"https://example.com/very/long/path"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("abc1234"))
                .andExpect(jsonPath("$.shortUrl").value("http://localhost:8080/abc1234"))
                .andExpect(jsonPath("$.originalUrl").value("https://example.com/very/long/path"))
                .andExpect(jsonPath("$.createdAtMillis").value(1_700_000_000_000L));
    }

    @Test
    void shouldReturnBadRequestForBlankUrl() throws Exception {
        mockMvc.perform(post("/api/tiny-url")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"url":" "}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRedirectToOriginalUrlForKnownCode() throws Exception {
        UrlMappingDocument mapping = new UrlMappingDocument(
                "abc1234",
                "https://example.com/target",
                55L,
                1_700_000_100_000L
        );
        given(tinyUrlService.findByCode("abc1234")).willReturn(mapping);

        mockMvc.perform(get("/abc1234"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "https://example.com/target"));
    }

    @Test
    void shouldReturnNotFoundForUnknownCode() throws Exception {
        given(tinyUrlService.findByCode("missing")).willThrow(new UrlNotFoundException("missing"));

        mockMvc.perform(get("/missing"))
                .andExpect(status().isNotFound());
    }
}
