# Cria a CHAVE DE PUBLICAÇÃO do Bravo Car (usada para enviar o app à Google Play).
# Rode UMA vez só. Você mesmo digita a senha; ela fica só neste PC, na pasta chave\ do projeto (fora do GitHub).
# Guarde uma cópia do arquivo .jks e da senha num lugar seguro (pendrive, cofre de senhas):
# sem ela não dá para mandar atualizações (a Google até permite trocar, mas dá trabalho).
$ErrorActionPreference = 'Stop'
$projeto = Split-Path $PSScriptRoot -Parent
$f = if ($env:BRAVO_FERRAMENTAS) { $env:BRAVO_FERRAMENTAS } else { 'C:\Projeto\ferramentas' }
$pasta = "$projeto\chave"
New-Item -ItemType Directory -Force $pasta | Out-Null
$jks = "$pasta\bravo-car-publicacao.jks"
if (Test-Path $jks) { Write-Host "Já existe: $jks (nada foi alterado)"; exit 0 }

$s1 = Read-Host 'Crie uma senha para a chave (mín. 8 caracteres)' -AsSecureString
$s2 = Read-Host 'Repita a senha' -AsSecureString
$p1 = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($s1))
$p2 = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($s2))
if ($p1 -ne $p2 -or $p1.Length -lt 8) { Write-Host 'Senhas diferentes ou curtas demais.'; exit 1 }

& "$f\jdk17\bin\keytool.exe" -genkeypair -v -keystore $jks -alias bravo-car -keyalg RSA -keysize 4096 -validity 10000 `
    -storepass $p1 -keypass $p1 -dname 'CN=Bravo Car, C=BR'
if ($LASTEXITCODE -ne 0) { exit 1 }

# o Gradle lê daqui na hora de gerar o pacote da loja
@"
arquivo=chave/bravo-car-publicacao.jks
apelido=bravo-car
senha=$($p1.Replace('\', '\\'))
"@ | Set-Content "$pasta\publicacao.properties" -Encoding ascii
Write-Host "Chave criada: $jks"
