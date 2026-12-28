# MTR Signage (`mtrsignage`)

Fabric 1.20.1 addon for the server's MTR build (`MTR-fabric-4.0.5+1.20.1-destination-sign.jar`, the route-texture-offload fork).
Build: `./gradlew build` with `JAVA_HOME` = `../.toolchains/temurin-21.0.11/jdk-21.0.11+10` → `build/libs/mtrsignage-0.1.3.jar`.
It compiles against `../frankrailai/testenv/prodlike/mods/MTR-…-destination-sign.jar` (same sha1 as prod).

Install on the server **and on every player's client** (it registers a block and client-side renderers/mixins; Fabric registry
sync refuses clients without it).

## 0.1.4 — exits per slot, and selections made in the game are saved

New slots `mtrsignage_exit` and `mtrsignage_exit_stack`, so one sign can point to different exits in different slots.
Fixed: since Minecraft 1.20 a screen is not initialised again when it comes back, which is where 0.1.3 stored the choice, so
lines and platforms picked in the game for a slot were lost (slots written by script were fine).

## 0.1.3 — exit group and named picker

Selecting C keeps a single C group badge followed by C1/C2 and their own destinations, without duplicate small codes.
The compact, single-column picker shows names, indented children, full-name tooltips, group selection counts,
disabled boundary arrows and a selected-exit total. Saved C selections and packet/NBT format remain compatible.
Design-only Jev review: aesthetics 0.97, usability 0.93, functionality 0.99 (all accept).
See `RELEASE-0.1.3.md`. Deployed to the game server and client update source on 2026-10-03;
normal Multicraft restart and loaded-version/hash checks passed. See `DEPLOYMENT-0.1.3.md`.

## Exit information board — `mtrsignage:exit_board`
- Place against a wall; the block is the board's **bottom-left** cell seen from the front. The board is drawn `width` blocks to the
  right and `height` blocks up, flat on the wall (only the anchor block has a hitbox).
- Brush right-click → width 1–12, height 1–8, header row on/off, custom header text, and paged exit checkboxes.
- Header defaults to `出口|Exit`; use `|` to separate languages. A blank header uses this default.
- New boards and legacy boards without an explicit `all_exits` value start with **no exits selected**.
  Explicitly saved selections/all-exits mode remain intact. "Clear all" clears every page and all-exits mode, without changing
  the header checkbox or title.
- "All exits" includes future exits automatically when explicitly enabled. Unchecking any exit switches to manual selection.
  Unchecking "All exits" keeps the current selection; uncheck individual exits to remove them. A manual empty selection
  intentionally shows no exit rows. Exit selections are stored by name (renaming an exit requires reselecting it).
- NBT: `board_width`, `board_height`, `show_header`, `header_text`, `all_exits`, `selected_exit_count`, `selected_exit_<i>`.
  Old boards retain their dimensions and header setting; only explicitly stored exit selections are restored.
- Reads the exits of the MTR station it stands in (`EditStationScreen.getStationExits`): group letter tile followed by numbered
  child exit tiles (`getExitSignLetter`) and each destination on its own row (`getSignText`, squeezed when long).
  Exit codes are not repeated as small text. Greedy columns; a selected exit group never splits across
  columns. Dense boards shrink their rows/tiles and text instead of cancelling the whole board. Every destination remains
  in the layout, including on 1×1 boards; very dense boards naturally require a closer viewing distance.
- The header reserves positive text space even at width 1. Its checkbox explicitly restores the stored checked state
  (MTR's checkbox constructor parameter controls label visibility, not checked state).
- A thin silver-grey perimeter frame with inset content prevents text and tiles from overlapping the border.
- A reverse-wound, full-width/full-height silver-grey back replaces the old anchor-only square view.
- **Upgrade both server and every client to 0.1.2** for the new default-selection behavior.
  0.1.2 keeps the 0.1.1 packet/NBT format unchanged; versions before 0.1.1 use the old packet format.
  Do not install two versions of the addon at once.

## Exit board verification (0.1.2)
- `./gradlew build --offline` runs dependency-free layout regression checks via `exitBoardLayoutTest`, including 9,600
  random layouts across all supported dimensions, oversized exits, 1×1 headers, empty boards, and dense columns.
- In-game acceptance still required: brush → edit header/check exits → ESC → reopen; save/restart and reconnect;
  a 1×1 board with an exit containing many destinations; inspect silver backs in all four orientations.
- No production server/client installation or restart is performed by the build.

## Railway sign slots (inside the normal `mtr:railway_sign_*` blocks)
Registered through `assets/mtr/mtr_custom_resources.json` (MTR merges every pack's copy):

| sign id | draws |
|---|---|
| `mtrsignage_line` / `_flipped` | MTR's `line` slot, but with this slot's own route colours |
| `mtrsignage_platform` / `_flipped` | MTR's `platform` slot (roundel + destination) with this slot's own platforms |
| `mtrsignage_platform_id` | only the platform roundel(s) with the number, route-coloured (MTR `getDirectionArrow` at aspect 1); several platforms stand side by side like exit letters |
| `mtrsignage_exit` / `_flipped` | MTR's `exit_letter` slot with this slot's own exits, side by side (one exit also shows its destination) |
| `mtrsignage_exit_stack` / `_flipped` | this slot's own exits below each other, one row each with its destination |

- The slot's selection is stored in that slot's per-slot text `custom_text_<i>` as comma-separated ids
  (route colours for lines, platform ids for platforms, MTR's exit codes for exits: `A1` = 0x4131 = 16689). `RailwaySignTextDataMixin` makes MTR keep that text for our slots.
- In the sign screen, picking one of these slots opens MTR's list selector for that slot only (`RailwaySignScreenMixin`).
- Writing signs by script: e.g. `sign_length1:"mtrsignage_line",custom_text_1:"5358661,1787"`.

## Tested (2026-10-02)
- prodlike server: loads, sign NBT keeps per-slot ids (and still clears text on non-free slots), survives save + restart.
- dev client (`./gradlew runClient`): reaches the title screen with all mixins applied, no errors.
- Not yet seen in-game: the rendered board / slots and the screens — check on a real station after deploying.
