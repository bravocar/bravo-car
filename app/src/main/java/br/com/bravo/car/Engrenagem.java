package br.com.bravo.car;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

/** Janela da engrenagem: todas as personalizações em botões grandes. */
final class Engrenagem {
    private Engrenagem() { }

    private interface Escolha { void em(int i); }

    /** Como repintar cada fileira de opções da janela aberta (uma janela por vez). */
    private static final List<Runnable> pintores = new java.util.ArrayList<>();

    static void mostrar(Activity a, Config cfg, Runnable aoMudar) {
        pintores.clear();
        LinearLayout lista = new LinearLayout(a);
        lista.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(a, 18);
        lista.setPadding(pad, pad / 2, pad, pad);

        // a ⚙ só abre com o carro parado; a Ajuda, que sai dela, também
        final AlertDialog[] janela = new AlertDialog[1];
        TextView ajuda = botao(a, "❓  Ajuda: como usar, perguntas e dicas", 0xFF333333);
        ajuda.setOnClickListener(v -> {
            fechar(janela);
            a.startActivity(new android.content.Intent(a, Ajuda.class));
        });
        LinearLayout.LayoutParams lpAjuda = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpAjuda.setMargins(0, dp(a, 8), 0, dp(a, 4));
        lista.addView(ajuda, lpAjuda);

        String luz = cfg.luz();
        linha(a, cfg, lista, "Iluminação", new String[]{"☀ Dia", "☾ Noite", "◐ Auto"},
                Config.LUZ_DIA.equals(luz) ? 0 : Config.LUZ_NOITE.equals(luz) ? 1 : 2,
                i -> cfg.luz(i == 0 ? Config.LUZ_DIA : i == 1 ? Config.LUZ_NOITE : Config.LUZ_AUTO), aoMudar);
        linha(a, cfg, lista, "Temperatura", new String[]{"°C", "°F"}, cfg.fahrenheit() ? 1 : 0,
                i -> cfg.fahrenheit(i == 1), aoMudar);
        letras(a, cfg, lista, aoMudar);
        linha(a, cfg, lista, "Quadros", new String[]{"4 (2 × 2)", "6 (3 × 2)"}, cfg.seisQuadros() ? 1 : 0,
                i -> cfg.seisQuadros(i == 1), aoMudar);
        linha(a, cfg, lista, "Lados", new String[]{"Apps à esquerda", "Apps à direita"},
                cfg.appsDireita() ? 1 : 0, i -> cfg.appsDireita(i == 1), aoMudar);
        linha(a, cfg, lista, "Velocidade no painel", new String[]{"Não mostrar", "Mostrar"},
                cfg.velocidade() ? 1 : 0, i -> cfg.velocidade(i == 1), aoMudar);
        linha(a, cfg, lista, "Cor de destaque", Config.CORES_NOMES, cfg.cor(), cfg::cor, aoMudar);

        int ap = 0;
        for (int i = 0; i < Config.APAGAR_MIN.length; i++) if (Config.APAGAR_MIN[i] == cfg.apagarMin()) ap = i;
        linha(a, cfg, lista, "Sem energia do carro, apagar a tela depois de",
                new String[]{"1 min", "10 min", "30 min"}, ap,
                i -> cfg.apagarMin(Config.APAGAR_MIN[i]), aoMudar);
        linha(a, cfg, lista, "Ao ligar o celular", new String[]{"Ficar no painel", "Abrir a navegação"},
                cfg.abrirNavegacao() ? 1 : 0, i -> cfg.abrirNavegacao(i == 1), aoMudar);

        String cidade = cfg.cidade();
        linha(a, cfg, lista, "Local do clima" + (cidade.isEmpty() ? "" : ": " + cidade),
                new String[]{"Automático", "Fixar uma cidade…"}, cidade.isEmpty() ? 0 : 1,
                i -> {
                    if (i == 0) cfg.cidadeAutomatica();
                    else {
                        if (janela[0] != null) janela[0].dismiss();
                        buscarCidade(a, cfg, aoMudar);
                    }
                }, aoMudar);

        permissoes(a, lista, janela);
        arquivo(a, cfg, lista, janela);
        sobre(a, lista, janela);

        ScrollView rolar = new ScrollView(a);
        rolar.addView(lista);
        janela[0] = new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("⚙ Configurações")
                .setView(rolar)
                .setPositiveButton("Fechar", null)
                .show();
    }

    /** Um título e uma fileira de botões; o escolhido fica na cor de destaque. */
    private static void linha(Activity a, Config cfg, LinearLayout lista, String titulo, String[] opcoes,
                              int atual, Escolha escolha, Runnable aoMudar) {
        TextView t = new TextView(a);
        t.setText(titulo);
        t.setTextColor(0xFFAAAAAA);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        t.setPadding(0, dp(a, 14), 0, dp(a, 6));
        lista.addView(t);

        LinearLayout fila = new LinearLayout(a);
        fila.setOrientation(LinearLayout.HORIZONTAL);
        TextView[] bs = new TextView[opcoes.length];
        for (int i = 0; i < opcoes.length; i++) {
            TextView b = new TextView(a);
            b.setText(opcoes[i]);
            b.setGravity(Gravity.CENTER);
            b.setTextColor(0xFFFFFFFF);
            b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            b.setMaxLines(1);
            b.setMinHeight(dp(a, 52));
            b.setPadding(dp(a, 8), 0, dp(a, 8), 0);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
            lp.setMargins(dp(a, 4), 0, dp(a, 4), 0);
            fila.addView(b, lp);
            bs[i] = b;
        }
        final int[] escolhido = {atual};
        pintores.add(() -> pintar(a, cfg, bs, escolhido[0]));
        pintar(a, cfg, bs, atual);
        for (int i = 0; i < bs.length; i++) {
            final int n = i;
            bs[i].setOnClickListener(v -> {
                escolha.em(n);
                escolhido[0] = n;
                aoMudar.run();
                // repinta todas as fileiras: se mudou a cor de destaque, a ⚙ inteira já troca de cor
                for (Runnable p : pintores) p.run();
            });
        }
        lista.addView(fila);
    }

    static final int SALVAR = 71, IMPORTAR = 72;

    /** Copiar as configurações: enviar (WhatsApp, Drive…), salvar no celular, importar. */
    private static void arquivo(Activity a, Config cfg, LinearLayout lista, AlertDialog[] janela) {
        TextView t = new TextView(a);
        t.setText("Copiar as configurações");
        t.setTextColor(0xFFAAAAAA);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        t.setPadding(0, dp(a, 14), 0, dp(a, 6));
        lista.addView(t);

        LinearLayout fila = new LinearLayout(a);
        fila.setOrientation(LinearLayout.HORIZONTAL);
        TextView enviar = botao(a, "Enviar…", 0xFF333333);
        TextView salvar = botao(a, "Salvar", 0xFF333333);
        TextView importar = botao(a, "Importar", 0xFF333333);
        for (TextView b : new TextView[]{enviar, salvar, importar}) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
            lp.setMargins(dp(a, 4), 0, dp(a, 4), 0);
            fila.addView(b, lp);
        }
        lista.addView(fila);

        enviar.setOnClickListener(v -> {
            try {
                java.io.File f = new java.io.File(Arquivos.pasta(a), Backup.NOME_ARQUIVO);
                try (java.io.FileOutputStream out = new java.io.FileOutputStream(f)) {
                    out.write(Backup.exportar(cfg.todas()).getBytes("UTF-8"));
                }
                android.content.Intent i = new android.content.Intent(android.content.Intent.ACTION_SEND)
                        .setType("application/json")
                        .putExtra(android.content.Intent.EXTRA_STREAM, Arquivos.uri(Backup.NOME_ARQUIVO))
                        .putExtra(android.content.Intent.EXTRA_SUBJECT, "Configurações do Bravo Car")
                        .addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
                fechar(janela);
                a.startActivity(android.content.Intent.createChooser(i, "Enviar configurações para…"));
            } catch (Exception e) {
                Toast.makeText(a, "Não deu para criar o arquivo", Toast.LENGTH_LONG).show();
            }
        });
        salvar.setOnClickListener(v -> {
            fechar(janela);
            a.startActivityForResult(new android.content.Intent(android.content.Intent.ACTION_CREATE_DOCUMENT)
                    .addCategory(android.content.Intent.CATEGORY_OPENABLE)
                    .setType("application/json")
                    .putExtra(android.content.Intent.EXTRA_TITLE, Backup.NOME_ARQUIVO), SALVAR);
        });
        importar.setOnClickListener(v -> {
            fechar(janela);
            a.startActivityForResult(new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT)
                    .addCategory(android.content.Intent.CATEGORY_OPENABLE)
                    .setType("*/*"), IMPORTAR);
        });
    }

    /** Acessos que o Android só libera numa tela própria (sem eles o app funciona, com menos coisas). */
    private static void permissoes(Activity a, LinearLayout lista, AlertDialog[] janela) {
        boolean musica = temAcessoMusica(a);
        boolean tela = android.provider.Settings.System.canWrite(a);

        TextView t = new TextView(a);
        t.setText("Acessos do app");
        t.setTextColor(0xFFAAAAAA);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        t.setPadding(0, dp(a, 14), 0, dp(a, 6));
        lista.addView(t);

        LinearLayout fila = new LinearLayout(a);
        fila.setOrientation(LinearLayout.HORIZONTAL);
        TextView bMusica = botao(a, musica ? "✓ Música" : "Liberar música", musica ? 0xFF2E5E35 : 0xFF333333);
        TextView bTela = botao(a, tela ? "✓ Tela e brilho" : "Liberar tela e brilho", tela ? 0xFF2E5E35 : 0xFF333333);
        for (TextView b : new TextView[]{bMusica, bTela}) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
            lp.setMargins(dp(a, 4), 0, dp(a, 4), 0);
            fila.addView(b, lp);
        }
        lista.addView(fila);

        TextView ajuda = new TextView(a);
        ajuda.setText("Música: mostrar e controlar o que está tocando.  Tela e brilho: apagar a tela sem energia do carro e baixar o brilho se o celular esquentar.");
        ajuda.setTextColor(0xFF888888);
        ajuda.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        ajuda.setPadding(dp(a, 4), dp(a, 4), dp(a, 4), 0);
        lista.addView(ajuda);

        bMusica.setOnClickListener(v -> {
            fechar(janela);
            a.startActivity(new android.content.Intent(
                    android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
        });
        bTela.setOnClickListener(v -> {
            fechar(janela);
            a.startActivity(new android.content.Intent(android.provider.Settings.ACTION_MANAGE_WRITE_SETTINGS,
                    android.net.Uri.parse("package:" + a.getPackageName())));
        });
    }

    /** Versão instalada, procurar atualização (canal direto) e desinstalar. */
    private static void sobre(Activity a, LinearLayout lista, AlertDialog[] janela) {
        TextView t = new TextView(a);
        t.setText("Sobre");
        t.setTextColor(0xFFAAAAAA);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        t.setPadding(0, dp(a, 14), 0, dp(a, 6));
        lista.addView(t);

        LinearLayout fila = new LinearLayout(a);
        fila.setOrientation(LinearLayout.HORIZONTAL);
        fila.setGravity(Gravity.CENTER_VERTICAL);
        TextView versao = new TextView(a);
        versao.setText("Bravo Car " + BuildConfig.VERSION_NAME);
        versao.setTextColor(0xFFFFFFFF);
        versao.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        versao.setPadding(dp(a, 4), 0, 0, 0);
        fila.addView(versao, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        if (Atualizador.ligado()) {
            TextView procurar = botao(a, "Procurar atualização", 0xFF333333);
            procurar.setPadding(dp(a, 16), 0, dp(a, 16), 0);
            procurar.setOnClickListener(v -> { fechar(janela); Atualizador.procurarAgora(a); });
            fila.addView(procurar, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        }
        lista.addView(fila);

        // logo abaixo de "Procurar atualização", alinhado com ele
        LinearLayout fila2 = new LinearLayout(a);
        fila2.setOrientation(LinearLayout.HORIZONTAL);
        fila2.setPadding(0, dp(a, 8), 0, 0);
        fila2.addView(new android.view.View(a), new LinearLayout.LayoutParams(0, 1, 1));
        TextView desinstalar = botao(a, "Desinstalar o Bravo Car", 0xFF5E2E2E);
        desinstalar.setPadding(dp(a, 16), 0, dp(a, 16), 0);
        desinstalar.setOnClickListener(v -> confirmarDesinstalar(a, janela));
        fila2.addView(desinstalar, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        lista.addView(fila2);
    }

    /** Pede confirmação e abre a desinstalação do Android; o celular volta à tela de início original. */
    private static void confirmarDesinstalar(Activity a, AlertDialog[] janela) {
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Desinstalar o Bravo Car?")
                .setMessage("O celular volta para a tela de início original.\n\n"
                        + "As configurações do Bravo Car são apagadas. Para guardá-las, "
                        + "use antes Copiar as configurações → Salvar.")
                .setPositiveButton("Desinstalar", (d, w) -> {
                    fechar(janela);
                    android.net.Uri app = android.net.Uri.parse("package:" + a.getPackageName());
                    try {
                        a.startActivity(new android.content.Intent(android.content.Intent.ACTION_DELETE, app));
                    } catch (android.content.ActivityNotFoundException e) {
                        // sem a tela de desinstalar: abre a página do app nas configurações do Android
                        a.startActivity(new android.content.Intent(
                                android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, app));
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    static boolean temAcessoMusica(Activity a) {
        String l = android.provider.Settings.Secure.getString(a.getContentResolver(),
                "enabled_notification_listeners");
        return l != null && l.contains(a.getPackageName() + "/");
    }

    private static void fechar(AlertDialog[] janela) {
        if (janela[0] != null) janela[0].dismiss();
    }

    /** Tamanho das letras: [A−]  100%  [A+], de 10 em 10%, com "Padrão" para voltar a 100%. */
    private static void letras(Activity a, Config cfg, LinearLayout lista, Runnable aoMudar) {
        TextView t = new TextView(a);
        t.setText("Tamanho das letras");
        t.setTextColor(0xFFAAAAAA);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        t.setPadding(0, dp(a, 14), 0, dp(a, 6));
        lista.addView(t);

        LinearLayout fila = new LinearLayout(a);
        fila.setOrientation(LinearLayout.HORIZONTAL);
        fila.setGravity(Gravity.CENTER_VERTICAL);
        TextView menos = botao(a, "A−", 0xFF333333);
        TextView valor = new TextView(a);
        valor.setGravity(Gravity.CENTER);
        valor.setTextColor(0xFFFFFFFF);
        valor.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        TextView mais = botao(a, "A+", 0xFF333333);
        TextView padrao = botao(a, "Padrão", 0xFF333333);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        lp.setMargins(dp(a, 4), 0, dp(a, 4), 0);
        fila.addView(menos, lp);
        fila.addView(valor, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        fila.addView(mais, new LinearLayout.LayoutParams(lp));
        fila.addView(padrao, new LinearLayout.LayoutParams(lp));
        lista.addView(fila);

        Runnable mostrar = () -> {
            int v = cfg.letraPct();
            valor.setText(v + "%");
            menos.setAlpha(v <= Config.LETRA_MIN ? 0.35f : 1f);
            mais.setAlpha(v >= Config.LETRA_MAX ? 0.35f : 1f);
        };
        mostrar.run();
        menos.setOnClickListener(v -> {
            cfg.letraPct(cfg.letraPct() - Config.LETRA_PASSO); mostrar.run(); aoMudar.run();
        });
        mais.setOnClickListener(v -> {
            cfg.letraPct(cfg.letraPct() + Config.LETRA_PASSO); mostrar.run(); aoMudar.run();
        });
        padrao.setOnClickListener(v -> { cfg.letraPct(100); mostrar.run(); aoMudar.run(); });
    }

    private static TextView botao(Activity a, String texto, int cor) {
        TextView b = new TextView(a);
        b.setText(texto);
        b.setGravity(Gravity.CENTER);
        b.setTextColor(0xFFFFFFFF);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        b.setSingleLine(true);
        b.setEllipsize(android.text.TextUtils.TruncateAt.END);
        b.setMinHeight(dp(a, 52));
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(dp(a, 10));
        g.setColor(cor);
        b.setBackground(g);
        return b;
    }

    private static void pintar(Activity a, Config cfg, TextView[] bs, int atual) {
        for (int i = 0; i < bs.length; i++) {
            GradientDrawable g = new GradientDrawable();
            g.setCornerRadius(dp(a, 10));
            g.setColor(i == atual ? cfg.corDestaque() : 0xFF333333);
            bs[i].setBackground(g);
        }
    }

    /** Digitar o nome da cidade, buscar no Open-Meteo e escolher na lista. */
    static void buscarCidade(Activity a, Config cfg, Runnable aoMudar) {
        EditText campo = new EditText(a);
        campo.setHint("Ex.: Ribeirão Preto");
        campo.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        campo.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Fixar a cidade do clima")
                .setView(campo)
                .setPositiveButton("Buscar", (d, w) -> {
                    String nome = campo.getText().toString().trim();
                    if (nome.length() < 2) return;
                    final boolean[] pronto = {false};
                    new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                        if (!pronto[0]) Toast.makeText(a, "Buscando a cidade…", Toast.LENGTH_SHORT).show();
                    }, 2000);
                    new Thread(() -> {
                        List<Clima.Cidade> achadas;
                        try {
                            achadas = Clima.lerCidades(Clima.baixar(Clima.urlCidades(nome)));
                            pronto[0] = true;
                        } catch (Exception e) {
                            pronto[0] = true;
                            a.runOnUiThread(() -> Toast.makeText(a, "Sem internet para buscar a cidade",
                                    Toast.LENGTH_LONG).show());
                            return;
                        }
                        a.runOnUiThread(() -> escolherCidade(a, cfg, achadas, aoMudar));
                    }).start();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private static void escolherCidade(Activity a, Config cfg, List<Clima.Cidade> achadas, Runnable aoMudar) {
        if (achadas.isEmpty()) {
            Toast.makeText(a, "Nenhuma cidade encontrada", Toast.LENGTH_LONG).show();
            return;
        }
        String[] nomes = new String[achadas.size()];
        for (int i = 0; i < nomes.length; i++) nomes[i] = achadas.get(i).nome;
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Qual delas?")
                .setItems(nomes, (d, w) -> {
                    Clima.Cidade c = achadas.get(w);
                    cfg.cidade(c.nome, c.lat, c.lon);
                    aoMudar.run();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    static int dp(Activity a, int v) {
        return Math.round(v * a.getResources().getDisplayMetrics().density);
    }
}
