package vn.edu.doanhnguyen.securedocs.search;

import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

@Document(indexName = "patient_metadata")
public class PatientMetadataDoc {

    @Id
    private String id; // patientId dạng String

    private String patientCode;
    private String fullName;

    // demo: lưu plaintext CCCD để search nhanh
    private String cccd;

    public PatientMetadataDoc() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPatientCode() { return patientCode; }
    public void setPatientCode(String patientCode) { this.patientCode = patientCode; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getCccd() { return cccd; }
    public void setCccd(String cccd) { this.cccd = cccd; }
}
