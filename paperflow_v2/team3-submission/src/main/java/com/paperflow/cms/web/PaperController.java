package com.paperflow.cms.web;

import com.paperflow.cms.domain.Paper;
import com.paperflow.cms.service.PaperService;
import com.paperflow.cms.web.dto.PaperDtos;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/paperflow/v1")
public class PaperController {

    private final PaperService paperService;

    public PaperController(PaperService paperService) {
        this.paperService = paperService;
    }

    @DeleteMapping("/papers/{paperId}")
    public ResponseEntity<Void> delete(@PathVariable UUID paperId) {
        paperService.deletePaper(paperId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/papers")
    public ResponseEntity<PaperDtos.SubmitPaperResponse> submit(
        @RequestParam("conferenceId") UUID conferenceId,
        @RequestParam("userId") UUID userId,
        @RequestParam("title") String title,
        @RequestParam(value = "abstractText", required = false) String abstractText,
        @RequestParam("researchArea") String researchArea,
        @RequestParam("file") MultipartFile file
    ) {
        Paper p = paperService.uploadPaper(conferenceId, userId, title, abstractText, researchArea, file);
        return ResponseEntity.ok(new PaperDtos.SubmitPaperResponse(p.getId(), p.getStatus().name()));
    }

    @GetMapping("/papers")
    public ResponseEntity<PaperDtos.ListPapersResponse> list(
        @RequestParam(name = "conferenceId", required = false) UUID conferenceId,
        @RequestParam(name = "userId", required = false) UUID userId
    ) {
        List<Paper> papers;
        if (conferenceId != null) {
            papers = paperService.listConferencePapers(conferenceId);
        } else if (userId != null) {
            papers = paperService.listIndividualPapers(userId);
        } else {
            return ResponseEntity.badRequest().build();
        }

        List<PaperDtos.PaperSummary> data = papers.stream()
            .map(p -> new PaperDtos.PaperSummary(
                p.getId(),
                p.getTitle(),
                p.getStatus().name(),
                p.getConference().getTitle()
            ))
            .toList();

        return ResponseEntity.ok(new PaperDtos.ListPapersResponse(data, data.size()));
    }

    @PatchMapping("/papers/{paperId}")
    public ResponseEntity<PaperDtos.SubmitPaperResponse> updatePaper(
        @PathVariable UUID paperId,
        @RequestParam(required = false) String title,
        @RequestParam(required = false) String abstractText,
        @RequestParam(required = false) String researchArea
    ) {
        Paper paper = paperService.updatePaper(paperId, title, abstractText, researchArea);
        return ResponseEntity.ok(
            new PaperDtos.SubmitPaperResponse(
                paper.getId(),
                paper.getStatus().name()
            )
        );
    }

    @GetMapping("/papers/{paperId}")
    public ResponseEntity<PaperDtos.PaperDetailResponse> getPaper(
        @PathVariable UUID paperId
    ) {
        Paper paper = paperService.getPaperById(paperId);
        return ResponseEntity.ok(new PaperDtos.PaperDetailResponse(
            paper.getId(),
            paper.getTitle(),
            paper.getAbstractText(),
            paper.getStatus().name(),
            paper.getConference().getId(),
            paper.getFilePath()
        ));
    }

    @PostMapping("/papers/{paperId}/versions")
    public ResponseEntity<PaperDtos.PaperVersionResponse> addVersion(
        @PathVariable UUID paperId,
        @RequestParam String fileUrl
    ) {
        com.paperflow.cms.domain.PaperContent content = paperService.addPaperVersion(paperId, fileUrl);
        return ResponseEntity.ok(new PaperDtos.PaperVersionResponse(
            content.getId(),
            content.getVersion(),
            content.getFileUrl(),
            content.getUploadedAt().toString()
        ));
    }

    @GetMapping("/papers/{paperId}/versions")
    public ResponseEntity<PaperDtos.PaperVersionsListResponse> listVersions(
        @PathVariable UUID paperId
    ) {
        List<PaperDtos.PaperVersionResponse> versions = paperService.getPaperVersions(paperId).stream()
            .map(c -> new PaperDtos.PaperVersionResponse(
                c.getId(),
                c.getVersion(),
                c.getFileUrl(),
                c.getUploadedAt().toString()
            ))
            .toList();
        return ResponseEntity.ok(new PaperDtos.PaperVersionsListResponse(paperId, versions));
    }

    @GetMapping("/papers/{paperId}/file")
    public ResponseEntity<org.springframework.core.io.Resource> downloadPaper(
        @PathVariable UUID paperId
    ) throws java.io.IOException {
        Paper paper = paperService.getPaperById(paperId);
        java.nio.file.Path path = java.nio.file.Path.of(paper.getFilePath());
        org.springframework.core.io.Resource resource =
            new org.springframework.core.io.UrlResource(path.toUri());
        return ResponseEntity.ok()
            .header("Content-Disposition", "inline; filename=\"" + path.getFileName() + "\"")
            .contentType(MediaType.APPLICATION_PDF)
            .body(resource);
    }
}
