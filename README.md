# Seasonal Chests

<img src="https://github.com/GangYiDan/seasonal-chests/releases/download/v1.0.0/seasonal-chests-icon-512.png" width="200" alt="Seasonal Chests icon">

Date-aware festive chest skins for **Minecraft 26.3** (Fabric, client-side).

**[Download the latest release](https://github.com/GangYiDan/seasonal-chests/releases/latest)** · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/seasonal-chests)

On every launch the mod reads your system date and swaps the chest textures for whichever festival or season is nearby: a red-and-gold present for Christmas, orange-and-black for Halloween, red-and-gold for Lunar New Year, pink-and-white for Valentine's, and cherry-blossom, ocean-blue, maple-orange or frost palettes for spring, summer, autumn and winter. Single chests, double chests (both halves stay aligned), trapped chests and the chest icons in your inventory and hand all change together.

Open the pause menu and press **Seasonal Chests** to pick any of the nine looks by hand, or use the two reset buttons: one restores the plain vanilla chest, the other snaps back to whatever the current date calls for.

## Requirements

- Minecraft 26.3
- Fabric Loader 0.16+
- Fabric API (screen + lifecycle modules)
- Client only — servers need nothing

## Date rules

| Period | Look |
| --- | --- |
| 12-24 – 12-26 | Christmas (red & gold) |
| 10-24 – 11-02 | Halloween (orange & black) |
| Lunar New Year, 3 days before New Year's Eve – the 15th day (2026–2040 table) | Lunar New Year (red & gold) |
| 02-07 – 02-14 | Valentine's (pink & white) |
| 03 – 05 | Spring (cherry blossom) |
| 06 – 08 | Summer (ocean blue) |
| 09 – 11 | Autumn (maple orange) |
| 12 – 02 | Winter (frost) |

## Config

Manual picks are written to `config/seasonalchests.txt`:

```
force=auto
```

Set `force` to `auto` (or delete the file) to follow the date again, or to one of `vanilla`, `christmas`, `halloween`, `cny`, `valentine`, `spring`, `summer`, `autumn`, `winter` to pin a look.

## Localisation

UI text uses vanilla translation keys with bundled `zh_cn`, `zh_tw`, `en_us`, `ja_jp`, `ko_kr`, `fr_fr`, `de_de`, `es_es`, `ru_ru` and `pt_br`; other languages fall back to English.

## 简体中文

一个纯客户端的 Fabric 模组，让箱子全年都带节日感。每次启动时读取系统日期，自动把箱子贴图换成当下时段的节日或季节外观：圣诞红金礼物盒、万圣节橙黑、春节红金、情人节粉白，其余时间按月份走春季樱花、夏季海蓝、秋季枫橙、冬季冰雪。单箱、大型箱子、陷阱箱以及背包/手持的箱子图标会一起变化。

按 ESC 打开暂停菜单，点「四季箱子」可手动挑九种外观，下方还有两个复原按钮：还原为原版完整箱子、按当天日期重新匹配。手动选择会写进 `config/seasonalchests.txt`。

界面文字全部走原版语言系统，内置十种语言。

**[下载最新版本](https://github.com/GangYiDan/seasonal-chests/releases/latest)** · [CurseForge 项目页](https://www.curseforge.com/minecraft/mc-mods/seasonal-chests)

## License

MIT
