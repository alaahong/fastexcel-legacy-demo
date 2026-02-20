package com.example.legacy.controller;

import com.example.legacy.model.UserData;
import com.example.legacy.service.ExcelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

/**
 * REST controller for Excel import/export endpoints.
 *
 * <p>TODO [FESOD-MIGRATE]: No changes needed in this file —
 * the controller only depends on ExcelService, not on FastExcel directly.
 * All migration work is in ExcelService and the model/listener classes.
 */
@Slf4j
@RestController
@RequestMapping("/api/excel")
@RequiredArgsConstructor
public class ExcelController {

    private final ExcelService excelService;

    /**
     * Download all users as an Excel file.
     * GET /api/excel/users/export
     */
    @GetMapping("/users/export")
    public void exportUsers(HttpServletResponse response) throws IOException {
        String fileName = URLEncoder.encode("用户数据_" + System.currentTimeMillis(), "UTF-8")
                .replaceAll("\\+", "%20");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        response.setHeader("Content-Disposition", "attachment; filename*=utf-8''" + fileName + ".xlsx");

        excelService.exportUsersToStream(response.getOutputStream(), buildSampleData());
    }

    /**
     * Download a multi-sheet workbook (users + orders).
     * GET /api/excel/multi/export
     */
    @GetMapping("/multi/export")
    public void exportMultiSheet(HttpServletResponse response) throws IOException {
        String fileName = URLEncoder.encode("综合报表", "UTF-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");

        excelService.exportMultiSheet(response.getOutputStream());
    }

    /**
     * Upload and import a user Excel file.
     * POST /api/excel/users/import
     */
    @PostMapping("/users/import")
    public ResponseEntity<String> importUsers(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("File is empty");
        }
        try {
            excelService.importUsersFromStream(file.getInputStream());
            return ResponseEntity.ok("Import successful");
        } catch (IOException e) {
            log.error("Failed to read uploaded file", e);
            return ResponseEntity.internalServerError().body("Import failed: " + e.getMessage());
        }
    }

    /**
     * Preview the first N rows of an uploaded Excel file.
     * POST /api/excel/users/preview?maxRows=10
     */
    @PostMapping("/users/preview")
    public ResponseEntity<List<UserData>> previewUsers(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "maxRows", defaultValue = "10") int maxRows) {
        try {
            // Write to a temp file first since previewUsers needs a file path
            java.io.File tempFile = java.io.File.createTempFile("preview_", ".xlsx");
            file.transferTo(tempFile);
            List<UserData> preview = excelService.previewUsers(tempFile.getAbsolutePath(), maxRows);
            tempFile.deleteOnExit();
            return ResponseEntity.ok(preview);
        } catch (IOException e) {
            log.error("Preview failed", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    private List<UserData> buildSampleData() {
        // In real code, this would call a repository/service
        return java.util.Collections.emptyList();
    }
}