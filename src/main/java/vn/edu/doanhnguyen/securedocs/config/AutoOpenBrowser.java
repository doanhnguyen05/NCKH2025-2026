package vn.edu.doanhnguyen.securedocs.config;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class AutoOpenBrowser {

    @EventListener(ApplicationReadyEvent.class)
    public void openBrowserAfterStartup() {
        System.out.println("🚀 Ứng dụng đã khởi động thành công! Đang mở trình duyệt tự động...");

        // URL bạn muốn mở: dùng "/" để mở index.html trực tiếp (welcome page)
        String url = "http://localhost:63342/demo/static/HTML/index.html";

        String os = System.getProperty("os.name").toLowerCase();

        try {
            if (os.contains("mac")) {
                // Lệnh native của macOS - hoạt động cực ổn
                Runtime.getRuntime().exec("open " + url);
            } else if (os.contains("win")) {
                Runtime.getRuntime().exec("rundll32 url.dll,FileProtocolHandler " + url);
            } else if (os.contains("nix") || os.contains("nux")) {
                Runtime.getRuntime().exec("xdg-open " + url);
            }

            System.out.println("Đã gửi lệnh mở: " + url);
        } catch (Exception e) {
            System.err.println("Không mở được trình duyệt tự động: " + e.getMessage());
            System.out.println("Bạn hãy mở thủ công nhé: " + url);
        }
    }
}