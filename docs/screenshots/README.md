# JavaFX Studio Screenshots

These screenshots are rendered directly from the live JavaFX 21 application (`Scene.snapshot`) and embedded in the root [README.md](../../README.md):

* `dashboard-light.png` — Overview & Accounts (Light Mode)
* `dashboard-dark-charts.png` — Dark Mode with Live Charts (`PieChart` + `BarChart`) and color-coded Activity Log
* `solid-lsp-canvas.png` — SOLID Studio (`L - LSP` tab) with live Before vs. After comparison and Geometry Canvas
* `patterns-concurrency.png` — Patterns & Concurrency Lab (Dark Mode) with Command Undo Stack, Observer Fraud Monitor, Multi-Currency Converter, and 1,000-transfer Deadlock-Free Stress Test

## Regenerate Screenshots Automatically

```powershell
.\scripts\run-gui.ps1 --capture-screenshots docs\screenshots
```
