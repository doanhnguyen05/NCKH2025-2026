package vn.edu.doanhnguyen.securedocs.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.edu.doanhnguyen.securedocs.dto.ChangePasswordRequest;
import vn.edu.doanhnguyen.securedocs.dto.CreatePatientRequest;
import vn.edu.doanhnguyen.securedocs.dto.PatientRecordRequest;
import vn.edu.doanhnguyen.securedocs.service.PatientService;

import java.util.Map;

@RestController
// QUAN TRỌNG: Phải là "patient" (số ít) để khớp với HTML
@RequestMapping("/api/patient")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

}