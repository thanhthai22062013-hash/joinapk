ROBLOXJOINER MOBILE 1.0.1
=========================

GIAO DIỆN
- Chọn Roblox QT hoặc Roblox VNG.
- Dán link Private Server.
- Nhấn VÀO SERVER.

PACKAGE ĐƯỢC NHẬN DIỆN
- Roblox QT: com.roblox.client
- Roblox VNG: com.roblox.client.vnggames

ĐỊNH DẠNG LINK
https://www.roblox.com/share?code=...&type=Server

BUILD APK
Project có sẵn GitHub Actions tại .github/workflows/build-apk.yml.
Đưa toàn bộ nội dung project lên repository GitHub (thư mục .github phải được giữ nguyên), sau đó commit lên main/master hoặc chọn Actions > Build RobloxJoiner APK > Run workflow.
Workflow sẽ:
1. Cài JDK 17, Android SDK 35 và Gradle 8.7 trên runner GitHub.
2. Chạy 10 bài test parser link.
3. Build app/build/outputs/apk/debug/app-debug.apk.
4. Kiểm tra ZIP integrity, application ID và chữ ký APK bằng apksigner.
5. Đính kèm RobloxJoiner.apk và file SHA-256 vào GitHub Release để tải trực tiếp.
Xem GITHUB_BUILD_GUIDE_VI.txt để làm từng bước.

GIỚI HẠN
- Build thành công xác nhận APK được đóng gói và ký, không chứng minh Roblox QT/VNG trên mọi điện thoại đều nhận deep link share_links.
- Link hết hạn, server đóng, tài khoản không có quyền, bị block hoặc lỗi mạng vẫn không thể tham gia.
- Không cần server có người chơi online.
- App không hỏi mật khẩu, cookie hay mã xác thực.
