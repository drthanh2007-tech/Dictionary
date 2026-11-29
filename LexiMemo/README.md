# LexiMemo — Ứng dụng Từ điển Anh–Việt Offline trên Android

Ứng dụng từ điển Anh–Việt chạy **100% offline** (không cần mạng, không quảng cáo), xây dựng bằng **Kotlin + Jetpack Compose + SQLite + Android TextToSpeech**, tối ưu cho việc hiểu sâu từ đa nghĩa và ghi nhớ dài hạn.

## Tính năng chính

- **Tra từ tức thì hoàn toàn offline**: Tìm theo từ tiếng Anh, nghĩa tiếng Việt, cụm từ; lọc theo **từ loại** (Danh từ, Động từ, Tính từ, Trạng từ) và **chủ đề**.
- **Đa dạng & giàu ngữ nghĩa**: Mỗi từ phân tách rõ từng từ loại, nhiều nét nghĩa (nghĩa đen/nghĩa bóng), giải thích sắc thái, câu ví dụ song ngữ, **cụm từ cố định (collocations/idioms)**, họ từ và từ đồng nghĩa.
- **Phiên âm IPA & Phát âm offline UK/US**: Tích hợp sẵn [Android TextToSpeech](https://developer.android.com/reference/android/speech/tts/TextToSpeech) hỗ trợ giọng Anh–Anh (UK), Anh–Mỹ (US), chế độ **đọc chậm 0.7x**, và bấm nghe trực tiếp từng câu ví dụ.
- **Minh họa trực quan offline + Gắn ảnh thật**: Hiển thị minh họa vector theo chủ đề ngay cả khi không có mạng, đồng thời cho phép gắn ảnh từ thư viện điện thoại vào từng từ để tăng liên kết thị giác.
- **Ôn tập nhớ lâu theo thuật toán FSRS**: Tự động lưu lịch sử tra từ, hỗ trợ 3 chế độ ôn tập chủ động (**Thẻ ngữ cảnh**, **Điền từ vào câu**, **Nghe & Nhớ**) và 4 mức đánh giá trí nhớ (*Quên / Khó / Nhớ tốt / Rất dễ*) theo nguyên lý [FSRS](https://github.com/open-spaced-repetition/free-spaced-repetition-scheduler).
- **Tự thêm từ & Mở rộng kho từ lên hàng chục nghìn từ**: Có sẵn nút `+` để thêm từ mới ngay trên điện thoại và script `scripts/convert_kaikki_wiktionary.py` để nạp kho từ Wiktionary mở từ [Kaikki.org](https://kaikki.org/dictionary/rawdata.html).

---

## Cách xuất file cài đặt `.apk` cho điện thoại Android

### Cách 1: Xuất file `.apk` tự động qua GitHub (Không cần cài Android Studio)

1. Tạo một kho lưu trữ (Repository) miễn phí trên [GitHub](https://github.com).
2. Giải nén tệp ZIP này và tải toàn bộ thư mục dự án (bao gồm cả thư mục ẩn `.github/workflows/build-apk.yml`) lên kho GitHub đó.
3. Mở tab **Actions** trên GitHub → chọn workflow **Build LexiMemo Android APK** → bấm **Run workflow**.
4. Chờ khoảng 2–3 phút để GitHub biên dịch xong → bấm vào mục **Artifacts → LexiMemo-Android-APK** để tải file `LexiMemo-Offline-Dictionary.apk`.
5. Chuyển file `.apk` sang điện thoại Android (ví dụ gửi qua Zalo hoặc cáp USB) → mở file và cho phép **Cài đặt từ nguồn không xác định** để cài đặt.

### Cách 2: Xuất file `.apk` trực tiếp bằng Android Studio trên máy tính

1. Cài đặt [Android Studio](https://developer.android.com/studio) (bản Ladybug / Meerkat trở lên).
2. Giải nén tệp ZIP → mở Android Studio → chọn **Open** → chọn thư mục `LexiMemo`.
3. Chờ Gradle đồng bộ xong (chỉ cần mạng lần đầu để tải thư viện Jetpack Compose).
4. Trên thanh menu, chọn **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. File cài đặt sẽ nằm tại `app/build/outputs/apk/debug/app-debug.apk`.
