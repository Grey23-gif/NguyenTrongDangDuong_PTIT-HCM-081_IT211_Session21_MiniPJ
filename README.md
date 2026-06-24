# MediCore API

MediCore API là backend Spring Boot nguyên khối cho chuỗi phòng khám Eco-Health. Dự án số hóa các nghiệp vụ quản lý bác sĩ, bệnh nhân, thuốc, đặt lịch khám, kê đơn thuốc và bảo mật dữ liệu y tế bằng JWT access token/refresh token.

## Công nghệ chính

- Java 17
- Spring Boot 4.1
- Spring Web, Spring Security, Spring Data JPA, Bean Validation
- JWT với `io.jsonwebtoken`
- H2 Database cho demo
- SLF4J/Logback để ghi log
- JUnit, Mockito, MockMvc
- Jacoco để xuất báo cáo coverage

## Cách chạy dự án

```bash
./gradlew bootRun
```

Trên Windows:

```bash
.\gradlew.bat bootRun
```

Ứng dụng chạy tại:

```text
http://localhost:8080
```

H2 Console:

```text
http://localhost:8080/h2-console
```

Thông tin H2:

- JDBC URL: `jdbc:h2:mem:medicore_db`
- User: `sa`
- Password: để trống

## Tài khoản demo

| Vai trò | Tài khoản | Mật khẩu |
| --- | --- | --- |
| ADMIN | `admin` | `admin123` |
| DOCTOR | `doctor1` | `doctor123` |
| DOCTOR | `doctor2` | `doctor123` |
| PATIENT | `patient1` | `patient123` |
| PATIENT | `patient2` | `patient123` |

## Cấu trúc phân tầng

```text
com.rikkei.minipj
├── config            # Cấu hình Security, seed dữ liệu demo
├── controller        # REST Controller, nhận request và trả response
├── dto
│   ├── common        # ApiResponse, ErrorResponse dùng chung
│   ├── request       # DTO nhận dữ liệu từ client
│   └── response      # DTO trả dữ liệu về client
├── entity            # Entity JPA và enum nghiệp vụ
├── exception         # Exception riêng và GlobalExceptionHandler
├── mapper            # Chuyển đổi Entity -> Response DTO
├── repository        # Spring Data JPA Repository
├── security          # JWT service, filter, entry point, access denied handler
└── service           # Xử lý nghiệp vụ, phân quyền dữ liệu và logging
```

## Bảo mật JWT

Hệ thống dùng 2 loại token:

- Access token: thời gian sống ngắn, dùng để gọi API nghiệp vụ.
- Refresh token: thời gian sống dài, dùng để cấp access token mới.

Khi người dùng logout hoặc Admin thu hồi quyền truy cập, token được đánh dấu thu hồi trong bảng `token_records`. JWT filter kiểm tra đồng thời chữ ký token, loại token, thời hạn và trạng thái revoke trong database. Token hết hạn hoặc bị thu hồi sẽ trả về `401 Unauthorized`.

## Phân quyền

- ADMIN: quản lý tài khoản, bác sĩ, bệnh nhân, thuốc và thu hồi token.
- DOCTOR: xem lịch khám của chính mình, kê đơn thuốc cho lịch khám của mình.
- PATIENT: xem hồ sơ cá nhân, đặt lịch khám, xem lịch sử đơn thuốc của chính mình.

Các endpoint nghiệp vụ dùng `@PreAuthorize` để kiểm soát quyền cấp độ hàm.

## API chính

### Auth

- `POST /api/v1/auth/login`
- `POST /api/v1/auth/refresh-token`
- `POST /api/v1/auth/logout`

### Admin User

- `GET /api/v1/admin/users`
- `POST /api/v1/admin/users`
- `PUT /api/v1/admin/users/{id}`
- `DELETE /api/v1/admin/users/{id}`
- `POST /api/v1/admin/users/{id}/revoke-token`

### Doctor

- `GET /api/v1/doctors`
- `GET /api/v1/doctors/{id}`
- `POST /api/v1/doctors`
- `PUT /api/v1/doctors/{id}`
- `DELETE /api/v1/doctors/{id}`
- `GET /api/v1/doctors/me/appointments?date=2026-06-25`

### Patient

- `GET /api/v1/patients`
- `GET /api/v1/patients/{id}`
- `GET /api/v1/patients/me`
- `PUT /api/v1/patients/me`

### Medicine

- `GET /api/v1/medicines`
- `GET /api/v1/medicines/{id}`
- `POST /api/v1/medicines`
- `PUT /api/v1/medicines/{id}`
- `DELETE /api/v1/medicines/{id}`

### Appointment

- `POST /api/v1/appointments`
- `GET /api/v1/appointments/me`
- `GET /api/v1/appointments/{id}`

### Prescription

- `POST /api/v1/prescriptions`
- `GET /api/v1/prescriptions/{id}`
- `GET /api/v1/patients/me/prescriptions`
- `GET /api/v1/doctors/me/prescriptions`

## Log cần quan sát khi demo

Các log quan trọng đã được đặt ở tầng service/security. Có thể xem trực tiếp trên console hoặc trong file:

```text
logs/medicore-api.log
```

- Đăng nhập thành công.
- Cấp access token mới.
- Lưu token vào database.
- Thu hồi token khi logout.
- Admin thu hồi token hoặc vô hiệu hóa tài khoản.
- Bệnh nhân đặt lịch khám.
- Bác sĩ tạo đơn thuốc.
- Token hết hạn, token không hợp lệ hoặc token đã bị thu hồi.
- Lỗi dữ liệu đầu vào và lỗi hệ thống.

## Chạy test và xuất Jacoco

```bash
.\gradlew.bat test
```

Báo cáo Jacoco:

```text
build/reports/jacoco/test/html/index.html
```

## Postman

Collection nằm tại:

```text
postman/MediCore_API.postman_collection.json
```

Flow bảo mật trong Postman:

1. Login thành công để lấy access token và refresh token.
2. Gọi API bằng access token.
3. Dùng refresh token để cấp access token mới.
4. Logout để revoke token.
5. Dùng lại token đã revoke và kiểm tra hệ thống trả về `401 Unauthorized`.
