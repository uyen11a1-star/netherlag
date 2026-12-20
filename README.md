# Nether Lag Fix (Fabric, Minecraft 1.21.10)

Mod giảm lag ở Nether, tập trung vào **khối magma** và **pigman (zombified piglin)**.

## Phiên bản (lấy từ nguồn chính thức, không đoán)
| Thành phần | Giá trị | Nguồn |
|---|---|---|
| Minecraft | 1.21.10 | |
| Yarn | 1.21.10+build.2 | docs.fabricmc.net (migrating-mappings) |
| Fabric Loader | 0.17.0 | gradle.properties của FabricMC/fabric-api nhánh 1.21.10 |
| Fabric API | 0.138.4+1.21.10 | FabricMC/fabric-example-mod nhánh 1.21.10 |
| Loom | 1.11.7 | build.gradle của FabricMC/fabric-api nhánh 1.21.10 |
| Gradle | 9.0.0 | gradle-wrapper.properties của FabricMC/fabric-api nhánh 1.21.10 |
| Java | 21 | |

## Các hệ thống tối ưu
1. **AI LOD cho pigman**: xa người chơi thì AI chạy thưa (32/64/128 block). Pigman đang có mục tiêu luôn chạy đầy đủ.
2. **Player cache**: cache vị trí người chơi mỗi 5 tick, không phải tìm người gần nhất cho từng mob.
3. **Magma skip**: thực thể miễn lửa giẫm magma thì bỏ qua toàn bộ xử lý sát thương.
4. **Giới hạn pigman mỗi chunk** (mặc định TẮT, vì xóa mob ảnh hưởng farm vàng).
5. **Gộp item**: các stack giống nhau trong cùng một ô block được gộp lại (vàng, nugget...).
6. **Tải thích ứng**: MSPT cao thì tự giãn AI LOD mạnh hơn (tối đa x3).
7. **Client: cull pigman ở xa** (mặc định 48 block).
8. **Lệnh** `/netherlag stats` và `/netherlag reload` (cần quyền level 2).
9. **Config JSON** hot-reload tại `config/netherlag.json`.

## Build
```
./gradlew build
```
File jar nằm ở `build/libs/netherlag-1.0.0.jar` (bỏ file `-sources`).

## GitHub Actions
`.github/workflows/build.yml` build mỗi lần push/PR, upload jar làm artifact. Push tag dạng `v1.0.1` sẽ tự tạo GitHub Release kèm jar.
