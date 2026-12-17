# Guia de uso do Bravo Car

Como usar no dia a dia, o que cada parte da tela mostra e para que serve cada opção da engrenagem ⚙.
Para instalar, veja [Instalar o Bravo Car](instalar-e-testar.md). Para preparar o celular e tirar dúvidas, veja [Perguntas frequentes e dicas](perguntas-frequentes.md).

## A tela principal

O celular fica **deitado**. De um lado ficam os quadros de apps, do outro as informações (o lado pode ser trocado na ⚙).

### Quadros de apps

| Quadro | O que faz |
|---|---|
| **Navegação** (Waze, Maps…) | Toque: abre o app de navegação. |
| **Música** (Spotify, YouTube Music…) | Mostra a capa, a música e o artista. **⏮ ▶ ⏭** controlam sem abrir o app. Toque no nome: abre o app de música. |
| **Mensageiro** (WhatsApp, Telegram, Signal…) | Toque: abre o app de mensagens. Só com 6 quadros. |
| **Livre** | Toque: escolha qualquer app para esse lugar. Só com 6 quadros. |
| **Assistente** (Gemini…) | Toque: abre o assistente para falar. |
| **Apps** | Lista de todos os apps do celular. |

Com 6 quadros, a ordem é: Navegação e Música em cima, Mensageiro e Livre no meio, Assistente e Apps embaixo. Com 4: Navegação e Música em cima, Assistente e Apps embaixo.

Na primeira vez, cada quadro já vem com o app conhecido que estiver instalado (por exemplo, Waze, Spotify, WhatsApp, Gemini). Quadro sem app fica **pontilhado, com ＋** e o nome do tipo embaixo: toque para escolher.
**Tocar e segurar** num quadro abre o menu **Trocar app / Remover**.

### Informações

| O que aparece | Significado |
|---|---|
| Hora e data | Grandes, para ler de relance. |
| Clima (ícone, temperatura e cidade) | Tempo de agora. Embaixo: as próximas horas. "atualizando o clima…" aparece enquanto busca. |
| Velocidade (km/h) | Só se ligada na ⚙. Vem do GPS. |
| **GPS 8/18** | Satélites em uso / vistos. Número em verde = posição boa. |
| **4G / 3G / sem chip** | Sinal do chip, se tiver. |
| **Wi-Fi 50%** | Força do Wi-Fi (por exemplo, o roteador do celular principal). |
| **Bateria 100% ⚡** | Carga. O raio indica que está no carregador. |
| **Celular quente** | A bateria passou de 45 °C. O brilho baixa sozinho até esfriar. Tire do sol se puder. |

### Tela "Carro"

Arraste a tela para o lado. Por enquanto é reservada: vai mostrar os dados do motor quando o leitor OBD2 for ligado (fase 2).

## A engrenagem ⚙ (menu de opções)

Fica no canto de baixo. **Com o carro acima de 10 km/h ela não abre** ("Pare o carro para configurar").

| Opção | Escolhas | Para que serve |
|---|---|---|
| Ajuda | Como usar · Perguntas e dicas · Instalação · Privacidade | Este guia e as perguntas frequentes, dentro do app e sem internet. |
| Iluminação | ☀ Dia · ☾ Noite · ◐ Auto | Dia deixa o painel claro (fundo branco); Noite deixa escuro e com brilho baixo. Auto troca sozinho pelo nascer e pôr do sol do local. |
| Temperatura | °C · °F | Unidade do clima. |
| Tamanho das letras | A− · % · A+ · Padrão | De 60% a 140%. Os textos mais importantes (hora, temperatura, nomes) nunca ficam pequenos demais. |
| Quadros | 4 (2 × 2) · 6 (3 × 2) | Menos quadros = botões maiores. |
| Lados | Apps à esquerda · à direita | Deixe os apps do lado do motorista. |
| Velocidade no painel | Não mostrar · Mostrar | Mostra a velocidade do GPS abaixo da hora. |
| Cor de destaque | Laranja · Azul · Verde · Vermelho | Cor das bordas e números em destaque. |
| Sem energia do carro, apagar a tela depois de | 1 · 10 · 30 min | Quando o carro desliga (o carregador para), a tela apaga nesse tempo. |
| Ao ligar o celular | Ficar no painel · Abrir a navegação | Abre o Waze/Maps sozinho quando o celular liga. |
| Local do clima | Automático · Fixar uma cidade… | Automático usa o GPS. Fixe uma cidade se o GPS demorar. |
| Acessos do app | Liberar música · Liberar tela e brilho | Ficam **verdes** quando liberados. Ver o que cada um faz logo abaixo deles. |
| Copiar as configurações | Enviar… · Salvar · Importar | Leva tudo para outro celular (arquivo `bravo-car-config.json`). |
| Sobre | Versão · Procurar atualização · Desinstalar o Bravo Car | Mostra a versão instalada e procura uma mais nova. **Desinstalar** remove o Bravo Car (o Android confirma) e o celular volta à tela de início original. As configurações são apagadas: guarde antes com Copiar as configurações → Salvar. |

## Atualizações

O Bravo Car procura versão nova **uma vez por dia**, só com o carro parado. Quando acha, pergunta:
**Atualizar** baixa e instala (o Android pede para confirmar) e **Depois** não pergunta de novo por essa versão.
A qualquer hora: ⚙ → Sobre → **Procurar atualização**. As configurações continuam depois de atualizar.

Na primeira atualização, o Android pede para **permitir que o Bravo Car instale apps** ("Permitir desta fonte"). Isso vale só para o Bravo Car.
Logo depois de instalar, pode aparecer por um instante a tela antiga do celular: toque em **Início** e o Bravo Car volta, já na versão nova.
Também dá para atualizar à mão: baixe de novo o **BravoCar.apk** pelo link [github.com/bravocar/bravo-car/releases/latest/download/BravoCar.apk](https://github.com/bravocar/bravo-car/releases/latest/download/BravoCar.apk), que sempre traz a versão mais nova, e instale por cima, sem perder nada.

## Gestos e botões

| Ação | Resultado |
|---|---|
| Botão **Início** | Volta sempre para o painel. |
| Botão **Voltar** | Na tela Carro, volta ao painel. No painel, não faz nada (ele é a tela de início). |
| Arrastar para o lado | Alterna entre o painel e a tela Carro. |
| Tocar e segurar num quadro | Trocar ou remover o app. |
