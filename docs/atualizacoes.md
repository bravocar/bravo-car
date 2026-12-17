# Distribuição e atualizações

O Bravo Car tem **dois canais** a partir do mesmo código:

| Canal | Para quem | Como atualiza | Comando |
|---|---|---|---|
| **direto** | Testadores, quem baixa o APK | Sozinho: procura `versao.json` uma vez por dia e instala o APK novo (com confirmação do Android) | `scripts\bravo-car.ps1 -Instalador` + `-Publicar` |
| **loja** | Google Play (quando publicar) | Pela própria Play Store | `scripts\bravo-car.ps1 -Loja` |

O canal **loja não tem o atualizador** nem a permissão de instalar apps: a Google Play proíbe app que se atualiza por fora dela ([política "Abuso de dispositivo e rede"](https://support.google.com/googleplay/android-developer/answer/9888379)) e restringe a permissão `REQUEST_INSTALL_PACKAGES` ([política](https://support.google.com/googleplay/android-developer/answer/12085295)). Isso é separado pelo Gradle (`productFlavors`), então publicar na loja não exige mudar código.

## Onde ficam as versões: Releases do GitHub

Cada versão é uma **Release** do repositório, com dois arquivos: `BravoCar-x.y.apk` e `versao.json`.
O GitHub mantém um endereço fixo que sempre aponta para a última Release:

```
https://github.com/bravocar/bravo-car/releases/latest/download/versao.json
```

Esse endereço fica gravado **uma vez** em `gradle.properties`:

```
urlAtualizacao=https://github.com/bravocar/bravo-car/releases/latest/download/versao.json
```

Vazio = atualizador desligado (o botão "Procurar atualização" nem aparece). Mudar o endereço depois exige que os testadores instalem **à mão** um APK com o endereço novo, uma vez.

O repositório precisa ser **público**: arquivos de Releases de repositório privado não baixam sem login.

## Lançar uma versão nova

1. Em `app/build.gradle`, suba `versionCode` (+1) e `versionName` (ex.: `'1.2'`).
2. Gere o instalador (roda testes e checagem antes):
   ```powershell
   .\scripts\bravo-car.ps1 -Instalador -Notas "Clima mais rápido; correções"
   ```
   Saem em `instalador\`: `BravoCar-1.2.apk` e `versao.json` (com o SHA-256 do APK).
3. Publique:
   ```powershell
   .\scripts\bravo-car.ps1 -Publicar
   ```
   Cria a Release `v1.2` com os dois arquivos (usa o `gh`, programa do GitHub, já logado).
4. Em até um dia, cada celular pergunta "Nova versão do Bravo Car". Ou: ⚙ → Sobre → Procurar atualização.

Primeira instalação de um testador: mande o link da página de Releases, ou o APK direto. Ver [instalar-e-testar.md](instalar-e-testar.md).

## Formato do versao.json

```json
{
  "app": "Bravo Car",
  "versionCode": 3,
  "versionName": "1.2",
  "apk": "BravoCar-1.2.apk",
  "sha256": "…64 letras…",
  "notas": "O que mudou (aparece para o usuário)"
}
```

- `apk` pode ser só o nome (mesma pasta do json, como nas Releases) ou um endereço completo https.
- O app **recusa** o arquivo se `app` não for "Bravo Car", se faltar `sha256`, ou se o json for https e o APK não.
- Depois de baixar, o app confere o SHA-256. Se não bater, apaga e não instala.

## Segurança

Três travas, nesta ordem:
1. **SHA-256** do aviso tem de bater com o APK baixado.
2. O **Android** só instala por cima se o APK tiver a **mesma assinatura** do app instalado. Ninguém sem a chave do projeto consegue enviar uma atualização, mesmo que publique uma Release falsa.
3. O **usuário confirma** cada instalação na tela do Android.

Por isso a chave (`chave\bravo-car-projeto.keystore`) **nunca vai para o GitHub** (está no `.gitignore`) e deve ter **cópias guardadas fora do PC**. Perder a chave = os testadores terão de desinstalar e instalar de novo.

## Testar o atualizador pelo cabo (desenvolvimento)

Preparar o celular para o cabo: [Para programadores](para-programadores.md#instalar-no-celular-pelo-cabo).

A versão de desenvolvimento procura em `http://localhost:8099/versao.json`, ou seja, no PC, pelo cabo:

```powershell
adb reverse tcp:8099 tcp:8099
```

Sirva na porta 8099 do PC uma pasta com `versao.json` + um APK de `versionCode` maior (assinado com a mesma chave) e espere a busca automática (a cada minuto, com o painel na frente, se já passou um dia da última) ou use ⚙ → Sobre → Procurar atualização.
