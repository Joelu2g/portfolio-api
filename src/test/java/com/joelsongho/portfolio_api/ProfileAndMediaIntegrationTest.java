package com.joelsongho.portfolio_api;

import com.joelsongho.portfolio_api.media.service.MediaStorageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ProfileAndMediaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private MediaStorageService mediaStorageService;

    private static final String SAMPLE_PROFILE_PAYLOAD = """
            {
              "fullName": "Armel Joël Songho",
              "titleFr": "Développeur Full-Stack & Analyste",
              "titleEn": "Full-Stack Developer & Analyst",
              "bioFr": "Bio en français.",
              "bioEn": "Bio in English.",
              "location": "Dschang, Cameroun",
              "availabilityStatus": "OPEN_TO_OPPORTUNITIES",
              "emailPublic": "contact@example.com"
            }
            """;

    @Test
    void shouldRejectUnauthenticatedCallsToAdminProfileSocialLinksAndMedia() throws Exception {
        mockMvc.perform(put("/api/admin/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SAMPLE_PROFILE_PAYLOAD))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/admin/social-links"))
                .andExpect(status().isUnauthorized());

        MockMultipartFile pdf = new MockMultipartFile(
                "file",
                "cv.pdf",
                MediaType.APPLICATION_PDF_VALUE,
                "%PDF-1.7 sample".getBytes(StandardCharsets.UTF_8)
        );
        mockMvc.perform(multipart("/api/admin/media/cv").file(pdf).param("lang", "fr"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void shouldCrudProfileAndSocialLinksAndReflectChangesImmediatelyOnPublicProfile() throws Exception {
        // Upsert initial profile
        mockMvc.perform(put("/api/admin/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SAMPLE_PROFILE_PAYLOAD))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Armel Joël Songho"))
                .andExpect(jsonPath("$.titleFr").value("Développeur Full-Stack & Analyste"));

        // Create social links (one hidden, two visible with out-of-order displayOrder)
        MvcResult linkedinResult = mockMvc.perform(post("/api/admin/social-links")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "platform": "LinkedIn",
                                  "url": "https://linkedin.com/in/example",
                                  "icon": "linkedin",
                                  "visible": true,
                                  "displayOrder": 2
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        long linkedinId = objectMapper.readTree(linkedinResult.getResponse().getContentAsString())
                .get("id").asLong();

        mockMvc.perform(post("/api/admin/social-links")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "platform": "GitHub",
                                  "url": "https://github.com/example",
                                  "icon": "github",
                                  "visible": true,
                                  "displayOrder": 1
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/admin/social-links")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "platform": "HiddenNetwork",
                                  "url": "https://hidden.example.com",
                                  "icon": "globe",
                                  "visible": false,
                                  "displayOrder": 0
                                }
                                """))
                .andExpect(status().isCreated());

        // Public profile shows only visible social links sorted by displayOrder ASC
        mockMvc.perform(get("/api/public/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titleFr").value("Développeur Full-Stack & Analyste"))
                .andExpect(jsonPath("$.socialLinks.length()").value(2))
                .andExpect(jsonPath("$.socialLinks[0].platform").value("GitHub"))
                .andExpect(jsonPath("$.socialLinks[1].platform").value("LinkedIn"));

        // Update profile title + LinkedIn URL via admin
        mockMvc.perform(put("/api/admin/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Armel Joël Songho",
                                  "titleFr": "Ingénieur Full-Stack & IA",
                                  "titleEn": "Full-Stack & AI Engineer",
                                  "bioFr": "Nouvelle bio.",
                                  "bioEn": "Updated bio.",
                                  "location": "Dschang, Cameroun",
                                  "availabilityStatus": "AVAILABLE",
                                  "emailPublic": "contact@example.com"
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/admin/social-links/" + linkedinId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "platform": "LinkedIn",
                                  "url": "https://linkedin.com/in/updated",
                                  "icon": "linkedin",
                                  "visible": true,
                                  "displayOrder": 0
                                }
                                """))
                .andExpect(status().isOk());

        // Changes are immediately visible on GET /api/public/profile
        mockMvc.perform(get("/api/public/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titleFr").value("Ingénieur Full-Stack & IA"))
                .andExpect(jsonPath("$.titleEn").value("Full-Stack & AI Engineer"))
                .andExpect(jsonPath("$.socialLinks[0].platform").value("LinkedIn"))
                .andExpect(jsonPath("$.socialLinks[0].url").value("https://linkedin.com/in/updated"))
                .andExpect(jsonPath("$.socialLinks[1].platform").value("GitHub"));

        // Delete LinkedIn link
        mockMvc.perform(delete("/api/admin/social-links/" + linkedinId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/public/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.socialLinks.length()").value(1))
                .andExpect(jsonPath("$.socialLinks[0].platform").value("GitHub"));
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void shouldRejectInvalidProfileAndSocialLinkDtosWithFieldErrors() throws Exception {
        // Missing required fields + invalid email + invalid URLs -> 400 with fieldErrors
        mockMvc.perform(put("/api/admin/profile")
                        .header(HttpHeaders.ACCEPT_LANGUAGE, "fr")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "",
                                  "titleFr": "",
                                  "titleEn": "   ",
                                  "heroImageUrl": "javascript:alert(1)",
                                  "cvUrlFr": "not-a-url",
                                  "cvUrlEn": "ftp://unsupported.example.com/cv.pdf",
                                  "emailPublic": "not-an-email"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.fullName").exists())
                .andExpect(jsonPath("$.fieldErrors.titleFr").exists())
                .andExpect(jsonPath("$.fieldErrors.titleEn").exists())
                .andExpect(jsonPath("$.fieldErrors.emailPublic").exists())
                .andExpect(jsonPath("$.fieldErrors.heroImageUrl").exists())
                .andExpect(jsonPath("$.fieldErrors.cvUrlFr").exists())
                .andExpect(jsonPath("$.fieldErrors.cvUrlEn").exists());

        // Invalid SocialLinkRequest (blank platform, invalid URL, negative displayOrder) -> 400
        mockMvc.perform(post("/api/admin/social-links")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "platform": "",
                                  "url": "javascript:alert(1)",
                                  "visible": true,
                                  "displayOrder": -1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.platform").exists())
                .andExpect(jsonPath("$.fieldErrors.url").exists())
                .andExpect(jsonPath("$.fieldErrors.displayOrder").exists());
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void shouldRejectNonPdfOnCvEndpointAndPersistValidPdfAndHeroImageOnProfile() throws Exception {
        // First ensure profile exists
        mockMvc.perform(put("/api/admin/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SAMPLE_PROFILE_PAYLOAD))
                .andExpect(status().isOk());

        // Non-PDF file sent to CV endpoint -> 400 Bad Request
        MockMultipartFile plainText = new MockMultipartFile(
                "file",
                "resume.txt",
                MediaType.TEXT_PLAIN_VALUE,
                "not a pdf".getBytes(StandardCharsets.UTF_8)
        );
        mockMvc.perform(multipart("/api/admin/media/cv").file(plainText).param("lang", "fr"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        // Spoofed application/pdf content-type without %PDF- magic bytes -> 400 Bad Request
        MockMultipartFile spoofedPdf = new MockMultipartFile(
                "file",
                "fake.pdf",
                MediaType.APPLICATION_PDF_VALUE,
                "fake-content".getBytes(StandardCharsets.UTF_8)
        );
        mockMvc.perform(multipart("/api/admin/media/cv").file(spoofedPdf).param("lang", "en"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        // Unsupported lang -> 400 Bad Request
        MockMultipartFile validPdf = new MockMultipartFile(
                "file",
                "cv.pdf",
                MediaType.APPLICATION_PDF_VALUE,
                "%PDF-1.7 valid pdf bytes".getBytes(StandardCharsets.UTF_8)
        );
        mockMvc.perform(multipart("/api/admin/media/cv").file(validPdf).param("lang", "de"))
                .andExpect(status().isBadRequest());

        // Valid FR and EN PDFs -> 200 OK and stored in profile.cvUrlFr / cvUrlEn
        when(mediaStorageService.uploadCvPdf(any(), eq("fr")))
                .thenReturn(new MediaStorageService.StoredMedia(
                        "https://res.cloudinary.com/demo/raw/upload/portfolio/cv/cv_fr.pdf",
                        "portfolio/cv/cv_fr.pdf"
                ));
        when(mediaStorageService.uploadCvPdf(any(), eq("en")))
                .thenReturn(new MediaStorageService.StoredMedia(
                        "https://res.cloudinary.com/demo/raw/upload/portfolio/cv/cv_en.pdf",
                        "portfolio/cv/cv_en.pdf"
                ));

        mockMvc.perform(multipart("/api/admin/media/cv").file(validPdf).param("lang", "fr"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("https://res.cloudinary.com/demo/raw/upload/portfolio/cv/cv_fr.pdf"))
                .andExpect(jsonPath("$.lang").value("fr"));

        mockMvc.perform(multipart("/api/admin/media/cv").file(validPdf).param("lang", "en"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("https://res.cloudinary.com/demo/raw/upload/portfolio/cv/cv_en.pdf"))
                .andExpect(jsonPath("$.lang").value("en"));

        // Empty image and spoofed PNG magic bytes -> 400 Bad Request
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "empty.png",
                MediaType.IMAGE_PNG_VALUE,
                new byte[0]
        );
        mockMvc.perform(multipart("/api/admin/media/image").file(emptyFile))
                .andExpect(status().isBadRequest());

        MockMultipartFile spoofedPng = new MockMultipartFile(
                "file",
                "fake.png",
                MediaType.IMAGE_PNG_VALUE,
                "not-a-real-png".getBytes(StandardCharsets.UTF_8)
        );
        mockMvc.perform(multipart("/api/admin/media/image").file(spoofedPng))
                .andExpect(status().isBadRequest());

        // Invalid image type -> 400 Bad Request
        mockMvc.perform(multipart("/api/admin/media/image").file(plainText))
                .andExpect(status().isBadRequest());

        // Valid PNG image with target=hero -> 200 OK and stored in profile.heroImageUrl
        byte[] pngHeader = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00};
        MockMultipartFile validPng = new MockMultipartFile(
                "file",
                "hero.png",
                MediaType.IMAGE_PNG_VALUE,
                pngHeader
        );
        when(mediaStorageService.uploadImage(any(), eq("hero.png"), eq(MediaType.IMAGE_PNG_VALUE)))
                .thenReturn(new MediaStorageService.StoredMedia(
                        "https://res.cloudinary.com/demo/image/upload/portfolio/images/hero.png",
                        "portfolio/images/hero"
                ));

        mockMvc.perform(multipart("/api/admin/media/image").file(validPng).param("target", "hero"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("https://res.cloudinary.com/demo/image/upload/portfolio/images/hero.png"));

        // Verify all uploaded URLs are exposed on public profile
        mockMvc.perform(get("/api/public/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cvUrlFr").value("https://res.cloudinary.com/demo/raw/upload/portfolio/cv/cv_fr.pdf"))
                .andExpect(jsonPath("$.cvUrlEn").value("https://res.cloudinary.com/demo/raw/upload/portfolio/cv/cv_en.pdf"))
                .andExpect(jsonPath("$.heroImageUrl").value("https://res.cloudinary.com/demo/image/upload/portfolio/images/hero.png"));
    }
}
