# Compila, instala e publica o Bravo Car.
# Uso: .\bravo-car.ps1              compila e instala pelo cabo USB (versão de desenvolvimento)
#      .\bravo-car.ps1 -Remoto      idem, pela rede (endereço em aparelho.local.ps1)
#      .\bravo-car.ps1 -Instalador [-Notas "o que mudou"]
#                                   gera em instalador\: BravoCar.apk + versao.json (o que vai para o GitHub)
#                                   e guarda uma cópia com a versão no nome em instalador\versoes\
#      .\bravo-car.ps1 -Publicar    envia o instalador já gerado como nova Release no GitHub (precisa do gh logado)
#      .\bravo-car.ps1 -Loja        gera o pacote .aab para a Google Play (canal sem atualizador)
#
# Ferramentas: JDK 17 e Android SDK. Por padrão em C:\Projeto\ferramentas; mude com $env:BRAVO_FERRAMENTAS.
# Aparelho de testes (serial USB e endereço pela rede): scripts\aparelho.local.ps1 (não vai para o GitHub), ex.:
#   $serialUsb = 'ABC123'; $enderecoRede = '100.x.y.z:5555'
param([switch]$Remoto, [switch]$Instalador, [switch]$Publicar, [switch]$Loja, [string]$Notas = '')
$projeto = Split-Path $PSScriptRoot -Parent
$f = if ($env:BRAVO_FERRAMENTAS) { $env:BRAVO_FERRAMENTAS } else { 'C:\Projeto\ferramentas' }
$env:JAVA_HOME = "$f\jdk17"
$env:JAVA_TOOL_OPTIONS = "-Djdk.net.unixdomain.tmpdir=$f\tmp"
$env:GRADLE_USER_HOME = "$f\gradle-home"
$saida = "$projeto\app\build\outputs"

$gradle = Get-Content "$projeto\app\build.gradle" -Raw
$nome = [regex]::Match($gradle, "versionName '([^']+)'").Groups[1].Value
$codigo = [int][regex]::Match($gradle, 'versionCode (\d+)').Groups[1].Value

if ($Publicar) {
    # sempre o mesmo nome: .../releases/latest/download/BravoCar.apk baixa direto a última versão
    $apk = "$projeto\instalador\BravoCar.apk"
    if (-not (Test-Path $apk)) { Write-Host "Gere antes: .\bravo-car.ps1 -Instalador"; exit 1 }
    # versao.json é UTF-8 sem BOM: sem -Encoding, o PowerShell 5.1 lê como ANSI e quebra os acentos
    $aviso = Get-Content "$projeto\instalador\versao.json" -Raw -Encoding UTF8 | ConvertFrom-Json
    if ($aviso.versionCode -ne $codigo) { Write-Host 'versao.json não é desta versão. Gere de novo com -Instalador.'; exit 1 }
    if ((Get-FileHash $apk -Algorithm SHA256).Hash.ToLower() -ne $aviso.sha256) {
        Write-Host 'BravoCar.apk não confere com o versao.json. Gere de novo com -Instalador.'; exit 1
    }
    $texto = if ($aviso.notas) { $aviso.notas } else { "Bravo Car $nome" }
    # a nota vai por arquivo UTF-8: passada como argumento, o PowerShell 5.1 também troca os acentos
    $arqNotas = Join-Path $env:TEMP "bravo-car-notas-$nome.md"
    [IO.File]::WriteAllText($arqNotas, $texto, (New-Object Text.UTF8Encoding($false)))
    Push-Location $projeto
    gh release create "v$nome" $apk "$projeto\instalador\versao.json" --title "Bravo Car $nome" --notes-file $arqNotas
    $ok = $LASTEXITCODE -eq 0
    Pop-Location
    if ($ok) { Write-Host "Publicada a versão $nome. Os celulares vão achá-la em até um dia." }
    exit [int](-not $ok)
}

$tarefa = if ($Loja) { 'testLojaDebugUnitTest lintLojaRelease bundleLojaRelease' }
          elseif ($Instalador) { 'testDiretoDebugUnitTest lintDiretoRelease assembleDiretoRelease -Pinstalador' }
          else { 'assembleDiretoDebug' }
$gradlew = if (Test-Path "$f\gradle-8.13\bin\gradle.bat") { "`"$f\gradle-8.13\bin\gradle.bat`"" } else { 'gradlew.bat' }
Push-Location $projeto
cmd /c "$gradlew --no-daemon -q $tarefa"
$ok = $LASTEXITCODE -eq 0
Pop-Location
if (-not $ok) { Write-Host 'Erro ao compilar.'; exit 1 }

if ($Instalador) {
    New-Item -ItemType Directory -Force "$projeto\instalador\versoes" | Out-Null
    $apk = 'BravoCar.apk'
    Copy-Item "$saida\apk\direto\release\app-direto-release.apk" "$projeto\instalador\$apk" -Force
    Copy-Item "$projeto\instalador\$apk" "$projeto\instalador\versoes\BravoCar-$nome.apk" -Force   # histórico local
    $hash = (Get-FileHash "$projeto\instalador\$apk" -Algorithm SHA256).Hash.ToLower()
    $aviso = [ordered]@{ app = 'Bravo Car'; versionCode = $codigo; versionName = $nome; apk = $apk; sha256 = $hash; notas = $Notas }
    [IO.File]::WriteAllText("$projeto\instalador\versao.json", ($aviso | ConvertTo-Json), (New-Object Text.UTF8Encoding($false)))
    $url = [regex]::Match((Get-Content "$projeto\gradle.properties" -Raw), 'urlAtualizacao=(\S*)').Groups[1].Value
    Write-Host "Instalador pronto: $projeto\instalador\$apk (cópia: instalador\versoes\BravoCar-$nome.apk)"
    Write-Host "Aviso de versão:   $projeto\instalador\versao.json (versionCode $codigo)"
    if (-not $url) { Write-Host 'ATENÇÃO: urlAtualizacao vazio em gradle.properties: este APK não procura atualizações.' }
    exit 0
}
if ($Loja) {
    if (-not (Test-Path "$projeto\chave\publicacao.properties")) {
        Write-Host 'ATENÇÃO: sem a chave de publicação o .aab sai sem assinatura. Rode antes .\criar-chave-publicacao.ps1'
    }
    Write-Host "Pacote para a loja: $saida\bundle\lojaRelease\app-loja-release.aab"
    exit 0
}
$serialUsb = ''; $enderecoRede = ''
if (Test-Path "$PSScriptRoot\aparelho.local.ps1") { . "$PSScriptRoot\aparelho.local.ps1" }
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
if (-not (Test-Path $adb)) { $adb = "$f\android-sdk\platform-tools\adb.exe" }
$alvo = if ($Remoto) { $enderecoRede } else { $serialUsb }
if ($Remoto) {
    if (-not $alvo) { Write-Host 'Defina $enderecoRede em scripts\aparelho.local.ps1'; exit 1 }
    & $adb connect $alvo | Out-Null
}
$s = if ($alvo) { @('-s', $alvo) } else { @() }
& $adb @s install -r "$saida\apk\direto\debug\app-direto-debug.apk"
& $adb @s shell input keyevent KEYCODE_HOME
