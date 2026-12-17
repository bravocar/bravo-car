package br.com.bravo.car;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.BackgroundColorSpan;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.text.style.TypefaceSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Tela de Ajuda (⚙ → Ajuda): mostra os documentos de docs/ que vão dentro do app, sem internet.
 * Abas à esquerda (Como usar, Perguntas e dicas, Instalação, Privacidade), texto à direita.
 */
public class Ajuda extends Activity {

    private Config cfg;
    private LinearLayout texto;
    private ScrollView rolar;
    private final TextView[] abas = new TextView[TextoAjuda.DOCUMENTOS.length];
    private final Map<String, View> secoes = new HashMap<>();
    private String docAtual;
    private float escala;

    @Override
    protected void onCreate(Bundle salvo) {
        super.onCreate(salvo);
        cfg = new Config(this);
        escala = cfg.letraPct() / 100f;

        LinearLayout tela = new LinearLayout(this);
        tela.setOrientation(LinearLayout.HORIZONTAL);
        tela.setBackgroundColor(0xFF000000);
        tela.setPadding(dp(16), dp(12), dp(16), dp(12));

        LinearLayout menu = new LinearLayout(this);
        menu.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < abas.length; i++) {
            final int k = i;
            abas[i] = botao(TextoAjuda.NOMES[i]);
            abas[i].setOnClickListener(v -> abrir(TextoAjuda.DOCUMENTOS[k], ""));
            menu.addView(abas[i], espaco());
        }
        View vazio = new View(this);
        menu.addView(vazio, new LinearLayout.LayoutParams(1, 0, 1));
        TextView voltar = botao("‹ Voltar");
        voltar.setOnClickListener(v -> finish());
        menu.addView(voltar, espaco());
        tela.addView(menu, new LinearLayout.LayoutParams(dp(230), ViewGroup.LayoutParams.MATCH_PARENT));

        rolar = new ScrollView(this);
        texto = new LinearLayout(this);
        texto.setOrientation(LinearLayout.VERTICAL);
        texto.setPadding(dp(28), 0, dp(12), dp(40));
        rolar.addView(texto);
        tela.addView(rolar, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));

        setContentView(tela);
        abrir(TextoAjuda.DOCUMENTOS[0], "");
    }

    /** Mostra um documento; se a âncora existir, rola até a seção. */
    private void abrir(String doc, String ancora) {
        if (!doc.equals(docAtual)) {
            docAtual = doc;
            texto.removeAllViews();
            secoes.clear();
            for (TextoAjuda.Bloco b : TextoAjuda.ler(lerAsset(doc))) mostrar(b);
            for (int i = 0; i < abas.length; i++) {
                boolean esta = TextoAjuda.DOCUMENTOS[i].equals(doc);
                abas[i].setBackground(fundo(esta ? cfg.corDestaque() : 0xFF333333));
            }
        }
        View alvo = ancora.isEmpty() ? null : secoes.get(ancora);
        rolar.post(() -> rolar.scrollTo(0, alvo == null ? 0 : Math.max(0, alvo.getTop() - dp(8))));
    }

    private void mostrar(TextoAjuda.Bloco b) {
        switch (b.tipo) {
            case TITULO: {
                TextView t = linha(b.nivel == 1 ? 30 : b.nivel == 2 ? 25 : 21);
                t.setText(b.texto);
                t.setTypeface(Typeface.DEFAULT_BOLD);
                t.setTextColor(b.nivel == 1 ? cfg.corDestaque() : b.nivel == 2 ? 0xFFFFFFFF : 0xFFDDDDDD);
                t.setPadding(0, dp(b.nivel == 1 ? 8 : 22), 0, dp(6));
                texto.addView(t);
                secoes.put(b.ancora, t);
                break;
            }
            case PARAGRAFO:
            case NUMERADO: {
                TextView t = linha(19);
                rico(t, b.texto);
                t.setPadding(0, dp(4), 0, dp(6));
                texto.addView(t);
                break;
            }
            case ITEM: {
                TextView t = linha(19);
                rico(t, "•  " + b.texto);
                t.setPadding(dp(b.nivel == 0 ? 8 : 32), dp(3), 0, dp(3));
                texto.addView(t);
                break;
            }
            case CABECALHO_TABELA:
            case LINHA_TABELA: {
                boolean cab = b.tipo == TextoAjuda.Tipo.CABECALHO_TABELA;
                LinearLayout fila = new LinearLayout(this);
                fila.setOrientation(LinearLayout.HORIZONTAL);
                fila.setPadding(0, dp(cab ? 12 : 6), 0, dp(6));
                for (int i = 0; i < b.celulas.length; i++) {
                    TextView c = linha(cab ? 16 : 18);
                    rico(c, b.celulas[i]);
                    if (cab) { c.setTextColor(0xFFAAAAAA); c.setTypeface(Typeface.DEFAULT_BOLD); }
                    c.setPadding(0, 0, dp(14), 0);
                    // a última coluna (a explicação) fica mais larga
                    float peso = b.celulas.length > 1 && i == b.celulas.length - 1 ? 1.6f : 1f;
                    fila.addView(c, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, peso));
                }
                texto.addView(fila);
                View traco = new View(this);
                traco.setBackgroundColor(0xFF2A2A2A);
                texto.addView(traco, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
                break;
            }
            case CODIGO: {
                TextView t = linha(16);
                t.setText(b.texto);
                t.setTypeface(Typeface.MONOSPACE);
                t.setTextColor(0xFFDDDDDD);
                t.setBackground(fundo(0xFF1C1C1C));
                t.setPadding(dp(12), dp(8), dp(12), dp(8));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.setMargins(0, dp(6), 0, dp(8));
                texto.addView(t, lp);
                break;
            }
            case SEPARADOR: {
                View traco = new View(this);
                traco.setBackgroundColor(0xFF444444);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
                lp.setMargins(0, dp(16), 0, dp(16));
                texto.addView(traco, lp);
                break;
            }
        }
    }

    /** Texto com negrito, código e links: os links para outros documentos da Ajuda funcionam ao tocar. */
    private void rico(TextView t, String md) {
        SpannableStringBuilder s = new SpannableStringBuilder();
        boolean temLink = false;
        for (TextoAjuda.Trecho tr : TextoAjuda.trechos(md)) {
            int ini = s.length();
            s.append(tr.texto);
            int fim = s.length();
            if (tr.negrito) s.setSpan(new StyleSpan(Typeface.BOLD), ini, fim, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            if (tr.codigo) {
                s.setSpan(new TypefaceSpan("monospace"), ini, fim, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                s.setSpan(new BackgroundColorSpan(0xFF262626), ini, fim, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            String[] dest = tr.link == null ? null : TextoAjuda.destino(tr.link, docAtual);
            if (dest != null) {
                temLink = true;
                final int cor = cfg.corDestaque();
                s.setSpan(new ClickableSpan() {
                    @Override public void onClick(View v) { abrir(dest[0], dest[1]); }
                    @Override public void updateDrawState(TextPaint p) { p.setColor(cor); p.setUnderlineText(true); }
                }, ini, fim, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            } else if (tr.link != null) {
                // site ou documento de fora: só destaca (no carro não abrimos o navegador)
                s.setSpan(new ForegroundColorSpan(0xFFCCCCCC), ini, fim, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        t.setText(s);
        if (temLink) t.setMovementMethod(LinkMovementMethod.getInstance());
    }

    private TextView linha(float sp) {
        TextView t = new TextView(this);
        t.setTextColor(0xFFEEEEEE);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, Math.max(sp * escala, 14));
        t.setLineSpacing(0, 1.15f);
        return t;
    }

    private TextView botao(String rotulo) {
        TextView b = new TextView(this);
        b.setText(rotulo);
        b.setTextColor(0xFFFFFFFF);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, Math.max(19 * escala, 16));
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(dp(64));
        b.setPadding(dp(10), dp(8), dp(10), dp(8));
        b.setBackground(fundo(0xFF333333));
        return b;
    }

    private LinearLayout.LayoutParams espaco() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(10));
        return lp;
    }

    private GradientDrawable fundo(int cor) {
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(dp(12));
        g.setColor(cor);
        return g;
    }

    private String lerAsset(String nome) {
        try (InputStream in = getAssets().open(nome)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return out.toString("UTF-8");
        } catch (Exception e) {
            return "# Ajuda\n\nNão foi possível abrir este texto.";
        }
    }

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
