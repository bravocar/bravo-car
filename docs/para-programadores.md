# Para programadores

Para quem quer mexer no código, testar no próprio celular ou fazer a sua versão do Bravo Car.
**Quem só usa o app não precisa de nada disto**: a instalação é pela [página de versões](https://github.com/bravocar/bravo-car/releases/latest) e as atualizações chegam pelo próprio app.

## Ambiente

- JDK 17, Android SDK 36 e Gradle 8.13 (o `gradlew` incluído baixa o Gradle se precisar).
- Java puro, sem bibliotecas externas; JUnit só nos testes.

```powershell
.\gradlew.bat testDiretoDebugUnitTest   # testes de lógica
.\gradlew.bat assembleDiretoDebug       # APK de desenvolvimento
```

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

## Assinatura

O Android só instala uma versão por cima de outra se as duas tiverem a mesma assinatura.

- Com o arquivo `chave\projeto.properties` (fora do GitHub), a versão de desenvolvimento e o instalador usam a chave do projeto:
  ```properties
  arquivo=chave/minha-chave.keystore
  apelido=minha-chave
  senha=...
  ```
- Sem esse arquivo, a versão de desenvolvimento usa a chave de depuração do seu computador. Ela funciona, mas não instala por cima do app baixado das versões oficiais: desinstale o oficial antes.
- Nunca publique a chave nem a senha. Guarde cópias fora do computador: sem a chave, não dá mais para atualizar quem já instalou.

## Fazer a sua versão

O código é [GPL 3.0](../LICENSE): você pode modificar e distribuir, desde que o código da sua versão também fique aberto, sob a mesma licença. Para distribuir a sua versão sem conflito com a oficial:

1. Troque o `applicationId` em `app/build.gradle` (por exemplo, `br.com.seunome.car`).
2. Gere a sua chave e o `chave\projeto.properties`.
3. Em `gradle.properties`, aponte `urlAtualizacao` para as Releases do **seu** repositório, ou deixe vazio para desligar o atualizador.

Como gerar e publicar versões: [Distribuição e atualizações](atualizacoes.md).
