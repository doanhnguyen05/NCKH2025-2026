package vn.edu.doanhnguyen.securedocs.search;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PatientMetadataRepository extends ElasticsearchRepository<PatientMetadataDoc, String> {

    // Các method tìm kiếm cũ (nếu có)
    List<PatientMetadataDoc> findByFullNameContaining(String keyword);
    List<PatientMetadataDoc> findByCccd(String cccd);
    List<PatientMetadataDoc> findByPatientCode(String patientCode);

    // Method tìm kiếm kết hợp (OR) - đã fix trước đó
    List<PatientMetadataDoc> findByPatientCodeContainingOrFullNameContainingOrCccdContaining(
            String patientCode, String fullName, String cccd
    );
}