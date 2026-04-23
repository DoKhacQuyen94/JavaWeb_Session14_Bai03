# Phần 1 – Phân tích Flash Sale Concurrency

## Input / Output

Input:
- productId
- quantity (ví dụ: 1)
- userId

Output:
- Thành công: tạo Order + trừ stock
- Thất bại:
    - Hết hàng
    - Hoặc hệ thống bận (conflict)

---

## Vấn đề

2 thread cùng lúc:

- Cùng đọc stock = 1
- Cùng check "đủ hàng"
- Cùng trừ → stock = -1

→ Bán lố (over-selling)

---

## Giải pháp đề xuất

### Cách 1: Optimistic Lock (@Version)

- Thêm field version vào Product
- Khi update:
  → nếu version thay đổi → throw OptimisticLockException

Ưu điểm:
- Không lock DB
- Performance tốt

---

### Cách 2: Pessimistic Lock (khóa cứng)

- Dùng:
  LockMode.PESSIMISTIC_WRITE

→ Khi 1 thread đọc:
- Thread khác phải chờ

Ưu điểm:
- Không bao giờ bán lố

Nhược:
- Có thể bị chậm khi nhiều user

---

## Chọn giải pháp

Flash Sale → ưu tiên:
- Không sai dữ liệu

→ Chọn: PESSIMISTIC LOCK

---

## Flow xử lý

1. beginTransaction()
2. lock product (PESSIMISTIC_WRITE)
3. kiểm tra stock
4. nếu đủ:
    - trừ stock
    - tạo order
5. commit()
6. nếu lỗi → rollback()