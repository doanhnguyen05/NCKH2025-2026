package vn.edu.doanhnguyen.securedocs.spark;

import lombok.RequiredArgsConstructor;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.springframework.stereotype.Component;
import vn.edu.doanhnguyen.securedocs.crypto.AesProperties;
import vn.edu.doanhnguyen.securedocs.crypto.AesUtil;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JobMaHoaSpark {

    private final JavaSparkContext sc;
    private final AesProperties aesProperties;

    // Nhận dữ liệu thô -> Spark mã hóa AES -> trả về ciphertext
    public String maHoaNoiDung(String rawContent) {
        JavaRDD<String> rdd = sc.parallelize(List.of(rawContent), 1);
        JavaRDD<String> encrypted = rdd.map(x ->
                AesUtil.encrypt(x, aesProperties.getKey(), aesProperties.getIv())
        );
        return encrypted.collect().get(0);
    }
}
