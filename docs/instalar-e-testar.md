# Instalar o Bravo Car

## Antes de começar

- Celular com **Android 10 ou mais novo** e GPS. Celular antigo serve: a ideia é exatamente essa.
- De preferência, um celular que vai ficar só no carro: o Bravo Car vira a **tela de início** (no lugar da tela normal dos ícones). Veja como prepará-lo em [Perguntas frequentes e dicas](perguntas-frequentes.md#preparar-o-celular).
- Instale antes os apps que vai querer nos quadros: Waze ou Google Maps, Spotify ou outro app de música, WhatsApp ou outro mensageiro, Gemini ou outro assistente.

## 1. Instalar

1. No celular, abra o link [github.com/bravocar/bravo-car/releases/latest/download/BravoCar.apk](https://github.com/bravocar/bravo-car/releases/latest/download/BravoCar.apk): ele baixa o **BravoCar.apk** da versão mais nova. (Se recebeu o arquivo por WhatsApp, Drive ou pendrive, abra-o direto.)
2. Abra o arquivo baixado (na notificação do download ou no app Arquivos).
3. O Android avisa que o app de onde veio o arquivo (navegador, WhatsApp…) não pode instalar apps. Toque em **Configurações**, ligue **Permitir desta fonte**, volte e toque em **Instalar**.
4. Se aparecer um aviso do Play Protect ("app desconhecido"), toque em **Mais detalhes → Instalar mesmo assim**. O aviso aparece porque o app não veio da Play Store.

## 2. Deixar o Bravo Car como tela de início

1. Aperte o botão **Início** (o círculo ou o gesto de ir para o início).
2. O Android pergunta qual tela de início usar: escolha **Bravo Car** e depois **Sempre**.
   - Se não perguntar: Configurações → Apps → Apps padrão → **App de tela inicial** → Bravo Car.
3. Para voltar à tela normal depois: o mesmo caminho, escolhendo a tela de início de antes.

## 3. Liberar os acessos

Na primeira vez, o app pede:
- **Localização**: toque em **Permitir durante o uso do app** (para o clima e a velocidade).
- **Telefone**: para mostrar 4G/3G (pode negar; só some essa informação).
- **Notificações** (Android 13+): para o aviso de celular quente.

Depois, na engrenagem **⚙** (canto de baixo) → **Acessos do app**:
- **Liberar música**: ligue o **Bravo Car** na lista que abrir. Sem isso o quadro de música não mostra a música nem os botões.
- **Liberar tela e brilho**: ligue **Permitir alteração das configurações do sistema**. Sem isso a tela não apaga sozinha sem energia nem baixa o brilho se esquentar.

Os dois botões ficam **verdes** quando liberados.

## 4. Ajustar do seu jeito

Na **⚙**: quadros (4 ou 6), lado dos apps, cor, tamanho das letras, dia/noite, °C/°F, velocidade, tempo para apagar a tela e cidade do clima.
Quadro vazio (pontilhado com ＋): toque para escolher o app. **Tocar e segurar** num quadro troca ou remove o app.

Dica: para copiar a configuração de outro celular, use **⚙ → Copiar as configurações → Importar** com o arquivo `bravo-car-config.json`.

## 5. No carro

- Deixe o celular **sempre no carregador**: com energia, a tela fica ligada; sem energia (carro desligado), apaga no tempo escolhido.
- Acima de 10 km/h a ⚙ não abre (segurança).
- Para usar no celular deitado, trave a rotação em paisagem nas configurações rápidas do Android.

## Atualizações

Não precisa repetir esta instalação: o Bravo Car avisa sozinho quando há versão nova e atualiza sem perder as configurações. Como funciona: [Guia de uso → Atualizações](guia-de-uso.md#atualizações).

Como usar cada parte da tela: [Guia de uso](guia-de-uso.md).

## Problemas na instalação

| O que acontece | O que fazer |
|---|---|
| Fica em "Instalando…" por vários minutos | O Play Protect, que analisa apps de fora da Play Store, travou. Reinicie o celular e abra o arquivo baixado de novo |
| Voltou a tela normal de ícones | Passo 2 de novo |
| O Bravo Car não aparece na lista para escolher | Reinstalar (passo 1) |
| "Conflito com pacote existente" ao instalar | O app instalado veio de outra fonte: desinstale e instale de novo pelas [versões](https://github.com/bravocar/bravo-car/releases/latest) |

Música, tela ou clima não funcionam? Veja os [problemas comuns](perguntas-frequentes.md#problemas-comuns). Outro problema? Abra uma [Issue](https://github.com/bravocar/bravo-car/issues).
