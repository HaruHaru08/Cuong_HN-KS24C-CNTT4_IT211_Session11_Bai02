# Phân tích lỗi logic trong phương thức `updateStock`

## Quy tắc nghiệp vụ

1. Không cho phép số lượng tồn kho sản phẩm xuống dưới 0.
2. Sản phẩm phải tồn tại trong hệ thống để thực hiện cập nhật tồn kho.
3. Mọi thay đổi tồn kho phải được ghi nhận vào cơ sở dữ liệu.

## Các lỗi phát hiện

### Lỗi 1: Thiếu gọi `productRepository.save(product)`

**Dòng:** Sau `product.setStockQuantity(newStock);`

**Mô tả:** Phương thức cập nhật thuộc tính `stockQuantity` trên đối tượng `Product` trong bộ nhớ nhưng không gọi `productRepository.save(product)` để ghi thay đổi xuống cơ sở dữ liệu. Kết quả là mọi thay đổi tồn kho đều bị mất sau khi phương thức kết thúc.

**Vi phạm quy tắc:** Quy tắc số 3 — "Mọi thay đổi tồn kho phải được ghi nhận vào cơ sở dữ liệu."

### Lỗi 2: Sai kiểu ngoại lệ (Exception type)

**Dòng:** `throw new IllegalStateException("Resulting stock would be negative");`

**Mô tả:** Khi số lượng tồn kho kết quả âm, phương thức ném `IllegalStateException`. Tuy nhiên, đây là lỗi nghiệp vụ do tham số đầu vào không hợp lệ (quantityChange âm quá lớn), nên kiểu ngoại lệ phù hợp là `IllegalArgumentException`. `IllegalStateException` dùng cho trạng thái đối tượng không hợp lệ, không phải cho tham số sai.

**Vi phạm quy tắc:** Quy tắc số 1 — "Không cho phép số lượng tồn kho sản phẩm xuống dưới 0." (Xử lý sai cách)

---

## Tổng kết

Có **2 lỗi logic** trong phương thức `updateStock`:

| # | Lỗi | Dòng | Mức độ |
|---|-----|------|--------|
| 1 | Thiếu `productRepository.save(product)` | Sau `setStockQuantity` | Nghiêm trọng — dữ liệu không được lưu |
| 2 | Sai exception type (`IllegalStateException` thay vì `IllegalArgumentException`) | `throw new IllegalStateException(...)` | Trung bình — sai ngữ nghĩa |
