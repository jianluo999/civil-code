# 日志查看脚本
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$OutputEncoding = [System.Text.Encoding]::UTF8

$logDir = "$PSScriptRoot\..\logs"

Write-Host "=========================================" -ForegroundColor Green
Write-Host "  民法典生活游戏 - 日志查看工具" -ForegroundColor Green
Write-Host "=========================================" -ForegroundColor Green
Write-Host ""

if (!(Test-Path $logDir)) {
    Write-Host "日志目录不存在: $logDir" -ForegroundColor Red
    Write-Host "请先运行启动脚本" -ForegroundColor Yellow
    exit
}

Write-Host "可用的日志文件:" -ForegroundColor Cyan
$logFiles = Get-ChildItem -Path $logDir -Filter "*.log" | Sort-Object Name
for ($i = 0; $i -lt $logFiles.Count; $i++) {
    Write-Host "  [$($i+1)] $($logFiles[$i].Name)" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "请选择要查看的日志 (输入数字):" -ForegroundColor Cyan
$choice = Read-Host

if ($choice -match '^\d+$' -and [int]$choice -ge 1 -and [int]$choice -le $logFiles.Count) {
    $selectedLog = $logFiles[[int]$choice - 1].FullName
    Write-Host ""
    Write-Host "正在查看: $($logFiles[[int]$choice - 1].Name)" -ForegroundColor Green
    Write-Host "按 Ctrl+C 退出" -ForegroundColor Gray
    Write-Host "=========================================" -ForegroundColor Green
    
    # 实时查看日志
    Get-Content $selectedLog -Tail 50 -Wait
} else {
    Write-Host "无效选择" -ForegroundColor Red
}