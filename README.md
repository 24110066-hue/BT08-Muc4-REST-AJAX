# BT08 Mục 4 · REST API và AJAX

**Nguyễn Hữu Vinh · 24110066**

Quản lý danh mục thiết bị với Spring Boot 3.5.7, Java 21 và Spring Data JPA. Mỗi sản phẩm liên kết với một danh mục. Danh mục đang chứa sản phẩm cần được dọn hoặc chuyển sản phẩm sang danh mục khác trước khi xóa.

## Chạy trên Windows

1. Giải nén. Mở PowerShell đúng thư mục `BT08_Muc4_REST_AJAX` có `pom.xml` và `mvnw.cmd`.
2. Kiểm tra PowerShell dùng JDK 21 và khởi động ứng dụng. Lần chạy đầu, Maven Wrapper tải Maven và các thư viện.

```powershell
java -version
Get-Item .\pom.xml, .\mvnw.cmd
.\mvnw.cmd spring-boot:run
```

3. Mở http://localhost:8084. Dừng ứng dụng bằng `Ctrl+C`.

Ứng dụng mặc định dùng H2 trong thư mục `.data/` và tự tạo 7 danh mục, 15 sản phẩm vào lần khởi tạo đầu. Dữ liệu đã thao tác được lưu qua các lần tắt và mở lại.

### Chạy với MySQL

Chạy file `database/create-database.sql` trong MySQL Workbench để tạo schema `bt08_muc4_rest_ajax`. Sau đó trong PowerShell đặt thông tin kết nối của MySQL trên máy bạn và chạy profile `mysql`.

```powershell
$env:DB_USER = "root"
$env:DB_PASSWORD = "MAT_KHAU_MYSQL_CUA_BAN"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

MySQL dùng mặc định cổng 3306. Nếu khác, đặt thêm `$env:DB_URL = "jdbc:mysql://localhost:3307/bt08_muc4_rest_ajax"` và đổi cổng theo máy của bạn.

## Demo

- http://localhost:8084/admin/products — quản lý sản phẩm.
- http://localhost:8084/admin/categories — quản lý danh mục.
- Mở DevTools → Network → Fetch/XHR để thấy `$.ajax` gọi API với các phương thức GET, POST, PUT, DELETE. Form thêm và sửa mở trong hộp thoại. Bảng làm mới sau khi lưu hoặc xóa.
- Mỗi form nhận URL ảnh hoặc một tệp PNG/JPG tối đa 2 MB. Danh mục dùng trường `icon`; sản phẩm dùng `images` cho URL và `imageFile` cho tệp tải lên. Ảnh tải lên lưu trong cơ sở dữ liệu.

## Endpoint REST

| Thao tác | Phương thức | Product | Category |
| --- | --- | --- | --- |
| Danh sách | GET | `/api/product` | `/api/category` |
| Chi tiết | GET | `/api/product/{id}` | `/api/category/{id}` |
| Thêm | POST | `/api/product` | `/api/category` |
| Cập nhật | PUT | `/api/product/{id}` | `/api/category/{id}` |
| Xóa | DELETE | `/api/product/{id}` | `/api/category/{id}` |
| Tìm và phân trang | GET | `/api/product/search?keyword=laptop&page=0&size=5` | `/api/category/search?page=0&size=5` |

POST thành công trả `201 Created` và vị trí bản ghi mới. DELETE thành công trả `204 No Content`. Các trường lỗi gồm `400` (dữ liệu sai), `404` (không thấy ID) và `409` (trùng tên hoặc bản ghi đang được sử dụng).

POST và PUT chấp nhận `application/json`. Khi gửi tệp, dùng `multipart/form-data` với phần `data` kiểu `application/json` và phần tệp `imageFile` hoặc `icon`. Để bỏ ảnh cũ, truyền `removeImage: true`. Khi sửa dữ liệu mà để trống URL và không chọn tệp mới, ảnh hiện tại được giữ.

Ví dụ PowerShell tạo danh mục rồi thêm sản phẩm vào danh mục đó.

```powershell
$category = Invoke-RestMethod -Uri "http://localhost:8084/api/category" -Method Post `
  -ContentType "application/json; charset=utf-8" `
  -Body (@{ categoryName = "Thiết bị học tập" } | ConvertTo-Json)

Invoke-RestMethod -Uri "http://localhost:8084/api/product" -Method Post `
  -ContentType "application/json; charset=utf-8" `
  -Body (@{ productName = "Máy tính cầm tay"; price = 450000; quantity = 3; categoryId = $category.id } | ConvertTo-Json)
```

## Tổ chức mã nguồn

| Nơi xem | Nội dung |
| --- | --- |
| `src/main/java/vn/edu/hcmute/catalog/` | Entity, repository, service và controller |
| `*ApiController.java` | Khai báo API |
| `src/main/resources/templates/` | Template Thymeleaf và fragment header/footer |
| `src/main/resources/static/js/` | Gọi API bằng jQuery AJAX, render dữ liệu và quản lý form |
| `database/create-database.sql` | Tạo schema MySQL riêng cho mục 4 |

### Đối chiếu bài giảng

- `16_API RestFul.pdf` và `16_API RestFul_Springboot.pdf`, phần CRUD, JSON, các phương thức HTTP, `@RestController` và `ResponseEntity`.
- `HƯỚNG DẪN AJAX VỚI RESTFUL API TRONG SPRING BOOT.pdf`, phần jQuery AJAX, hộp thoại thêm/sửa/xóa và FormData. Ví dụ của bài giảng dùng JSP và đường dẫn đặt tên theo thao tác. Dự án dùng Thymeleaf cho trang bao ngoài, cùng đường dẫn tài nguyên `/api/category/{id}` và `/api/product/{id}` theo ví dụ Spring Boot REST.

## Đưa mã nguồn lên GitHub bằng Git

### Nếu tạo repository mới

Tạo repository trống `BT08-Muc4-REST-AJAX` trên GitHub. Trên màn hình tạo repo, để trống các tùy chọn README, license và .gitignore. Mở PowerShell ở thư mục chứa `pom.xml`, rồi chạy lần lượt.

```powershell
git init -b main
git add .
git status --short
git commit -m "BT08 muc 4: CRUD Product va Category qua REST AJAX"
git remote add origin "https://github.com/24110066-hue/BT08-Muc4-REST-AJAX.git"
git push -u origin main
```

Đổi tên tài khoản/repo trong URL nếu dùng repo khác. Nếu Git báo `Author identity unknown`, nhập email GitHub của bạn rồi chạy lại lệnh commit và các lệnh phía sau.

```powershell
git config user.name "Nguyen Huu Vinh"
git config user.email "EMAIL_GITHUB_CUA_BAN"
```

### Nếu nộp chung với repository đã có commit

Dùng bản clone mới để giữ lịch sử của repository. Ví dụ dưới đây thêm mục 4 vào thư mục `Muc4_REST_AJAX` trong repo `BT08`. Điều chỉnh URL và đường dẫn đã giải nén trước khi chạy.

```powershell
cd D:\Downloads
git clone "https://github.com/24110066-hue/BT08.git" "BT08-cap-nhat"
cd ".\BT08-cap-nhat"
robocopy "D:\Downloads\BT08_Muc4_REST_AJAX" ".\Muc4_REST_AJAX" /E /XD target .data .git
git add ".\Muc4_REST_AJAX"
git status --short
git commit -m "BT08 muc 4: CRUD Product va Category qua REST AJAX"
git push
```

Nếu đã có thư mục `Muc4_REST_AJAX` trong repo cũ, kiểm tra `git diff --cached` trước khi commit. Sau khi push, mở repo trên GitHub để xem commit và file `pom.xml`.
