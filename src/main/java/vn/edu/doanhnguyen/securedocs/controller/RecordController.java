package vn.edu.doanhnguyen.securedocs.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.edu.doanhnguyen.securedocs.dto.CreateRecordRequest;
import vn.edu.doanhnguyen.securedocs.entity.MedicalRecord;
import vn.edu.doanhnguyen.securedocs.service.RecordService;

import java.util.List;

@RestController
public class RecordController {

    private final RecordService recordService;

    public RecordController(RecordService recordService) {
        this.recordService = recordService;
    }

    @PostMapping("/api/patients/{patientId}/records")
    public ResponseEntity<MedicalRecord> add(@PathVariable Long patientId,
                                             @Valid @RequestBody CreateRecordRequest req) {
        return ResponseEntity.ok(recordService.addRecord(patientId, req));
    }

    @GetMapping("/api/patients/{patientId}/records")
    public ResponseEntity<List<String>> listDecrypted(@PathVariable Long patientId) {
        return ResponseEntity.ok(recordService.listDecryptedRecords(patientId));
    }
}
