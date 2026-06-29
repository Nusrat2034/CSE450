package com.paperflow.cms.service;

import com.paperflow.cms.domain.Conference;
import com.paperflow.cms.domain.Paper;
import com.paperflow.cms.domain.PaperContent;
import com.paperflow.cms.domain.PaperStatus;
import com.paperflow.cms.repository.ConferenceRepository;
import com.paperflow.cms.repository.PaperContentRepository;
import com.paperflow.cms.repository.PaperRepository;
import com.paperflow.cms.repository.UserRepository;
import com.paperflow.submission.events.producers.PaperLifecycleProducer;
import com.paperflow.submission.events.producers.PaperSubmittedProducer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PaperService {

    private final PaperRepository paperRepository;
    private final ConferenceRepository conferenceRepository;
    private final UserRepository userRepository;
    private final PaperContentRepository paperContentRepository;
    private final PaperSubmittedProducer paperSubmittedProducer;
    private final PaperLifecycleProducer paperLifecycleProducer;

    public PaperService(PaperRepository paperRepository,
                        ConferenceRepository conferenceRepository,
                        UserRepository userRepository,
                        PaperContentRepository paperContentRepository,
                        PaperSubmittedProducer paperSubmittedProducer,
                        PaperLifecycleProducer paperLifecycleProducer) {
        this.paperRepository = paperRepository;
        this.conferenceRepository = conferenceRepository;
        this.userRepository = userRepository;
        this.paperContentRepository = paperContentRepository;
        this.paperSubmittedProducer = paperSubmittedProducer;
        this.paperLifecycleProducer = paperLifecycleProducer;
    }

    @Transactional
    public void deletePaper(UUID paperId) {
        Paper paper = paperRepository.findById(paperId)
            .orElseThrow(() -> new IllegalArgumentException("Paper not found: " + paperId));
        UUID conferenceId = paper.getConference() != null ? paper.getConference().getId() : null;
        paperRepository.deletePaperAuthors(paperId);
        paperRepository.deletePaperContents(paperId);
        paperRepository.delete(paper);
        paperLifecycleProducer.publishPaperDeleted(paperId, conferenceId);
    }

    @Transactional
    public void deletePapersForConference(UUID conferenceId) {
        List<Paper> papers = paperRepository.findByConferenceId(conferenceId);
        for (Paper paper : papers) {
            paperRepository.deletePaperAuthors(paper.getId());
            paperRepository.deletePaperContents(paper.getId());
        }
        paperRepository.deleteAll(papers);
        conferenceRepository.findById(conferenceId).ifPresent(conferenceRepository::delete);
    }

    public List<Paper> listConferencePapers(UUID conferenceId) {
        return paperRepository.findByConferenceId(conferenceId);
    }

    public List<Paper> listIndividualPapers(UUID userId) {
        return paperRepository.findByUserId(userId);
    }

    public Paper updateStatus(UUID paperId, PaperStatus status) {
        Paper paper = paperRepository.findById(paperId)
            .orElseThrow(() -> new IllegalArgumentException("Paper not found"));
        paper.setStatus(status);
        return paperRepository.save(paper);
    }

    private String saveFile(MultipartFile file) {
        try {
            String uploadDir = "uploads/";
            Files.createDirectories(Path.of(uploadDir));

            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path path = Path.of(uploadDir + fileName);

            Files.copy(file.getInputStream(), path);

            return path.toString();

        } catch (Exception e) {
            throw new RuntimeException("File upload failed", e);
        }
    }

    private String extractAbstractFromPdf(MultipartFile file) {
        try {
            org.apache.pdfbox.pdmodel.PDDocument doc =
                org.apache.pdfbox.Loader.loadPDF(file.getBytes());
            String text = new org.apache.pdfbox.text.PDFTextStripper().getText(doc);
            doc.close();

            int start = text.toLowerCase().indexOf("abstract");
            if (start == -1) return "";
            int end = text.toLowerCase().indexOf("introduction", start);
            if (end == -1) end = Math.min(start + 1500, text.length());
            return text.substring(start + 8, end).trim();
        } catch (Exception e) {
            return "";
        }
    }

    public Paper uploadPaper(UUID conferenceId,
                             UUID userId,
                             String title,
                             String abstractText,
                             String researchArea,
                             MultipartFile file) {
        Conference conf = conferenceRepository.findById(conferenceId)
            .orElseThrow(() -> new RuntimeException("Conference not found"));

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }

        String filePath = saveFile(file);

        if (abstractText == null || abstractText.isBlank()) {
            abstractText = extractAbstractFromPdf(file);
        }

        Paper paper = new Paper();
        paper.setConference(conf);
        paper.setTitle(title);
        paper.setAbstractText(abstractText);
        paper.setResearchArea(researchArea);
        paper.setStatus(PaperStatus.SUBMITTED);
        paper.setFilePath(filePath);
        paper.setFileUrl("/files/" + file.getOriginalFilename());

        if (userId != null) {
            userRepository.findById(userId).ifPresent(paper::setCreatedBy);
        }

        Paper saved = paperRepository.save(paper);

        UUID authorId = saved.getCreatedBy() != null ? saved.getCreatedBy().getId() : null;
        paperSubmittedProducer.sendPaperSubmittedEvent(saved.getId(), saved.getTitle(), authorId, conf.getId());

        return saved;
    }

    public Paper updatePaper(UUID paperId, String title, String abstractText, String researchArea) {
        Paper paper = paperRepository.findById(paperId)
            .orElseThrow(() -> new RuntimeException("Paper not found"));

        if (paper.getStatus() == PaperStatus.UNDER_REVIEW
                || paper.getStatus() == PaperStatus.ACCEPTED
                || paper.getStatus() == PaperStatus.REJECTED) {
            throw new RuntimeException("Cannot update paper under review or accepted or rejected");
        }

        if (title != null && !title.isBlank()) {
            paper.setTitle(title);
        }
        if (abstractText != null && !abstractText.isBlank()) {
            paper.setAbstractText(abstractText);
        }
        if (researchArea != null && !researchArea.isBlank()) {
            paper.setResearchArea(researchArea);
        }

        return paperRepository.save(paper);
    }

    public Paper getPaperById(UUID paperId) {
        return paperRepository.findById(paperId)
            .orElseThrow(() -> new IllegalArgumentException("Paper not found"));
    }

    public PaperContent addPaperVersion(UUID paperId, String fileUrl) {
        Paper paper = paperRepository.findById(paperId)
            .orElseThrow(() -> new IllegalArgumentException("Paper not found"));

        if (paper.getStatus() == PaperStatus.ACCEPTED || paper.getStatus() == PaperStatus.REJECTED) {
            throw new IllegalStateException("Cannot add version to accepted/rejected paper");
        }

        int nextVersion = paperContentRepository.findTopByPaper_IdOrderByVersionDesc(paperId)
            .map(PaperContent::getVersion)
            .orElse(0) + 1;

        PaperContent content = new PaperContent();
        content.setPaper(paper);
        content.setVersion(nextVersion);
        content.setFileUrl(fileUrl);
        return paperContentRepository.save(content);
    }

    public List<PaperContent> getPaperVersions(UUID paperId) {
        return paperContentRepository.findByPaper_IdOrderByVersionAsc(paperId);
    }
}
