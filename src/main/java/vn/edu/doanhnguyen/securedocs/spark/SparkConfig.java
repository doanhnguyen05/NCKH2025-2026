package vn.edu.doanhnguyen.securedocs.spark;

import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaSparkContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SparkConfig {

    @Bean
    public JavaSparkContext javaSparkContext() {
        SparkConf conf = new SparkConf()
                .setAppName("SecureDocumentSystem")
                .setMaster("local[*]")
                // Fix hostname loopback warning
                .set("spark.driver.host", "127.0.0.1")
                // Tắt hoàn toàn Spark UI (tránh Jetty start)
                .set("spark.ui.enabled", "false");

        return new JavaSparkContext(conf);
    }
}