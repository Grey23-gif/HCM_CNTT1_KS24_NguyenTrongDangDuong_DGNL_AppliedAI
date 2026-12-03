package vn.rikkei.jobmatch.ai;

import jakarta.validation.constraints.*;

public record AiMatchRequest(

        @NotBlank(message = "CV không được để trống")
        @Size(min = 50, max = 6000,
                message = "CV phải từ 50 đến 6000 ký tự")
        String cv,

        @Min(value = 1, message = "limit tối thiểu là 1")
        @Max(value = 5, message = "limit tối đa là 5")
        Integer limit

) {
    public int effectiveLimit() {
        return limit == null ? 3 : limit;
    }
}