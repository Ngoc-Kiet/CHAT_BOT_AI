# 🤖 Chatbot AI Automation Testing Framework

Dự án kiểm thử tự động toàn diện (**Test Automation Framework**) kết hợp cả kiểm thử giao diện (**UI Testing** bằng Selenium WebDriver) và kiểm thử dịch vụ (**API Testing** bằng REST Assured) dành cho Chatbot AI tích hợp trên trang web [bythanh.com](https://bythanh.com/).

Dự án được xây dựng trên ngôn ngữ **Java 23** theo mô hình **Page Object Model (POM)** chuẩn mực, hỗ trợ **Data-Driven Testing**, **Tự động quay màn hình (Screen Recording)** khi test, và xuất báo cáo trực quan sinh động qua **Allure Report**.

---

## 🌟 Các Tính Năng Nổi Bật (Key Features)

| Tính năng | Chi tiết công nghệ | Mục tiêu & Lợi ích |
| :--- | :--- | :--- |
| **UI Automation (Selenium)** | Selenium WebDriver (Chrome) + POM | Giả lập hành vi người dùng cuối (nhập tin nhắn, gửi, click icon chatbot, chờ phản hồi hiển thị). |
| **API Automation (REST Assured)** | REST Assured + JSONPath | Kiểm tra trực tiếp các API Endpoint của Chatbot, hỗ trợ xử lý dòng dữ liệu Server-Sent Events (SSE). |
| **Đánh giá Accuracy & Performance** | Thuật toán so khớp từ khóa + Đo thời gian phản hồi thực tế phía Client | Đảm bảo Chatbot trả lời đúng nội dung cần thiết (Accuracy %) và phản hồi nhanh chóng (Performance ms). |
| **Data-Driven Testing** | TestNG `@DataProvider` + CSV Reader | Chạy một kịch bản test với hàng chục bộ dữ liệu câu hỏi thực tế từ file CSV (`testcases_chatbot.csv`). |
| **Tự động Quay Màn Hình & Chụp Ảnh** | Monte Screen Recorder + Allure Attachment | Chụp ảnh màn hình khi test thất bại, tự động quay video phiên chạy UI và đính kèm trực tiếp vào báo cáo Allure. |
| **Báo cáo Chuyên Nghiệp** | Allure Report | Báo cáo chi tiết từng bước (Steps), biểu đồ trực quan, đính kèm log, hình ảnh và video. |

---

## 🛠️ Kiến Trúc Hệ Thống (Architecture & Structure)

Dự án được thiết kế phân lớp rõ ràng giữa **Page Object Layer**, **Test Execution Layer**, và **Utility Layer** nhằm tối ưu khả năng bảo trì và mở rộng:

```text
chatbotAI/
├── src/
│   ├── main/java/com/bythanh/
│   │   ├── pages/                   # Lớp biểu diễn các trang giao diện (Page Object Model)
│   │   │   ├── BasePage.java        # Các tương tác cơ bản với WebElements (Click, SendKeys, Wait,...)
│   │   │   └── HomePage.java        # Page Object riêng cho trang chủ chứa chatbot
│   │   └── utils/                   # Các tiện ích dùng chung (Utilities)
│   │       ├── ApiClient.java       # Client gửi nhận API, xử lý Stream SSE & sự kiện thread.message.completed
│   │       ├── CsvDataReader.java   # Đọc dữ liệu kiểm thử từ file CSV
│   │       ├── DataGenerator.java   # Sinh dữ liệu ngẫu nhiên (sử dụng JavaFaker)
│   │       ├── Profile.java         # Định nghĩa cấu hình đường dẫn tài nguyên
│   │       └── ScreenRecorderUtil.java # Tiện ích quay màn hình, chuyển đổi định dạng AVI sang MP4
│   │
│   └── test/java/com/bythanh/
│       ├── tests/                   # Các lớp kiểm thử (Test Cases)
│       │   ├── BaseTest.java        # Setup/TearDown WebDriver, cấu hình quay video và cung cấp @DataProvider từ CSV
│       │   ├── ChatbotTest.java     # Bộ kịch bản kiểm thử giao diện UI
│       │   └── ChatbotApiTest.java  # Bộ kịch bản kiểm thử hiệu năng và độ chính xác của API
│       └── utils/
│           └── AllureReportHelper.java # Tiện ích định dạng báo cáo HTML trực quan đính kèm Allure
│
├── recordings/                      # Thư mục lưu trữ video tạm thời khi chạy test
├── testcases_chatbot.csv            # File cơ sở dữ liệu câu hỏi kiểm thử (Data-Driven Source)
├── testng.xml                       # Cấu hình chạy song song (Parallel execution) của TestNG
└── pom.xml                          # Quản lý dependencies (Maven)
```

### Luồng Hoạt Động (Workflow Sơ Đồ)
```mermaid
graph TD
    A[testcases_chatbot.csv] -->|Đọc dữ liệu| B[CsvDataReader]
    B -->|Cung cấp data| C[BaseTest - DataProvider]
    C -->|Chạy song song| D[ChatbotTest - UI Test]
    C -->|Chạy song song| E[ChatbotApiTest - API Test]
    D -->|Tương tác UI| F[HomePage & BasePage]
    D -->|Quay video & Chụp ảnh| G[ScreenRecorderUtil]
    E -->|Gửi API Request| H[ApiClient]
    H -->|Xử lý Stream SSE| I[Lọc event thread.message.completed]
    I -->|Đo ResponseTime & So khớp Keyword| J[AllureReportHelper]
    G -->|Đính kèm Video/Ảnh| K[Allure Report]
    J -->|Đính kèm Bảng HTML| K
```

---

## 🚀 Hướng Dẫn Thiết Lập & Chạy Kiểm Thử

### 1. Yêu cầu môi trường
* **Java SDK**: Phiên bản 21 hoặc 23 (đã cài đặt biến môi trường `JAVA_HOME`).
* **Maven**: Để thực thi build và test.
* **Google Chrome**: Browser chạy kiểm thử UI.

### 2. Các lệnh thực thi (Commands)

Mở Terminal tại thư mục gốc dự án và sử dụng các lệnh Maven sau:

#### Chạy toàn bộ Test Suite (Cả UI & API chạy song song)
```bash
mvn clean test
```

#### Chỉ chạy kiểm thử Giao diện (UI Testing)
```bash
mvn test -Dtest=ChatbotTest
```

#### Chỉ chạy kiểm thử Dịch vụ (API Testing)
```bash
mvn test -Dtest=ChatbotApiTest
```

#### Chạy ở chế độ Ẩn danh/Headless (Thích hợp cho CI/CD)
Mặc định Chrome sẽ mở giao diện. Để chạy ẩn danh, thêm tham số `-Dheadless=true`:
```bash
mvn test -Dheadless=true
```

#### Chạy kiểm thử tất cả các trường hợp trong file CSV
Mặc định hệ thống chỉ chạy một danh sách test case quan trọng (Critical Cases). Để chạy toàn bộ các dòng hợp lệ trong file CSV, thêm tham số:
```bash
mvn test -DrunAllCsvTests=true
```

#### Khắc phục lỗi Proxy doanh nghiệp (Bypass Corporate Proxy)
Nếu bạn đang chạy trong môi trường mạng nội bộ bị kiểm soát (như ngân hàng, proxy doanh nghiệp), hãy sử dụng file cấu hình maven rỗng để bypass:
```bash
mvn test -s .agent/settings.xml
```
*(Hoặc trỏ tới đường dẫn file settings.xml trống của bạn)*

---

## 📊 Xem Báo Cáo Kiểm Thử (Allure Report)

Allure Report thu thập toàn bộ dữ liệu chạy thử bao gồm logs, screenshot khi có lỗi, video quay màn hình phiên chạy, và bảng thống kê kết quả API.

### Bước 1: Cài đặt Allure CLI (nếu chưa có)
* **macOS (Homebrew)**:
  ```bash
  brew install allure
  ```
* **Windows (Scoop)**:
  ```bash
  scoop install allure
  ```

### Bước 2: Tạo và khởi chạy báo cáo
Chạy lệnh sau để tự động tạo báo cáo HTML từ thư mục `allure-results` và mở trên trình duyệt:
```bash
allure serve allure-results
```

### Các thành phần đính kèm trong Allure:
1. **Screenshot**: Tự động chụp lại màn hình ngay tại thời điểm Test Case bị Fail (hoặc Pass) và đính kèm vào Step tương ứng.
2. **Video Recording**: Video ghi lại toàn bộ thao tác của Selenium trên Chrome dưới định dạng MP4/AVI, giúp dễ dàng tái hiện lỗi.
3. **HTML Performance & Accuracy Report**:
   * Hiển thị bảng so sánh trực quan các từ khóa mong đợi (Expected Keywords) so với từ khóa thực tế mà Chatbot trả về.
   * Tính toán tỷ lệ phần trăm chính xác (Accuracy %).
   * Biểu đồ thời gian phản hồi (Response Time) so với giới hạn cho phép (Threshold).

---

## 🔑 Chi Tiết Kỹ Thuật Đáng Chú Ý

### 1. Cơ Chế Xử Lý API Stream (SSE) của Chatbot
Chatbot sử dụng giao thức Server-Sent Events (SSE) để truyền dữ liệu dạng dòng (Stream). Thay vì trả về một gói JSON hoàn chỉnh ngay lập tức, API phản hồi liên tục các chunk dữ liệu.
* Trong `ApiClient.java`, phương thức `getAnswer` sẽ nhận toàn bộ stream response, phân tách theo các dòng mới và tìm kiếm dòng chứa sự kiện `"event":"thread.message.completed"`.
* Dữ liệu text phản hồi cuối cùng nằm trong payload của sự kiện này và được giải mã JSON để trích xuất câu trả lời chính xác nhất từ Chatbot.

### 2. Phép Đo Response Time (Thời Gian Phản Hồi)
* Nếu sử dụng phương thức đo mặc định của RestAssured (`response.getTime()`), hệ thống chỉ ghi nhận thời gian nhận được **Header đầu tiên** từ server (khoảng vài trăm mili-giây), điều này không phản ánh đúng trải nghiệm của người dùng đối với luồng Stream.
* Dự án áp dụng công thức đo thời gian toàn trình bằng hiệu số thời gian hệ thống (`System.currentTimeMillis()`) từ lúc bắt đầu gửi request cho đến khi dòng dữ liệu cuối cùng được tải xong hoàn toàn. Phép đo này phản ánh chính xác nhất hiệu năng thực tế của Chatbot.

### 3. Cấu hình Chạy Song Song (Parallel Execution)
Thông qua file `testng.xml`, framework cấu hình chạy song song cấp độ Class với 2 luồng (`parallel="classes" thread-count="2"`). Điều này giúp rút ngắn 50% tổng thời gian thực thi của dự án kiểm thử khi chạy đồng thời cả UI Suite và API Suite.

---
Chúc bạn thực hiện kiểm thử chatbot thành công và đạt độ ổn định cao!
