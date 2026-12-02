# 一键构建单 jar：先构建前端，再打包后端（前端 dist 会被自动复制进 jar）

$root = Split-Path -Parent $MyInvocation.MyCommand.Path

Write-Host "==> 构建前端..."
Push-Location (Join-Path $root "TaskFlow\frontend")
try {
    npm run build
    if ($LASTEXITCODE -ne 0) {
        throw "前端构建失败"
    }
}
finally {
    Pop-Location
}

Write-Host "==> 打包后端..."
Push-Location (Join-Path $root "TaskFlow\taskflow")
try {
    mvn package
    if ($LASTEXITCODE -ne 0) {
        throw "后端打包失败"
    }
}
finally {
    Pop-Location
}

$jar = Join-Path $root "TaskFlow\taskflow\target\taskflow-0.0.1-SNAPSHOT.jar"
if (Test-Path $jar) {
    Write-Host "完成：$jar"
    Write-Host "运行：java -jar `"$jar`" --server.port=8081"
}
else {
    throw "未找到 jar：$jar"
}
