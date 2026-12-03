package vn.rikkei.jobmatch.application;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.rikkei.jobmatch.common.BadRequestException;
import vn.rikkei.jobmatch.common.BusinessException;
import vn.rikkei.jobmatch.common.ResourceNotFoundException;
import vn.rikkei.jobmatch.job.Job;
import vn.rikkei.jobmatch.job.JobRepository;

@Service
@Transactional
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;

    private static final Set<String> VALID_STATUSES = Set.of(
            "SUBMITTED", "REVIEWING", "REJECTED", "HIRED"
    );

    public ApplicationService(
            ApplicationRepository applicationRepository,
            JobRepository jobRepository) {
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
    }

    public ApplicationResponse apply(Long jobId, ApplyRequest req) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy tin tuyển dụng id=" + jobId));

        if ("CLOSED".equals(job.getStatus())) {
            throw new BusinessException(
                    HttpStatus.CONFLICT,
                    "JOB_CLOSED",
                    "Tin tuyển dụng đã đóng");
        }

        String email = req.candidateEmail().trim().toLowerCase();

        if (applicationRepository
                .existsByJobIdAndCandidateEmailIgnoreCase(jobId, email)) {
            throw new BusinessException(
                    HttpStatus.CONFLICT,
                    "ALREADY_APPLIED",
                    "Ứng viên đã nộp hồ sơ cho tin này");
        }

        JobApplication a = new JobApplication();
        a.setJob(job);
        a.setCandidateEmail(email);
        a.setStatus("SUBMITTED");
        a.setAppliedAt(LocalDateTime.now().withNano(0));

        return ApplicationResponse.from(
                applicationRepository.save(a));
    }

    public ApplicationResponse updateStatus(
            Long id, UpdateStatusRequest req) {

        JobApplication application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy hồ sơ id=" + id));

        String current = application.getStatus();
        String next = req.status();

        boolean allowed =
                ("SUBMITTED".equals(current)
                        && ("REVIEWING".equals(next)
                        || "REJECTED".equals(next)))
                ||
                ("REVIEWING".equals(current)
                        && ("REJECTED".equals(next)
                        || "HIRED".equals(next)));

        if (!allowed) {
            throw new BusinessException(
                    HttpStatus.CONFLICT,
                    "INVALID_TRANSITION",
                    "Không thể chuyển từ " + current + " sang " + next);
        }

        application.setStatus(next);

        if ("HIRED".equals(next)) {
            Job job = application.getJob();
            job.setStatus("CLOSED");
            jobRepository.save(job);
        }

        return ApplicationResponse.from(
                applicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getByJob(
            Long jobId, String status) {

        if (status != null && !VALID_STATUSES.contains(status)) {
            throw new BadRequestException("status không hợp lệ");
        }

        if (!jobRepository.existsById(jobId)) {
            throw new ResourceNotFoundException(
                    "Không tìm thấy tin tuyển dụng id=" + jobId);
        }

        return applicationRepository
                .findByJobIdOrderByAppliedAtAscIdAsc(jobId)
                .stream()
                .filter(a -> status == null
                        || status.equals(a.getStatus()))
                .map(ApplicationResponse::from)
                .toList();
    }
}