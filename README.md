# Hệ thống Quản lý Phòng tranh (Artwork Gallery) - Module Bảo Mật & Phân Quyền

Dự án này là module bảo mật và phân quyền truy cập tác phẩm nghệ thuật cho hệ thống quản lý phòng tranh (Artwork Gallery) sử dụng Spring Boot, Spring Security, Spring Data JPA, và JWT.

---

## BÁO CÁO TÍCH HỢP BẢO MẬT & PHÂN QUYỀN

### 1. Phân biệt Access Token và Refresh Token

| Tiêu chí | Access Token | Refresh Token |
| :--- | :--- | :--- |
| **Mục đích** | Được gửi kèm theo mỗi request HTTP (trong header `Authorization: Bearer <token>`) để xác thực và ủy quyền trực tiếp vào các API nghiệp vụ của phòng tranh. | Dùng duy nhất tại endpoint `/api/gallery/auth/refresh` để xin cấp lại một Access Token mới khi Access Token cũ đã hết hạn. |
| **Vòng đời (Lifecycle)** | Thời gian sống ngắn (ví dụ: 15 phút) nhằm giảm thiểu rủi ro bảo mật nếu token bị đánh cắp. | Thời gian sống dài hơn nhiều (ví dụ: 7 ngày) giúp duy trì phiên làm việc liền mạch cho người dùng mà không cần đăng nhập lại từ đầu. |
| **Lưu trữ phía Client** | Nên lưu trong **Memory** (biến cục bộ của Javascript/React/Vue/Angular) để tránh bị tấn công XSS truy cập trực tiếp. | Nên lưu trong **HTTP-Only Cookie** với thuộc tính `Secure` và `SameSite=Strict`. Điều này ngăn chặn Javascript phía Client truy cập trực tiếp vào token. |

---

### 2. Rủi ro lộ Token & Phương án phòng ngự bằng thiết kế Database (`TokenSession`)

#### Rủi ro khi bị lộ Token:
- **Nếu lộ Access Token**: Kẻ tấn công có thể giả mạo danh tính của nghệ sĩ hoặc admin để truy cập trái phép. Tuy nhiên, thời gian tấn công bị giới hạn trong 15 phút.
- **Nếu lộ Refresh Token**: Kẻ tấn công có thể liên tục xin cấp Access Token mới để chiếm quyền kiểm soát tài khoản lâu dài (lên tới 7 ngày hoặc hơn).

#### Cơ chế phòng ngự với cờ `is_revoked` và `is_expired` trong `TokenSession`:
Hệ thống lưu trữ phiên làm việc của người dùng trong bảng `token_sessions`.
1. **Kiểm soát chủ động (Logout/Đăng xuất)**: Khi người dùng thao tác đăng xuất, hệ thống lập tức sử dụng Java Stream API quét toàn bộ các phiên làm việc đang hoạt động của tài khoản đó trong database, cập nhật cờ `is_revoked = true` và `is_expired = true`.
2. **Cơ chế chặn lọc kép (Double-check Filter)**: Tại `JwtTokenFilter`, ngoài việc kiểm tra tính toàn vẹn của chuỗi JWT (chữ ký HS256 và hạn dùng trên claim), hệ thống thực hiện truy vấn cơ sở dữ liệu bắt buộc:
   - Nếu Access Token tương ứng thuộc về một `TokenSession` có cờ `is_revoked = true` hoặc `is_expired = true`, hệ thống lập tức từ chối và trả về lỗi **401 Unauthorized**.
   - Do đó, ngay sau khi đăng xuất, Access Token cũ lập tức bị vô hiệu hóa hoàn toàn trên hệ thống.

---

### 3. Phân quyền và Lọc dữ liệu tác phẩm nghệ thuật bằng Java Stream API

Tại API `GET /api/gallery/artworks`, dữ liệu trả về cho client sẽ được cá nhân hóa và bảo mật tùy thuộc vào vai trò của người gọi thông qua bộ lọc Java Stream API:

- **Với quyền `ROLE_ADMIN`**: Quản trị viên được xem toàn bộ tác phẩm nghệ thuật có trong hệ thống (bao gồm cả tác phẩm chưa xuất bản `is_published = false`).
- **Với quyền `ROLE_ARTIST`**: Nghệ sĩ chỉ được phép xem các tác phẩm đã xuất bản công khai (`is_published = true`) **CỘNG VỚI** các tác phẩm chưa xuất bản do chính họ sở hữu (`owner_id` khớp với ID tài khoản đang đăng nhập).

#### Logic code sử dụng Stream API:
```java
return allArtworks.stream()
    .filter(artwork -> {
        if (isAdmin) {
            return true; // Admin được xem tất cả
        }
        if (isArtist) {
            // Artist xem tác phẩm công khai OR tác phẩm ẩn của chính mình
            return artwork.isPublished() || 
                (artwork.getOwner() != null && artwork.getOwner().getId().equals(currentAccountId));
        }
        return artwork.isPublished(); // Khác chỉ xem tác phẩm công khai
    })
    .map(artwork -> mapToDTO(artwork))
    .collect(Collectors.toList());
```
Nghiêm cấm hoàn toàn việc sử dụng cấu trúc mảng (array) trong logic lọc dữ liệu này để đảm bảo tính an toàn dữ liệu và tối ưu hiệu năng xử lý luồng.
