<p align="center"><img src="docs/icone-bravo-car.svg" width="120" alt="Ícone do Bravo Car"></p>

<h1 align="center">Bravo Car</h1>

<p align="center"><b>Transforme um celular Android antigo numa multimídia leve para o carro.</b></p>

---

Muitos carros têm só o rádio de fábrica: sem tela, sem navegação, sem música por streaming. E quase todo mundo tem um celular antigo parado na gaveta, que ainda tem GPS, tela, Wi-Fi e Bluetooth.

O **Bravo Car** é uma tela de início (launcher) para Android que transforma esse celular num **painel de carro**: botões grandes, informações essenciais legíveis de relance e acesso direto aos apps que a pessoa já usa, como Waze, Google Maps, Spotify e Gemini.

## Download

**[⬇ Baixar o BravoCar.apk](https://github.com/bravocar/bravo-car/releases/latest/download/BravoCar.apk)**: este link sempre baixa a versão mais nova. Depois, siga o guia [Instalar o Bravo Car](docs/instalar-e-testar.md).
O que mudou em cada versão: [página de versões (Releases)](../../releases).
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
- Ajuda completa dentro do app: como usar, perguntas frequentes e dicas para deixar o celular rápido.

**Cuidados automáticos**
- Reconecta a música sozinho se o app de música reiniciar.
- Aviso de celular quente (bateria a 45 °C ou mais).
- Configurações bloqueadas acima de 10 km/h.

## Requisitos

- Android 10 ou mais novo, com GPS.
- Carregador no carro: o app foi pensado para ficar sempre na energia.
- Internet (chip ou roteador do celular principal) para o clima e para os apps de mapa e música.

## Documentação

A mesma ajuda também está dentro do app, em **⚙ → Ajuda**, e funciona sem internet.

| Para quem usa | |
|---|---|
| [Instalar o Bravo Car](docs/instalar-e-testar.md) | Instalação, tela de início e acessos |
| [Guia de uso](docs/guia-de-uso.md) | O que cada parte da tela mostra, cada opção da ⚙ e as atualizações |
| [Perguntas frequentes e dicas](docs/perguntas-frequentes.md) | Problemas comuns, preparar o celular e deixá-lo rápido |
| [Política de privacidade](docs/politica-de-privacidade.md) | O que o app usa e envia |

| Para quem programa | |
|---|---|
| [Para programadores](docs/para-programadores.md) | Compilar, instalar pelo cabo ou pela rede, publicar versões, assinatura e fazer a sua versão |

## Privacidade

Sem conta, sem anúncios e sem coleta de dados. Para o clima, a posição (ou a cidade escolhida) é enviada ao serviço gratuito [Open-Meteo](https://open-meteo.com). Detalhes na [política de privacidade](docs/politica-de-privacidade.md).

## Próximos passos

- Leitor OBD2 (ELM327 Bluetooth) na tela "Carro": temperatura do motor, consumo, tensão da bateria e códigos de falha.
- Publicação na Google Play.

## Licença

[GPL 3.0](LICENSE): o código é livre para usar, estudar, modificar e distribuir, desde que versões modificadas distribuídas também mantenham o código aberto sob a mesma licença.

## Contato

Dúvidas, problemas e sugestões: abra uma [Issue](../../issues).
