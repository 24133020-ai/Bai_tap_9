# Spring Security – 3 ví dụ (Spring Boot 4.1.1 + Spring Security 7 + SQL Server)

| | Thư mục | Nội dung | Cổng | Database | Tài khoản thử (mật khẩu `123456`) |
|---|---|---|---|---|---|
| VD1 | `vd1-login-email` | Login bằng **email**, phân quyền ADMIN/USER, layout dùng fragment | 8088 | `webst4` | `admin@example.com` (ADMIN → /dashboard), `user@example.com` (USER → /) |
| VD2 | `vd2-custom-login` | Custom login bằng **username hoặc email**, `CustomUserDetails`, Layout Dialect, avatar | 8081 | `webst9` | `user01`, `admin01` (hoặc `user01@gmail.com`) |
| VD3 | `vd3-shop` | Shop: đăng ký + OTP mail, login session, quên mật khẩu, CRUD User/Product, tìm kiếm, phân trang, Cloudinary | 8080 | `webst3` | `admin` (ADMIN, tạo sẵn), còn lại tự đăng ký |

Mỗi ví dụ là một project Maven độc lập (3 cổng khác nhau nên chạy cùng lúc được).


## 1. Chuẩn bị 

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

Lệnh chạy thử: cd vd3-shop rồi 
mvn spring-boot:run. Mở http://localhost:8080

### Chạy thử khi chưa cài SQL Server (profile H2, dữ liệu nằm trong RAM)
```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=h2"
```

### Build thành file JAR rồi chạy
```powershell
mvn clean package -DskipTests
java -jar target\shop-springboot-4-1-1-1.0.0.jar
```
Build cả 3 ví dụ một lần: chạy `mvn clean package -DskipTests` ở thư mục gốc.

### Chạy bằng VS Code
Mở thư mục gốc → Run and Debug (Ctrl+Shift+D) → chọn **VD1 / VD2 / VD3** (file `.vscode/launch.json` đã đặt sẵn thư mục làm việc để đọc đúng `.env`) → F5. Hoặc dùng **Spring Boot Dashboard** ở thanh bên trái.

