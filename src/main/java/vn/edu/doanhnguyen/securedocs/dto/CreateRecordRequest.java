package vn.edu.doanhnguyen.securedocs.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateRecordRequest {

    @NotBlank
    private String diagnosis;

    @NotBlank
    private String labResult;

    @NotBlank
    private String prescription;

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getLabResult() { return labResult; }
    public void setLabResult(String labResult) { this.labResult = labResult; }

    public String getPrescription() { return prescription; }
    public void setPrescription(String prescription) { this.prescription = prescription; }
}
