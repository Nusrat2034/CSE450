package com.paperflow.cms.service;

import com.paperflow.cms.domain.Conference;
import com.paperflow.cms.domain.Paper;
import com.paperflow.cms.domain.PaperStatus;
import com.paperflow.cms.repository.ConferenceRepository;
import com.paperflow.cms.repository.PaperRepository;
import com.paperflow.cms.repository.UserRepository;

import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PaperService {

    private final PaperRepository paperRepository;
    private final ConferenceRepository conferenceRepository;
    private final UserRepository userRepository;

    public PaperService(PaperRepository paperRepository,
                        ConferenceRepository conferenceRepository,
                        UserRepository userRepository) {
        this.paperRepository = paperRepository;
        this.conferenceRepository = conferenceRepository;
        this.userRepository = userRepository;
    }

    public java.util.List<Paper> listConferencePapers(String conferenceId) {
        return paperRepository.findByConferenceId(conferenceId);
    }

    public java.util.List<Paper> listIndividualPapers(String userId) {
        return paperRepository.findByUserId(userId);
    }

    public Paper updateStatus(String paperId, PaperStatus status) {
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

    public Paper uploadPaper(String conferenceId,
                             String userId,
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

        Paper paper = new Paper();
        paper.setConference(conf);
        paper.setTitle(title);
        paper.setAbstractText(abstractText);
        paper.setResearchArea(researchArea);
        paper.setStatus(PaperStatus.SUBMITTED);
        paper.setFilePath(filePath);
        paper.setFileUrl("/files/" + file.getOriginalFilename());

        if (userId != null && !userId.isBlank()) {
            userRepository.findById(userId).ifPresent(paper::setCreatedBy);
        }

        return paperRepository.save(paper);
    }
}
