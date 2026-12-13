# Spring Security – 3 ví dụ (Spring Boot 4.1.1 + Spring Security 7 + SQL Server)

| | Thư mục | Nội dung | Cổng | Database | Tài khoản thử (mật khẩu `123456`) |
|---|---|---|---|---|---|
| VD1 | `vd1-login-email` | Login bằng **email**, phân quyền ADMIN/USER, layout dùng fragment | 8088 | `webst4` | `admin@example.com` (ADMIN → /dashboard), `user@example.com` (USER → /) |
| VD2 | `vd2-custom-login` | Custom login bằng **username hoặc email**, `CustomUserDetails`, Layout Dialect, avatar | 8081 | `webst9` | `user01`, `admin01` (hoặc `user01@gmail.com`) |
| VD3 | `vd3-shop` | Shop: đăng ký + OTP mail, login session, quên mật khẩu, CRUD User/Product, tìm kiếm, phân trang, Cloudinary | 8080 | `webst3` | `admin` (ADMIN, tạo sẵn), còn lại tự đăng ký |

Mỗi ví dụ là một project Maven độc lập (3 cổng khác nhau nên chạy cùng lúc được).


## 1. Chuẩn bị máy

### 1.1 JDK
Cần **JDK 17 trở lên** (hướng dẫn gốc dùng JDK 26, nhưng 17/21/25/26 đều build được vì `pom.xml` đặt `java.version=17`).

```powershell
java -version      # phải >= 17
mvn -v             # xem dòng "Java version" - Maven dùng JDK theo JAVA_HOME
```
Nếu `mvn -v` báo Java thấp hơn 17, chỉnh biến môi trường `JAVA_HOME` trỏ đến JDK mới rồi mở lại terminal.

### 1.2 Về Tomcat 10.1.44 của bạn
Spring Boot 4 / Spring Framework 7 yêu cầu **Servlet 6.1 (Jakarta EE 11) → Tomcat 11**. Tomcat 10.1 chỉ là Servlet 6.0 nên **không deploy được WAR Boot 4 lên Tomcat 10.1.44**.

Bạn **không cần cài Tomcat riêng**: Spring Boot đã nhúng sẵn Tomcat, `mvn spring-boot:run` là chạy. Tomcat 10.1.44 chỉ dùng được nếu hạ xuống Spring Boot 3.5.x + Spring Security 6.5 (bài giảng `03_springsecurity6_1.pdf`), không phải 3 ví dụ này.

### 1.3 SQL Server 2022
1. Bật **TCP/IP**: *SQL Server Configuration Manager* → SQL Server Network Configuration → Protocols → **TCP/IP = Enabled** → Properties → tab IP Addresses → mục **IPAll**: TCP Port = `1433` → khởi động lại service SQL Server.
2. Bật đăng nhập SQL: SSMS → chuột phải server → Properties → Security → **SQL Server and Windows Authentication mode**; Security → Logins → `sa` → đặt mật khẩu, bỏ Disabled → restart service.
3. Tạo database: mở `database/create-databases.sql` trong SSMS (hoặc VS Code với extension *SQL Server (mssql)*) và chạy. Hibernate tự tạo **bảng**, nhưng không tự tạo **database**.
4. Nếu dùng bản Express có tên instance (`localhost\SQLEXPRESS`), đổi `DB_URL` thành  
   `jdbc:sqlserver://localhost;instanceName=SQLEXPRESS;databaseName=webst3;encrypt=false;trustServerCertificate=true`


## 2. Chạy từng ví dụ

Quy tắc chung: **luôn `cd` vào thư mục của ví dụ** rồi mới chạy, vì file `.env` được đọc theo thư mục hiện tại.

### VD1 / VD2
```powershell
cd vd1-login-email                 # hoặc vd2-custom-login
copy .env.example .env             # mở .env, sửa DB_PASSWORD thành mật khẩu và user trên máy
mvn spring-boot:run
```
Mở http://localhost:8088 (VD1) hoặc http://localhost:8081 (VD2). Dữ liệu mẫu tự tạo ở lần chạy đầu.

### VD3 (Shop)
```powershell
cd vd3-shop
copy .env.example .env
notepad .env
mvn spring-boot:run
```
Trong `.env` cần điền:

| Biến | Ý nghĩa |
|---|---|
| `DB_PASSWORD` | Mật khẩu `sa` |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | Gmail + **App Password** 16 ký tự (bật xác minh 2 bước, vào *Google Account → Security → App passwords*; mật khẩu Gmail thường sẽ bị từ chối) |
| `CLOUDINARY_*` | 3 giá trị ở Cloudinary Dashboard |
| `ADMIN_*` | (tuỳ chọn) tài khoản admin tạo sẵn, mặc định `admin` / `123456` |

**Chưa có Gmail hoặc Cloudinary vẫn chạy được:**
- `MAIL_ENABLED=false` → không gửi mail, mã OTP **in ra console** (dòng `WARN ... OTP cho abc@x.com là: 123456`).
- Bỏ trống ảnh khi thêm sản phẩm → không cần Cloudinary. Nếu chọn ảnh mà chưa cấu hình, form báo "Chưa cấu hình Cloudinary" chứ không lỗi 500.

Luồng nên thử: `/register` → nhận OTP → `/verify-otp` → `/login` · `/forgot-password` → OTP → `/reset-password` · đăng nhập `admin` → **Users** (tìm kiếm, phân trang, thêm/sửa/xóa) · **Products** (thêm kèm ảnh, sửa, xóa).

### Chạy thử khi chưa cài SQL Server (profile H2, dữ liệu nằm trong RAM)
```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=h2"
```
(Trong PowerShell bắt buộc để dấu `"` quanh tham số `-D`.)

### Build thành file JAR rồi chạy
```powershell
mvn clean package -DskipTests
java -jar target\shop-springboot-4-1-1-1.0.0.jar
```
Build cả 3 ví dụ một lần: chạy `mvn clean package -DskipTests` ở thư mục gốc.

### Chạy bằng VS Code
Mở thư mục gốc → Run and Debug (Ctrl+Shift+D) → chọn **VD1 / VD2 / VD3** (file `.vscode/launch.json` đã đặt sẵn thư mục làm việc để đọc đúng `.env`) → F5. Hoặc dùng **Spring Boot Dashboard** ở thanh bên trái.

---

## 3. Xử lý lỗi thường gặp

| Triệu chứng | Nguyên nhân / cách xử lý |
|---|---|
| `Login failed for user 'sa'` | Sai mật khẩu, hoặc chưa bật Mixed Mode / chưa enable `sa` (mục 1.3) |
| `The TCP/IP connection to the host localhost, port 1433 has failed` | Chưa bật TCP/IP hoặc chưa restart service SQL Server |
| `Cannot open database "webst3" requested by the login` | Chưa chạy `database/create-databases.sql` |
| `invalid target release: 17` / `release version 17 not supported` | JDK đang dùng < 17 (xem `mvn -v`) |
| `Port 8080 was already in use` | Đặt `SERVER_PORT=8090` trong `.env` |
| Mail lỗi `535 Authentication failed` | Dùng App Password, không dùng mật khẩu Gmail; hoặc tạm đặt `MAIL_ENABLED=false` |
| VS Code báo đỏ `getXxx()` / `builder()` | Cài Lombok extension, rồi `Ctrl+Shift+P` → *Java: Clean Java Language Server Workspace* |
| Tiếng Việt bị lỗi font | File phải lưu UTF-8 (đã cấu hình `files.encoding`) |
| Lần đầu `mvn` rất chậm | Đang tải thư viện về `~/.m2`, lần sau nhanh |

---

## 4. Đưa lên Git / GitHub

Repo đã có sẵn `.gitignore` chặn `target/` và **`.env`** (chứa mật khẩu DB, Gmail, Cloudinary). Mình đã thử thật: `.env` bị bỏ qua, `.env.example` vẫn được commit.

### 4.1 Cài đặt một lần
```powershell
git --version                                   # chưa có thì cài từ https://git-scm.com
git config --global user.name  "Ten Cua Ban"
git config --global user.email "email-dang-ky-github@example.com"
```

### 4.2 Tạo repo rỗng trên GitHub
GitHub → **New repository** → đặt tên (vd `spring-security-3vd`) → **không** tick "Add a README / .gitignore / license" (để repo rỗng) → Create.

### 4.3 Commit và push
Chạy ở **thư mục gốc** `spring-security-3vd`:
```powershell
git init -b main
git status                                      # kiểm tra: KHÔNG thấy .env trong danh sách
git add .
git commit -m "Spring Security: 3 vi du (login email, custom login, shop)"

git remote add origin https://github.com/<ten-github-cua-ban>/spring-security-3vd.git
git push -u origin main
```
Lần push đầu GitHub sẽ yêu cầu đăng nhập. **Mật khẩu tài khoản không dùng được nữa**, hãy dùng một trong hai cách:
- **Git Credential Manager** (đi kèm Git for Windows): cửa sổ trình duyệt hiện lên, đăng nhập GitHub là xong.
- **Personal Access Token**: GitHub → Settings → Developer settings → Personal access tokens → tạo token có quyền `repo`, dán vào ô password.

Làm bằng giao diện VS Code: biểu tượng **Source Control** (Ctrl+Shift+G) → *Initialize Repository* → nhập message → Commit → *Publish Branch* (VS Code tự tạo repo GitHub nếu bạn đăng nhập).

### 4.4 Các lần sau
```powershell
git add .
git commit -m "mo ta thay doi"
git push
```

### 4.5 Nếu lỡ commit `.env`
Chỉ xóa file khỏi commit là **chưa đủ** vì mật khẩu vẫn nằm trong lịch sử Git. Hãy **đổi/thu hồi ngay** mật khẩu `sa`, Gmail App Password, Cloudinary API secret. Sau đó mới dọn lịch sử.

> **Lưu ý về file PDF hướng dẫn:** phần `.env` mẫu trong PDF có `MAIL_PASSWORD` và `CLOUDINARY_API_SECRET` trông như giá trị thật. Nếu chúng là của bạn hoặc của giảng viên, đừng đưa vào Git và nên thu hồi/tạo lại.

---

## 5. Những chỗ khác với hướng dẫn gốc

Mình bám sát 3 file hướng dẫn, chỉ đổi khi code mẫu sẽ lỗi hoặc có lỗ hổng:

| Chỗ | Hướng dẫn gốc | Bản này |
|---|---|---|
| Java | JDK 26 | `java.version=17` (JDK ≥ 17 đều build) |
| Tomcat | – | Dùng Tomcat nhúng của Boot (lý do ở mục 1.2) |
| Role ban đầu (VD3) | Tự `INSERT INTO roles` bằng SQL | Tự tạo `ROLE_USER`, `ROLE_ADMIN` + 1 tài khoản admin khi khởi động (`DataInitializer`) |
| Sửa/xóa Product (VD3) | User nào cũng sửa/xóa được product của người khác | Chỉ chủ sở hữu hoặc ADMIN; nút Edit/Delete ẩn với người khác |
| Xóa User còn product (VD3) | Lỗi 500 do khóa ngoại | Báo "còn N sản phẩm, hãy xóa trước" |
| Form sửa User (VD3) | Khi validate lỗi, `id` mất → URL form hỏng | Controller gán lại `id` |
| `th:action` form Product | Chuỗi trần `'/products/create'` (hỏng khi có context-path) | Dùng `@{...}` |
| Resend OTP | Gửi OTP cho email bất kỳ | Chỉ gửi cho tài khoản tồn tại và chưa kích hoạt |
| Redirect kèm email | Ghép chuỗi `?email=` + email (hỏng với ký tự `+`) | Dùng `addAttribute` để tự mã hóa |
| `ProductRepository.search` | `join fetch` + `Page` không có `countQuery` | Thêm `countQuery` riêng |
| `maximumSessions(1)` | Thiếu `HttpSessionEventPublisher` và `equals/hashCode` của principal nên không hiệu lực | Bổ sung cả hai |
| Quyền (authority) | Lambda `GrantedAuthority` (không serialize tốt) | `SimpleGrantedAuthority` |
| `ErrorController` | Class không có handler | Bỏ, dùng `error.html` mặc định của Boot |
| Gửi mail lỗi / chưa cấu hình | Lỗi 500 | Báo lỗi trên form; có chế độ `MAIL_ENABLED=false` |
| Bean `characterEncodingFilter` | Phải bật `allow-bean-definition-overriding` | Đổi tên bean, không cần bật |

## 6. Hạn chế đã biết
- Đăng ký nhập sai email thì username/email đó bị giữ ở trạng thái chưa kích hoạt; hiện chưa có chức năng dọn tài khoản chưa xác nhận.
- `forgot-password` báo rõ "Email không tồn tại" (như hướng dẫn gốc) nên có thể dò email đã đăng ký.
- Mật khẩu mặc định `123456` của admin chỉ phù hợp để học; đặt `ADMIN_PASSWORD` khác khi đưa lên server thật.
- Ảnh sản phẩm lưu dạng `url|public_id` trong một cột (theo hướng dẫn) để xóa được ảnh trên Cloudinary.
