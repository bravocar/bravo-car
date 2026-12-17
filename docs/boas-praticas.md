# Boas práticas: preparar um celular antigo para o carro

O Bravo Car funciona melhor num celular **dedicado ao carro**, limpo e só com o necessário.
Siga na ordem; o passo 1 é o mais importante.

## 1. Uma conta Google só para o celular do carro

Crie uma conta Gmail nova (por exemplo `carro.seunome@gmail.com`) e use **só ela** nesse celular. Não use a sua conta pessoal.

Por quê:
- O celular fica no carro, muitas vezes sem senha de tela (para ligar e usar rápido). Com a conta pessoal, quem pegar o celular teria seus e-mails, fotos, senhas salvas e pagamentos.
- Com a conta separada, o celular não recebe suas notificações, fotos e backups, e fica bem mais leve.
- Se o celular for roubado, basta desativar essa conta; nada seu fica exposto.

Ao configurar a conta nova:
- **Não** ative backup de fotos (Google Fotos) nem sincronização de contatos.
- **Não** cadastre cartão no Google Pay / Play Store.
- Ative a **verificação em duas etapas** usando o **seu** celular principal como segundo fator.

## 2. Compartilhar a localização com a sua conta principal

Assim você sempre sabe onde o carro está, pelo seu celular principal.

1. No celular do carro, abra o **Google Maps** (com a conta do carro).
2. Toque na foto da conta → **Compartilhamento de localização** → **Novo compartilhamento**.
3. Escolha **Até você desativar** e selecione a **sua conta principal**.
4. No seu celular principal, aceite o convite. O carro aparece no Maps, no seu nome de contatos.

Também vale: em **Configurações → Google → Encontre meu dispositivo**, deixe ligado. Pelo site `android.com/find`, com a conta do carro, você toca, bloqueia ou apaga o celular a distância.

## 3. Começar do zero (recomendado)

Se o celular era de uso pessoal, faça a **restauração de fábrica** antes (Configurações → Sistema → Redefinir → Apagar todos os dados).
Isso tira lixo de anos, apps esquecidos e contas antigas. Depois, entre só com a conta do carro.

## 4. Remover ou desativar o que não vai usar

O Bravo Car só precisa de si mesmo e dos apps dos quadros. Cada app a menos é memória, bateria e processador livres: o celular fica **mais rápido e responde melhor**.

**Desinstale** (Configurações → Apps → o app → Desinstalar) tudo o que não for usar: redes sociais, jogos, lojas, apps do fabricante e da operadora.

**Desative** (mesmo caminho → **Desativar**) os apps de fábrica que não saem, por exemplo: Galeria/Fotos, Agenda, Contatos (se não for ligar), Gmail, YouTube, Duo/Meet, Drive, Notícias, apps da operadora, Facebook pré-instalado.

**Mantenha** (não desative):

| App | Motivo |
|---|---|
| Bravo Car | A tela do carro |
| Waze / Google Maps | Navegação |
| Spotify / YouTube Music / outro | Música |
| Gemini ou Google (app) | Assistente por voz ("Ok Google") |
| Google Play Store e Google Play Services | Atualizam e fazem funcionar os apps acima |
| Android System WebView | Usado por vários apps para mostrar páginas |
| Teclado (Gboard ou do fabricante) | Para digitar endereços |
| Equalizador do celular (se tiver) | Ajustar o som no carro |

Na dúvida, **desative** em vez de desinstalar: dá para reativar depois.

## 5. Ajustes do Android para uso no carro

| Ajuste | Onde | Sugestão |
|---|---|---|
| Bloqueio de tela | Segurança → Bloqueio de tela | **Nenhum** ou **Deslizar**, para usar direto. Só faça isso com a conta separada (passo 1). |
| Rotação | Configurações rápidas | Travar em **paisagem** (deitado). |
| Animações | Opções do desenvolvedor → Escala de animação | 0,5x: o celular parece mais rápido. |
| Atualização dos apps | Play Store → Configurações → Rede | **Só pelo Wi-Fi**, para não gastar o chip. |
| Notificações | Configurações → Notificações | Desligue as de apps que não importam no carro. |
| Proteção da bateria | Configurações → Bateria (se o celular tiver) | Limitar a carga em 80–85%. O celular fica sempre no carregador; isso evita a bateria estufar. |
| Brilho | Configurações → Tela | Brilho automático ligado. |

## 6. No carro

- Use um **suporte firme** fora da área do airbag e sem cobrir a visão.
- Use um carregador de carro bom (2 A ou mais) e cabo curto.
- Evite deixar o celular **no sol com o carro parado**: o calor é o que mais estraga celular no carro. O Bravo Car avisa ("Celular quente") e baixa o brilho, mas não faz milagre.
- Internet: um chip só de dados ou o **roteador (ponto de acesso) do seu celular principal**.
- Som: Bluetooth do rádio ou cabo auxiliar (P2).
- Configure tudo **com o carro parado**. A ⚙ não abre acima de 10 km/h.

---

# Perguntas frequentes

**Serve em qualquer celular?**
Android 10 ou mais novo, com GPS. Funciona bem a partir de 2 GB de RAM. Quanto mais limpo o celular (passo 4), melhor.

**Serve em qualquer carro?**
Sim. Ele não depende do carro: só precisa de energia (carregador) e de um suporte. A parte que lê dados do motor (fase 2) vai usar o conector OBD2, que quase todo carro desde 2010 tem.

**E iPhone?**
Não. O Bravo Car é feito para Android, que permite trocar a tela de início e é o que mais se encontra parado nas gavetas.

**Precisa de internet?**
Só para o clima e para os apps (mapas e música). Sem internet, o painel, a hora, o GPS e a velocidade continuam funcionando. Waze precisa de internet; o Google Maps permite baixar mapas offline.

**Gasta muita internet?**
O Bravo Car quase nada (o clima é um texto pequeno a cada 30 minutos). O que gasta é a música por streaming e a navegação. Baixar as músicas no Wi-Fi de casa economiza.

**O Bravo Car coleta meus dados?**
Não. Sem conta, sem anúncios, sem rastreamento. Ele só manda a posição (ou a cidade) para o serviço de clima Open-Meteo. Ver [politica-de-privacidade.md](politica-de-privacidade.md).

**O quadro de música não mostra nada.**
⚙ → Acessos do app → **Liberar música**. Depois toque ▶ uma vez no app de música.

**A tela não apaga quando desligo o carro.**
⚙ → Acessos do app → **Liberar tela e brilho**. Confira também se o carregador desliga junto com o carro (alguns carros deixam a tomada sempre ligada).

**A tela apaga enquanto estou dirigindo.**
O carregador está falhando (mau contato no cabo ou na tomada). Troque o cabo. Com energia, o Bravo Car mantém a tela ligada.

**O clima não aparece.**
Veja se há internet e se a localização está permitida. Ou fixe a cidade em ⚙ → Local do clima.

**Como volto à tela normal do celular?**
Configurações → Apps → Apps padrão → App de tela inicial → escolha a de antes. Para tirar o Bravo Car de vez: ⚙ → Sobre → **Desinstalar o Bravo Car**.

**Como passo minhas configurações para outro celular?**
⚙ → Copiar as configurações → **Enviar…** (por WhatsApp, Drive…). No outro celular: ⚙ → **Importar**.

**Como atualizo?**
O Bravo Car avisa sozinho quando há versão nova. Detalhes em [Guia de uso → Atualizações](guia-de-uso.md#atualizações).

**Posso desinstalar o navegador?**
Pode desativar depois de instalar o Bravo Car: as atualizações chegam pelo próprio app. Só vai precisar dele de novo para reinstalar do zero.

---

Quer mexer no código ou acessar o celular pelo computador? Veja [Para programadores](para-programadores.md).
