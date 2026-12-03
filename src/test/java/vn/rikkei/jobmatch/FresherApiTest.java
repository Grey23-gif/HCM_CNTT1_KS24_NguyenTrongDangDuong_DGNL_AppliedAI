package vn.rikkei.jobmatch;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FresherApiTest {

    @Autowired
    private MockMvc mvc;

    // Test 1: Chuyển trạng thái hợp lệ
    @Test
    void updateStatusSuccess() throws Exception {
        mvc.perform(patch("/api/applications/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"REVIEWING"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value("REVIEWING"));
    }

    // Test 2: HIRED thì đóng tin tuyển dụng
    @Test
    void hiredClosesJob() throws Exception {
        mvc.perform(patch("/api/applications/2/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"HIRED"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value("HIRED"));

        mvc.perform(get("/api/jobs/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value("CLOSED"));
    }

    // Test 3: Chuyển trạng thái sai quy tắc
    @Test
    void invalidTransition() throws Exception {
        mvc.perform(patch("/api/applications/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"HIRED"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error")
                        .value("INVALID_TRANSITION"));
    }

    // Test 4: Trạng thái không hợp lệ
    @Test
    void invalidStatus() throws Exception {
        mvc.perform(patch("/api/applications/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"UNKNOWN"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("VALIDATION_FAILED"));
    }

    // Test 5: Hồ sơ không tồn tại
    @Test
    void applicationNotFound() throws Exception {
        mvc.perform(patch("/api/applications/9999/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"REVIEWING"}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error")
                        .value("NOT_FOUND"));
    }

    // Test 6: Danh sách hồ sơ đúng thứ tự
    @Test
    void listApplications() throws Exception {
        mvc.perform(get("/api/jobs/2/applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[1].id").value(3));
    }

    // Test 7: Lọc hồ sơ theo trạng thái
    @Test
    void filterApplications() throws Exception {
        mvc.perform(get("/api/jobs/2/applications")
                        .param("status", "SUBMITTED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status")
                        .value("SUBMITTED"));
    }

    // Test 8: Tham số status sai
    @Test
    void invalidFilterStatus() throws Exception {
        mvc.perform(get("/api/jobs/2/applications")
                        .param("status", "UNKNOWN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("BAD_REQUEST"));
    }

    // Test 9: Tin chưa có hồ sơ
    @Test
    void emptyApplications() throws Exception {
        mvc.perform(get("/api/jobs/3/applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // Test 10: Thống kê theo cấp độ
    @Test
    void jobStats() throws Exception {
        mvc.perform(get("/api/jobs/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.byLevel.length()")
                        .value(4))

                .andExpect(jsonPath("$.byLevel[0].level")
                        .value("INTERN"))
                .andExpect(jsonPath("$.byLevel[0].openJobs")
                        .value(1))
                .andExpect(jsonPath("$.byLevel[0].applications")
                        .value(1))

                .andExpect(jsonPath("$.byLevel[1].level")
                        .value("FRESHER"))
                .andExpect(jsonPath("$.byLevel[1].openJobs")
                        .value(2))
                .andExpect(jsonPath("$.byLevel[1].applications")
                        .value(2))

                .andExpect(jsonPath("$.byLevel[2].level")
                        .value("JUNIOR"))
                .andExpect(jsonPath("$.byLevel[2].openJobs")
                        .value(1))
                .andExpect(jsonPath("$.byLevel[2].applications")
                        .value(0))

                .andExpect(jsonPath("$.byLevel[3].level")
                        .value("MIDDLE"))
                .andExpect(jsonPath("$.byLevel[3].openJobs")
                        .value(0))
                .andExpect(jsonPath("$.byLevel[3].applications")
                        .value(0));
    }
}