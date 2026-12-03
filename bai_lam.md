# Bài làm Applied AI

Họ tên: Nguyễn Trọng Đăng Dương
Mã sinh viên: PTIT-HCM-081
Lớp: K24-CNTT1
Repository: https://github.com/Grey23-gif/HCM_CNTT1_KS24_NguyenTrongDangDuong_DGNL_AppliedAI
Công cụ AI đã dùng (ví dụ ChatGPT, Gemini, Claude, Copilot): ChatGPT

## 1. Nhật ký dùng AI (Mục 4.4 – tối thiểu 5 dòng, mỗi dòng đủ 4 cột)

| # | Bạn hỏi / giao việc gì cho AI | AI trả lời / sinh ra gì (tóm tắt) | Bạn giữ, sửa hay bỏ – vì sao | Bạn kiểm chứng bằng cách nào (lệnh, test, kết quả) |
|---|---|---|---|---|
| 1 | Đọc và phân tích đề bài số 04 | Tổng hợp yêu cầu Intern, Fresher, Junior và các tiêu chí nâng cao | Giữ nội dung phân tích vì bám sát yêu cầu đề bài | Đối chiếu với mục 4 và mục 5 trong đề |
| 2 | Phân tích source và tìm nguyên nhân lỗi B1, B2, B3 | Xác định các lỗi liên quan đến JobRepository và ApplicationService | Đề xuất giữ cấu trúc source gốc, chỉ sửa phần liên quan | Đối chiếu mã nguồn và đặc tả API |
| 3 | Hướng dẫn sửa lỗi B1 và B2 | Đề xuất dùng locate kết hợp lower và bổ sung điều kiện OPEN | Dự kiến sử dụng vì đáp ứng yêu cầu lọc chuỗi con và trạng thái | GET /api/jobs?skill=java và GET /api/jobs (chờ kiểm thử) |
| 4 | Hướng dẫn sửa lỗi B3 | Bổ sung kiểm tra trạng thái CLOSED và trả lỗi JOB_CLOSED | Dự kiến sử dụng vì đúng quy tắc nghiệp vụ | POST /api/jobs/4/applications (chờ kiểm thử) |
| 5 | | | | |

## 2. Lỗi đã sửa (Mục 4.1)

| Lỗi | Nguyên nhân (tệp, dòng) | Cách sửa | Test chứng minh |
|---|---|---|---|
| B1 | JobRepository.java: sử dụng phép so sánh bằng khi lọc skills | Sử dụng locate kết hợp lower để tìm chuỗi con không phân biệt hoa thường | GET /api/jobs?skill=java và GET /api/jobs?skill=sql. Mong đợi HTTP 200 và danh sách phù hợp |
| B2 | JobRepository.java: thiếu điều kiện lọc trạng thái tin tuyển dụng | Bổ sung điều kiện j.status = 'OPEN' vào câu truy vấn | GET /api/jobs. Mong đợi chỉ trả về các tin OPEN |
| B3 | ApplicationService.java: thiếu kiểm tra trạng thái tin trước khi nộp hồ sơ | Kiểm tra trạng thái CLOSED và ném BusinessException với mã JOB_CLOSED | POST /api/jobs/4/applications. Mong đợi HTTP 409 JOB_CLOSED |

## 3. Tính năng AI POST /api/ai/match (Mục 4.3)

### Prompt hệ thống bạn dùng (dán nguyên văn)

### Bạn xử lý thế nào khi mô hình trả sai định dạng, bịa dữ liệu, hoặc dịch vụ lỗi

### Một lần AI (trợ lý lập trình) gợi ý sai và bạn phát hiện ra
