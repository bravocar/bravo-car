# Para programadores

Para quem quer mexer no código, testar no próprio celular, publicar versões ou fazer a sua versão do Bravo Car.
**Quem só usa o app não precisa de nada disto**: a instalação é pela [página de versões](https://github.com/bravocar/bravo-car/releases/latest) e as atualizações chegam pelo próprio app.

## Ambiente

- JDK 17, Android SDK 36 e Gradle 8.13 (o `gradlew` incluído baixa o Gradle se precisar).
- Java puro, sem bibliotecas externas; JUnit só nos testes.
- Pacote `br.com.bravo.car`; Android mínimo 10 (API 29), alvo 16 (API 36).

```powershell
.\gradlew.bat testDiretoDebugUnitTest   # testes de lógica
.\gradlew.bat assembleDiretoDebug       # APK de desenvolvimento
```

No Windows, `scripts\bravo-car.ps1` reúne testar, compilar, instalar no celular, gerar o instalador e publicar.

| Arquivo | Papel |
|---|---|
| `Inicio` | Tela de início: quadros, informações, música, clima e gestos |
| `Engrenagem` | Janela de personalização ⚙ |
| `Ajuda` / `TextoAjuda` | Ajuda dentro do app: mostra os documentos de `docs/` |
| `Config` | Escolhas do usuário |
| `Categorias` | Tipos de quadro, apps conhecidos de cada um e ordem na tela |
| `Clima` | Previsão do Open-Meteo |
| `Sol` | Nascer e pôr do sol (modo noite automático) |
| `Calor` | Temperatura da bateria |
| `Backup` / `Arquivos` | Arquivo de configurações (salvar, enviar, importar) |
| `Atualizacao` / `Atualizador` / `Instalacao` | Atualização pelo próprio app |
| `MediaListener` | Acesso à música que está tocando |

A ajuda do app usa os arquivos `guia-de-uso.md`, `perguntas-frequentes.md`, `instalar-e-testar.md` e `politica-de-privacidade.md` desta pasta, empacotados no APK. Ao mudar um deles, o app muda junto na próxima versão.

## Instalar no celular pelo cabo

1. No celular: Configurações → Sobre o telefone → toque 7 vezes em **Número da versão**. Depois, em Opções do desenvolvedor, ligue **Depuração USB**.
2. Ligue o cabo e aceite o pedido de depuração na tela do celular.
3. Crie `scripts\aparelho.local.ps1` (não vai para o GitHub) com o número de série do celular, que aparece em `adb devices`:
   ```powershell
   $serialUsb = 'ABC123'
   ```
4. Rode `.\scripts\bravo-car.ps1`: testa, compila e instala a versão de desenvolvimento.

A versão de desenvolvimento usa o mesmo pacote do app publicado. Para instalar uma por cima da outra, as duas precisam da mesma assinatura (ver [Assinatura](#assinatura)).

## Acesso pela rede (opcional)

Útil para testar com o celular já instalado no carro, sem cabo. Usa o [Tailscale](https://tailscale.com), uma rede privada entre os seus aparelhos, para o computador enxergar o celular onde ele estiver.

1. Instale o Tailscale no computador e no celular, com a mesma conta.
2. Com o cabo ligado, abra a depuração pela rede:
   ```powershell
   adb tcpip 5555
   ```
3. Em `scripts\aparelho.local.ps1`, acrescente o endereço Tailscale do celular (100.x.y.z, que aparece no app do Tailscale):
   ```powershell
   $enderecoRede = '100.x.y.z:5555'
   ```
4. Sem cabo: `.\scripts\bravo-car.ps1 -Remoto`.

Observações:
- A depuração pela rede **desliga quando o celular reinicia**. Para religar, repita o passo 2 com o cabo.
- Ela dá **controle total do celular** a quem alcançar a porta 5555. Use só pela rede do Tailscale, nunca num Wi-Fi público ou aberto, e desligue quando terminar (`adb usb`, ou desligando a Depuração USB).
- Antes de o celular virar só o painel do carro, ou de passá-lo para outra pessoa, **desinstale o Tailscale e desligue as Opções do desenvolvedor**.

## Publicar uma versão

As versões ficam nas **Releases** do GitHub, cada uma com dois arquivos: `BravoCar.apk` e `versao.json`. O nome do APK é sempre o mesmo para existir um link fixo que baixa a última versão (é o que os guias de quem usa indicam):

```
https://github.com/bravocar/bravo-car/releases/latest/download/BravoCar.apk
```

O app consulta, uma vez por dia, o endereço fixo do aviso de versão:

```
https://github.com/bravocar/bravo-car/releases/latest/download/versao.json
```

Esse endereço fica em `gradle.properties` (`urlAtualizacao`). Vazio, o atualizador fica desligado e o botão "Procurar atualização" nem aparece. Mudar o endereço depois exige que todos instalem **à mão** uma versão com o endereço novo, uma vez. O repositório precisa ser **público**: arquivos de Releases de repositório privado não baixam sem login.

1. Em `app/build.gradle`, suba `versionCode` (+1) e `versionName` (ex.: `'1.3'`).
2. Gere o instalador (roda testes e checagem antes):
   ```powershell
   .\scripts\bravo-car.ps1 -Instalador -Notas "O que mudou, para o usuário ler"
   ```
   Saem em `instalador\`: `BravoCar.apk` e `versao.json`, com o SHA-256 do APK. Uma cópia com a versão no nome fica em `instalador\versoes\` (só no seu computador), como histórico.
3. Publique (usa o `gh`, programa do GitHub, já logado):
   ```powershell
   .\scripts\bravo-car.ps1 -Publicar
   ```
4. Em até um dia, cada celular pergunta "Nova versão do Bravo Car". Ou: ⚙ → Sobre → Procurar atualização.

### Formato do versao.json

```json
{
  "app": "Bravo Car",
  "versionCode": 4,
  "versionName": "1.3",
  "apk": "BravoCar.apk",
  "sha256": "…64 letras…",
  "notas": "O que mudou (aparece para o usuário)"
}
```

- `apk` pode ser só o nome (mesma pasta do json, como nas Releases) ou um endereço completo https.
- O app **recusa** o arquivo se `app` não for "Bravo Car", se faltar `sha256`, ou se o json for https e o APK não.

### Testar o atualizador pelo cabo

A versão de desenvolvimento procura em `http://localhost:8099/versao.json`, ou seja, no computador, pelo cabo:

```powershell
adb reverse tcp:8099 tcp:8099
```

Sirva na porta 8099 uma pasta com `versao.json` e um APK de `versionCode` maior, assinado com a mesma chave. Depois use ⚙ → Sobre → Procurar atualização.

## Segurança das atualizações

Três travas, nesta ordem:
1. O **SHA-256** do `versao.json` tem de bater com o APK baixado; se não bater, o app apaga o arquivo e não instala.
2. O **Android** só instala por cima se o APK tiver a **mesma assinatura** do app instalado. Ninguém sem a chave do projeto consegue enviar uma atualização, mesmo que publique uma Release falsa.
3. O **usuário confirma** cada instalação na tela do Android.

## Assinatura

- Com o arquivo `chave\projeto.properties` (fora do GitHub), a versão de desenvolvimento e o instalador usam a chave do projeto:
  ```properties
  arquivo=chave/minha-chave.keystore
  apelido=minha-chave
  senha=...
  ```
- Sem esse arquivo, a versão de desenvolvimento usa a chave de depuração do seu computador. Ela funciona, mas não instala por cima do app baixado das versões oficiais: desinstale o oficial antes.
- Nunca publique a chave nem a senha, e guarde cópias fora do computador: sem a chave, não dá mais para atualizar quem já instalou.

## Fazer a sua versão

O código é [GPL 3.0](../LICENSE): você pode modificar e distribuir, desde que o código da sua versão também fique aberto, sob a mesma licença. Para distribuir a sua versão sem conflito com a oficial:

1. Troque o `applicationId` em `app/build.gradle` (por exemplo, `br.com.seunome.car`).
2. Gere a sua chave e o `chave\projeto.properties`.
3. Em `gradle.properties`, aponte `urlAtualizacao` para as Releases do **seu** repositório, ou deixe vazio para desligar o atualizador.

## Preparado para o futuro: Google Play

O Bravo Car ainda não está na Google Play, mas o projeto já gera as duas versões a partir do mesmo código (`productFlavors` do Gradle):

| Canal | Como atualiza | Comando |
|---|---|---|
| **direto** (o de hoje) | Pelo próprio app, a partir das Releases | `-Instalador` e `-Publicar` |
| **loja** | Pela Play Store | `-Loja` (gera o `.aab`) |

O canal **loja** sai sem o atualizador e sem a permissão de instalar apps, porque a Google Play proíbe app que se atualiza por fora dela ([política](https://support.google.com/googleplay/android-developer/answer/9888379)) e restringe a permissão `REQUEST_INSTALL_PACKAGES` ([política](https://support.google.com/googleplay/android-developer/answer/12085295)). Publicar na loja não exige mudar o código.
