<p align="center"><img src="docs/icone-bravo-car.svg" width="120" alt="Ícone do Bravo Car"></p>

<h1 align="center">Bravo Car</h1>

<p align="center"><b>Transforme um celular Android antigo numa multimídia leve para o carro.</b></p>

---

Muitos carros têm só o rádio de fábrica: sem tela, sem navegação, sem música por streaming. E quase todo mundo tem um celular antigo parado na gaveta, que ainda tem GPS, tela, Wi-Fi e Bluetooth.

O **Bravo Car** é uma tela de início (launcher) para Android que transforma esse celular num **painel de carro**: botões grandes, informações essenciais legíveis de relance e acesso direto aos apps que a pessoa já usa, como Waze, Google Maps, Spotify e Gemini.

## Download

Baixe o `BravoCar-x.y.apk` na página de [versões (Releases)](../../releases/latest) e siga o guia [Instalar o Bravo Car](docs/instalar-e-testar.md).
Depois de instalado, o app avisa sozinho quando houver versão nova.

## Princípios

- **Leve**: feito para aparelhos simples (Android 10 ou mais novo, 2 GB de RAM). Sem mapas próprios nem bibliotecas extras; o trabalho pesado fica com os apps que o celular já tem.
- **Seguro para dirigir**: alvos de toque grandes, textos importantes que nunca encolhem demais e configurações bloqueadas com o carro em movimento.
- **Personalizável**: apps, cores, tamanho das letras e lado do painel (motorista à esquerda ou à direita).
- **Feito para ficar no carro**: acompanha a ignição (apaga a tela quando o carro desliga) e reduz o brilho se o celular esquentar.
- **Qualquer carro**: não depende de modelo nem de instalação; basta um suporte e um carregador.

## Funções

**Tela principal**
- Quadros de apps (4 ou 6): navegação, música, mensageiro, assistente, lista de apps e um quadro livre.
- Música com capa, nome, artista e controles ⏮ ▶ ⏭, sem abrir o app (Spotify, YouTube Music, Deezer e outros).
- Hora, data, clima atual e das próximas horas, GPS, sinal, Wi-Fi, bateria e velocidade (opcional).

**Personalização (⚙)**
- Modo dia, noite ou automático (pelo nascer e pôr do sol).
- °C ou °F, tamanho das letras de 60% a 140%, cor de destaque.
- Tempo para apagar a tela sem energia do carro (1, 10 ou 30 min).
- Abrir a navegação automaticamente ao ligar.
- Clima pelo GPS ou por uma cidade fixa.
- Copiar as configurações para outro celular (enviar, salvar, importar).

**Cuidados automáticos**
- Reconecta a música sozinho se o app de música reiniciar.
- Aviso de celular quente (bateria a 45 °C ou mais).
- Configurações bloqueadas acima de 10 km/h.

## Requisitos

- Android 10 ou mais novo, com GPS.
- Carregador no carro: o app foi pensado para ficar sempre na energia.
- Internet (chip ou roteador do celular principal) para o clima e para os apps de mapa e música.

## Documentação

| Para quem usa | |
|---|---|
| [Instalar o Bravo Car](docs/instalar-e-testar.md) | Instalação, tela de início e acessos |
| [Guia de uso](docs/guia-de-uso.md) | O que cada parte da tela mostra e cada opção da ⚙ |
| [Boas práticas e perguntas frequentes](docs/boas-praticas.md) | Conta separada, localização, deixar o celular leve |
| [Política de privacidade](docs/politica-de-privacidade.md) | O que o app usa e envia |

| Para quem desenvolve | |
|---|---|
| [Para programadores](docs/para-programadores.md) | Ambiente, instalar pelo cabo ou pela rede, assinatura, fazer a sua versão |
| [Distribuição e atualizações](docs/atualizacoes.md) | Canais, versões, atualização pelo app e segurança |

## Privacidade

Sem conta, sem anúncios e sem coleta de dados. Para o clima, a posição (ou a cidade escolhida) é enviada ao serviço gratuito [Open-Meteo](https://open-meteo.com). Detalhes na [política de privacidade](docs/politica-de-privacidade.md).

## Desenvolvimento

| | |
|---|---|
| Linguagem | Java, sem bibliotecas externas (JUnit nos testes) |
| Pacote | `br.com.bravo.car` |
| Android | mínimo 10 (API 29), alvo 16 (API 36) |
| Ferramentas | JDK 17, Android SDK 36, Gradle 8.13 (`gradlew` incluído) |

```powershell
.\gradlew.bat testDiretoDebugUnitTest   # testes de lógica
.\gradlew.bat assembleDiretoDebug       # APK de desenvolvimento
```

No Windows, `scripts\bravo-car.ps1` reúne compilar, instalar no celular, gerar o instalador e publicar uma versão. Passo a passo em [Para programadores](docs/para-programadores.md).

O mesmo código gera dois canais: **direto** (APK das Releases, com atualização pelo próprio app) e **loja** (Google Play, que exige atualizar só pela loja).

| Arquivo | Papel |
|---|---|
| `Inicio` | Tela de início: quadros, informações, música, clima e gestos |
| `Engrenagem` | Janela de personalização ⚙ |
| `Config` | Escolhas do usuário |
| `Categorias` | Quais apps são de navegação, música e assistente |
| `Clima` | Previsão do Open-Meteo |
| `Sol` | Nascer e pôr do sol (modo noite automático) |
| `Calor` | Temperatura da bateria |
| `Backup` / `Arquivos` | Arquivo de configurações (salvar, enviar, importar) |
| `Atualizacao` / `Atualizador` / `Instalacao` | Atualização pelo próprio app (canal direto) |
| `MediaListener` | Acesso à música que está tocando |

## Próximos passos

- Ajuda dentro do app (guia de uso e perguntas frequentes na ⚙).
- Leitor OBD2 (ELM327 Bluetooth) na tela "Carro": temperatura do motor, consumo, tensão da bateria e códigos de falha.
- Publicação na Google Play.

## Licença

[GPL 3.0](LICENSE): o código é livre para usar, estudar, modificar e distribuir, desde que versões modificadas distribuídas também mantenham o código aberto sob a mesma licença.

## Contato

Dúvidas, problemas e sugestões: abra uma [Issue](../../issues).
