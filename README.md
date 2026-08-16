# MacroV1

### Một mod được làm ra chơi chơi, dùng để treo máy hoặc làm các tác vụ. Rất phù hợp cho việc cày cuốc trong các máy chủ SkyBlock, RPG,... 

> Phiên bản hiện tại: **1.1.0** — hỗ trợ Minecraft **1.21.11** (Fabric).

## Các phím tắt mặc định

- `F7`: Mở menu quản lí macro
- `F8`: Bắt đầu macro
- `F9`: Bắt đầu/dừng quay macro
- `F10`: Dừng quá trình macro
- `F11`: Tạm dừng/tiếp tục chạy macro

> Giao diện hỗ trợ tiếng Việt (`vi_vn`) và tiếng Anh (`en_us`), tự chuyển theo ngôn ngữ game của bạn.

## Lệnh

```text
/macro list
/macro create <name>
/macro select <name>
/macro record start <name>
/macro record stop
/macro play
/macro play <name>
/macro play loop <count> <delayTicks>
/macro play forever <delayTicks>
/macro stop
/macro pause
/macro clear
/macro rename <name>
/macro delete
/macro duplicate
/macro folder
/macro add wait <ticks>
/macro add chat <message>
/macro add command <command>
/macro add key <key> <ticks>
/macro add key-down <key>
/macro add key-up <key>
/macro settings show
/macro settings loop <count> <delayTicks>
/macro settings random-delay <minTicks> <maxTicks>
/macro settings stop-on-death <true|false>
/macro settings stop-on-screen <true|false>
/macro settings minimum-health <health>
/macro settings hotkey <none|F1|F2|F3|F4|F5|F6|F7|F8|F9|F10|F11|F12>
/macro settings server current
/macro settings server clear
/macro settings server <address>
```

### Lưu ý về `/macro play`

Lệnh `/macro play` không có tham số sẽ chạy **macro đang được chọn** hiện tại. Để tránh nhầm lẫn, hãy dùng `/macro select <name>` trước, hoặc ghi rõ tên: `/macro play <name>`.

# Lưu ý nhỏ:
- Mod được làm ra khá sơ sài nên sẽ có một số lỗi không đáng có và sẽ được tôi khắc phục vào một dịp đẹp trời :v