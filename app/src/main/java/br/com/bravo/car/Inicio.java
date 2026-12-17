package br.com.bravo.car;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.location.Address;
import android.location.Geocoder;
import android.location.GnssStatus;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiManager;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.telephony.PhoneStateListener;
import android.telephony.SignalStrength;
import android.telephony.TelephonyManager;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.GestureDetector;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ViewFlipper;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Tela de início do Bravo Car (concepção: README.md na pasta do projeto).
 * Quadros de apps de um lado (Navegação, Música, Mensageiro, livre, Assistente, Apps), informações do
 * outro (hora, data, clima, indicadores) e a engrenagem com as personalizações.
 * Arrastar para o lado mostra a tela do Carro (OBD, fase 2).
 */
public class Inicio extends Activity implements LocationListener {

    private static final int LARANJA = Tema.LARANJA;
    private static final int VERMELHO = Tema.VERMELHO;
    private static final int VERDE = Tema.VERDE;
    private static final int APAGADO = 0xFF555555;
    private static final int CINZA = 0xFFAAAAAA;
    private static final String[] DIAS = {"DOM", "SEG", "TER", "QUA", "QUI", "SEX", "SAB"};
    private static final long MEIA_HORA = 30 * 60 * 1000L;
    private static final float MIN_IMPORTANTE = 0.9f;

    private Config cfg;
    private ViewFlipper telas;
    private LinearLayout linha, quadros;
    private View infos;
    private TextView data, velocidade, mostradores, climaIcone, climaTemp, climaLocal, climaHoras, engrenagem;
    private LocationManager lm;
    private TelephonyManager tm;
    private GestureDetector gestos;
    private final Handler relogio = new Handler(Looper.getMainLooper());

    private MediaSessionManager msm;
    private ComponentName ouvinte;
    private MediaController controle;
    private String pacoteMusica = "";
    private ImageView musCapa, musIcone;
    private View musQuadro;
    private TextView musNome, musArtista, musTocar;

    private Calor calor;
    private int kmh = 0;
    private boolean noite = false;
    private Tema tema = new Tema(false);
    private static final Tema CLARO = new Tema(true);
    private static boolean jaAbriuNavegacao = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.inicio);
        cfg = new Config(this);

        telas = findViewById(R.id.telas);
        linha = findViewById(R.id.linha);
        quadros = findViewById(R.id.quadros);
        infos = findViewById(R.id.infos);
        data = findViewById(R.id.data);
        velocidade = findViewById(R.id.velocidade);
        mostradores = findViewById(R.id.mostradores);
        climaIcone = findViewById(R.id.climaIcone);
        climaTemp = findViewById(R.id.climaTemp);
        climaLocal = findViewById(R.id.climaLocal);
        climaHoras = findViewById(R.id.climaHoras);
        engrenagem = findViewById(R.id.engrenagem);

        lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        tm = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
        msm = (MediaSessionManager) getSystemService(Context.MEDIA_SESSION_SERVICE);
        ouvinte = new ComponentName(this, MediaListener.class);

        engrenagem.setOnClickListener(v -> {
            if (andando()) return;
            Engrenagem.mostrar(this, cfg, this::aoMudarConfig);
        });

        gestos = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onFling(MotionEvent a, MotionEvent b, float vx, float vy) {
                if (a == null || b == null) return false;
                float dx = b.getX() - a.getX();
                if (Math.abs(dx) < 150 || Math.abs(dx) < Math.abs(b.getY() - a.getY())) return false;
                trocarTela(dx < 0);
                return true;
            }
        });

        calor = new Calor(this);
        calor.ligar();
        registrarVoltar();

        montar();
        aplicarTempoDeTela();

        List<String> faltam = new ArrayList<>();
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            faltam.add(Manifest.permission.ACCESS_FINE_LOCATION);
            faltam.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        }
        if (checkSelfPermission(Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED)
            faltam.add(Manifest.permission.READ_PHONE_STATE);
        if (android.os.Build.VERSION.SDK_INT >= 33
                && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED)
            faltam.add("android.permission.POST_NOTIFICATIONS"); // aviso de celular quente
        if (!faltam.isEmpty()) requestPermissions(faltam.toArray(new String[0]), 1);
    }

    private void aoMudarConfig() {
        montar();
        aplicarTempoDeTela();
        atualizarClima(true);
    }

    /** Monta a tela inteira conforme a configuração. */
    private void montar() {
        // lados
        linha.removeAllViews();
        if (cfg.appsDireita()) { linha.addView(infos); linha.addView(quadros); }
        else { linha.addView(quadros); linha.addView(infos); }

        aplicarLuz();
        montarQuadros();
        climaTemp.setTextColor(cfg.corDestaque());
        velocidade.setTextColor(cfg.corDestaque());
        velocidade.setVisibility(cfg.velocidade() ? View.VISIBLE : View.GONE);
        mostrarVelocidade();
        mostrarClima();
        atualizarData();
        atualizarMostradores();
        aplicarLetras(findViewById(R.id.telas), cfg.letraPct() / 100f);
        aplicarTema();
        conectarMusica();
    }

    /** Modo claro (dia) ou escuro (noite): fundo da tela e cor de todos os textos. */
    private void aplicarTema() {
        View telasV = findViewById(R.id.telas);
        telasV.setBackgroundColor(tema.fundo());
        pintarTextos(telasV);
    }

    private void pintarTextos(View v) {
        if (v.getTag(R.id.semTema) != null) return;
        if (v instanceof TextView) {
            TextView t = (TextView) v;
            // a cor "base" é a do modo escuro; se o código trocou a cor depois (ex.: cor de destaque
            // nova), a atual passa a ser a base
            int atual = t.getCurrentTextColor();
            Integer base = (Integer) t.getTag(R.id.corBase);
            if (base == null || (atual != base && atual != CLARO.texto(base))) base = atual;
            t.setTag(R.id.corBase, base);
            t.setTextColor(tema.texto(base));
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) pintarTextos(g.getChildAt(i));
        }
    }

    // ================================================================ quadros

    private void montarQuadros() {
        quadros.removeAllViews();
        musCapa = null; musNome = null; musArtista = null; musTocar = null; musQuadro = null;
        capaAtual = null; // o quadro novo começa sem capa; atualizarMusica() a põe de volta
        pacoteMusica = "";
        int[] ordem = Categorias.ordemNaTela(cfg.seisQuadros());
        Set<String> instalados = instalados();
        LinearLayout fila = null;
        for (int k = 0; k < ordem.length; k++) {
            if (k % 2 == 0) {
                fila = new LinearLayout(this);
                fila.setOrientation(LinearLayout.HORIZONTAL);
                quadros.addView(fila, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
            }
            fila.addView(quadro(ordem[k], instalados));
        }
    }

    /**
     * App do quadro i: o escolhido, o sugerido, ou "" (vazio).
     * A sugestão só é gravada quando acha um app; se não achar (app ainda não instalado, ou o
     * Android ainda não entregou a lista logo após instalar), tenta de novo na próxima vez.
     * Vazio gravado ("") é escolha do usuário (Remover) e não é sugerido de novo.
     */
    private String appDoQuadro(int i, Set<String> instalados) {
        String cat = Config.CATEGORIAS[i];
        if (Categorias.APPS.equals(cat)) return "";
        String q = cfg.quadro(i);
        if (q == null) {
            q = Categorias.sugerir(cat, instalados);
            if (q == null) return "";
            cfg.quadro(i, q);
        }
        return instalados.contains(q) ? q : "";
    }

    private View quadro(int i, Set<String> instalados) {
        String cat = Config.CATEGORIAS[i];
        String pacote = appDoQuadro(i, instalados);
        LayoutInflater inf = getLayoutInflater();

        if (Categorias.MUSICA.equals(cat) && !pacote.isEmpty()) return quadroMusica(i, pacote);

        View q = inf.inflate(R.layout.quadro, quadros, false);
        ImageView icone = q.findViewById(R.id.icone);
        TextView nome = q.findViewById(R.id.nome);
        TextView mais = q.findViewById(R.id.mais);

        if (Categorias.APPS.equals(cat)) {
            q.setBackground(fundo(false));
            icone.setImageResource(R.drawable.apps);
            icone.setColorFilter(tema.iconeApps());
            nome.setText("Apps");
            q.setOnClickListener(v -> listarApps("Apps", null, this::abrirApp));
        } else if (pacote.isEmpty()) {
            q.setBackground(fundo(true));
            icone.setVisibility(View.GONE);
            mais.setVisibility(View.VISIBLE);
            mais.setTextColor(cfg.corDestaque());
            nome.setText(Categorias.titulo(cat));
            nome.setTextColor(0xFF999999);
            q.setOnClickListener(v -> {
                if (!andando()) escolherParaQuadro(i);
            });
        } else {
            q.setBackground(fundo(false));
            icone.setImageDrawable(iconeDe(pacote));
            nome.setText(nomeDe(pacote));
            q.setOnClickListener(v -> abrirApp(pacote));
            q.setOnLongClickListener(v -> { menuQuadro(i); return true; });
        }
        return q;
    }

    private View quadroMusica(int i, String pacote) {
        View q = getLayoutInflater().inflate(R.layout.quadro_musica, quadros, false);
        q.setClipToOutline(true);
        q.setTag(R.id.semTema, true); // as cores deste quadro são feitas em pintarMusica()
        musQuadro = q;

        pacoteMusica = pacote;
        musCapa = q.findViewById(R.id.capa);
        musNome = q.findViewById(R.id.nome);
        musArtista = q.findViewById(R.id.artista);
        musTocar = q.findViewById(R.id.tocar);
        musTocar.setTextColor(cfg.corDestaque());
        musIcone = q.findViewById(R.id.icone);
        musIcone.setImageDrawable(iconeDe(pacote));

        View topo = q.findViewById(R.id.topo);
        topo.setOnClickListener(v -> abrirApp(pacote));
        topo.setOnLongClickListener(v -> { menuQuadro(i); return true; });
        q.findViewById(R.id.anterior).setOnClickListener(v -> {
            if (controle != null) controle.getTransportControls().skipToPrevious();
            else teclaMidia(KeyEvent.KEYCODE_MEDIA_PREVIOUS);
        });
        q.findViewById(R.id.proxima).setOnClickListener(v -> {
            if (controle != null) controle.getTransportControls().skipToNext();
            else teclaMidia(KeyEvent.KEYCODE_MEDIA_NEXT);
        });
        musTocar.setOnClickListener(v -> {
            if (controle == null) {
                // nada tocando: pede para tocar; se o app não estiver aberto, abre
                teclaMidia(KeyEvent.KEYCODE_MEDIA_PLAY);
                relogio.postDelayed(() -> { if (controle == null) abrirApp(pacote); }, 1500);
            } else if (estaTocando()) controle.getTransportControls().pause();
            else controle.getTransportControls().play();
        });
        atualizarMusica();
        pintarMusica();
        return q;
    }

    /**
     * Com capa: fica escuro (texto branco sobre a capa escurecida), nos dois modos.
     * Sem capa: segue o tema, como os outros quadros (branco no modo claro).
     */
    private void pintarMusica() {
        if (musQuadro == null) return;
        boolean claro = tema.claro && capaAtual == null;
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(dp(14));
        g.setColor(claro ? tema.quadro(noite) : noite ? 0xFF141414 : 0xFF262626);
        g.setStroke(dp(1), (cfg.corDestaque() & 0x00FFFFFF) | 0x66000000);
        musQuadro.setBackground(g);
        musQuadro.findViewById(R.id.escurecer).setVisibility(claro ? View.GONE : View.VISIBLE);
        musQuadro.findViewById(R.id.controles).setBackgroundColor(claro ? 0x0F000000 : 0x66000000);
        musNome.setTextColor(claro ? 0xFF111111 : 0xFFFFFFFF);
        musArtista.setTextColor(claro ? 0xFF555555 : 0xFFCCCCCC);
        int botoes = claro ? 0xFF333333 : 0xFFFFFFFF;
        ((TextView) musQuadro.findViewById(R.id.anterior)).setTextColor(botoes);
        ((TextView) musQuadro.findViewById(R.id.proxima)).setTextColor(botoes);
        musTocar.setTextColor(cfg.corDestaque());
    }

    /** Fundo do quadro: cheio (com borda na cor de destaque) ou pontilhado (vazio). */
    private Drawable fundo(boolean vazio) {
        int cor = cfg.corDestaque();
        GradientDrawable normal = new GradientDrawable();
        normal.setCornerRadius(dp(14));
        if (vazio) {
            normal.setColor(0x00000000);
            normal.setStroke(dp(2), tema.bordaVazia(), dp(10), dp(8));
        } else {
            normal.setColor(tema.quadro(noite));
            normal.setStroke(dp(1), (cor & 0x00FFFFFF) | 0x66000000);
        }
        GradientDrawable apertado = new GradientDrawable();
        apertado.setCornerRadius(dp(14));
        apertado.setColor((cor & 0x00FFFFFF) | 0x44000000);
        apertado.setStroke(dp(2), cor);
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_pressed}, apertado);
        s.addState(new int[]{}, normal);
        return s;
    }

    private void menuQuadro(int i) {
        if (andando()) return;
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Categorias.titulo(Config.CATEGORIAS[i]))
                .setItems(new String[]{"Trocar app", "Remover"}, (d, w) -> {
                    if (w == 0) escolherParaQuadro(i);
                    else { cfg.quadro(i, null); montar(); }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    /** Lista os apps da categoria (instalados) e "Outro app…"; quadros livres: todos os apps. */
    private void escolherParaQuadro(int i) {
        String cat = Config.CATEGORIAS[i];
        AoEscolher salvar = p -> { cfg.quadro(i, p); montar(); };
        List<String> conhecidos = new ArrayList<>();
        Set<String> inst = instalados();
        for (String p : Categorias.pacotes(cat)) if (inst.contains(p)) conhecidos.add(p);
        if (conhecidos.isEmpty()) {
            listarApps("Escolha o app: " + Categorias.titulo(cat), null, salvar);
            return;
        }
        String[] nomes = new String[conhecidos.size() + 1];
        for (int k = 0; k < conhecidos.size(); k++) nomes[k] = nomeDe(conhecidos.get(k));
        nomes[nomes.length - 1] = "Outro app…";
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Categorias.titulo(cat))
                .setItems(nomes, (d, w) -> {
                    if (w < conhecidos.size()) salvar.app(conhecidos.get(w));
                    else listarApps("Escolha o app: " + Categorias.titulo(cat), null, salvar);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private interface AoEscolher { void app(String pacote); }

    private void listarApps(String titulo, String ignorar, AoEscolher acao) {
        PackageManager pm = getPackageManager();
        Intent q = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> lista = new ArrayList<>(pm.queryIntentActivities(q, 0));
        lista.removeIf(r -> r.activityInfo.packageName.equals(getPackageName())
                || r.activityInfo.packageName.equals(ignorar));
        Collections.sort(lista, (x, y) -> x.loadLabel(pm).toString()
                .compareToIgnoreCase(y.loadLabel(pm).toString()));
        String[] nomes = new String[lista.size()];
        for (int i = 0; i < nomes.length; i++) nomes[i] = lista.get(i).loadLabel(pm).toString();
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(titulo)
                .setItems(nomes, (d, w) -> acao.app(lista.get(w).activityInfo.packageName))
                .setNegativeButton("Fechar", null)
                .show();
    }

    private Set<String> instalados() {
        Set<String> s = new HashSet<>();
        Intent q = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        for (ResolveInfo r : getPackageManager().queryIntentActivities(q, 0))
            s.add(r.activityInfo.packageName);
        return s;
    }

    private Drawable iconeDe(String pacote) {
        try { return getPackageManager().getApplicationIcon(pacote); }
        catch (Exception e) { return getDrawable(android.R.drawable.ic_menu_help); }
    }

    private String nomeDe(String pacote) {
        try {
            PackageManager pm = getPackageManager();
            return pm.getApplicationLabel(pm.getApplicationInfo(pacote, 0)).toString();
        } catch (Exception e) { return pacote; }
    }

    private void abrirApp(String pacote) {
        Intent i = getPackageManager().getLaunchIntentForPackage(pacote);
        if (i == null) {
            Toast.makeText(this, "App não instalado", Toast.LENGTH_SHORT).show();
            return;
        }
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
    }

    /** Trava de segurança: acima de 10 km/h não deixa configurar. */
    private boolean andando() {
        if (kmh > 10) {
            Toast.makeText(this, "Pare o carro para configurar", Toast.LENGTH_SHORT).show();
            return true;
        }
        return false;
    }

    // ================================================================ música

    private final MediaSessionManager.OnActiveSessionsChangedListener sessoesMudaram = this::escolherSessao;

    private final MediaController.Callback cb = new MediaController.Callback() {
        @Override public void onPlaybackStateChanged(PlaybackState state) { atualizarMusica(); }
        @Override public void onMetadataChanged(MediaMetadata metadata) { atualizarMusica(); }
        @Override public void onSessionDestroyed() { controle = null; atualizarMusica(); }
    };

    private void conectarMusica() {
        desconectarMusica();
        if (musNome == null) return;
        try {
            msm.addOnActiveSessionsChangedListener(sessoesMudaram, ouvinte);
            escolherSessao(msm.getActiveSessions(ouvinte));
        } catch (SecurityException e) {
            musArtista.setText("libere a música na ⚙");
        }
    }

    /** Busca de novo a sessão de música, sem desligar o aviso de mudanças. */
    private void reconectarMusica() {
        if (musNome == null) return;
        try { escolherSessao(msm.getActiveSessions(ouvinte)); } catch (Exception ignored) { }
    }

    private void desconectarMusica() {
        try { msm.removeOnActiveSessionsChangedListener(sessoesMudaram); } catch (Exception ignored) { }
        if (controle != null) controle.unregisterCallback(cb);
        controle = null;
    }

    /** Prefere o app do quadro Música; senão o que estiver tocando. */
    private void escolherSessao(List<MediaController> lista) {
        MediaController melhor = null;
        if (lista != null) {
            for (MediaController c : lista) if (c.getPackageName().equals(pacoteMusica)) { melhor = c; break; }
            if (melhor == null) for (MediaController c : lista) {
                PlaybackState st = c.getPlaybackState();
                if (st != null && st.getState() == PlaybackState.STATE_PLAYING) { melhor = c; break; }
            }
        }
        if (controle != null) controle.unregisterCallback(cb);
        controle = melhor;
        if (controle != null) controle.registerCallback(cb);
        atualizarMusica();
    }

    private Bitmap capaAtual;

    private void atualizarMusica() {
        runOnUiThread(() -> {
            if (musNome == null) return;
            MediaMetadata m = controle == null ? null : controle.getMetadata();
            if (m == null) {
                musNome.setText(nomeDe(pacoteMusica));
                musArtista.setText("toque ▶ para tocar");
                musCapa.setImageDrawable(null);
                musIcone.setVisibility(View.VISIBLE);
                capaAtual = null;
                pintarMusica();
                musTocar.setText("▶");
                return;
            }
            String t = m.getString(MediaMetadata.METADATA_KEY_TITLE);
            String a = m.getString(MediaMetadata.METADATA_KEY_ARTIST);
            musNome.setText(t != null ? t : "");
            musArtista.setText(a != null ? a : "");
            Bitmap b = m.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
            if (b == null) b = m.getBitmap(MediaMetadata.METADATA_KEY_ART);
            if (b != capaAtual) {
                capaAtual = b;
                musCapa.setImageBitmap(b);
                pintarMusica();
            }
            musTocar.setText(estaTocando() ? "❚❚" : "▶");
            // com a capa no fundo, o ícone do app sai para sobrar espaço para o artista
            musIcone.setVisibility(b != null ? View.GONE : View.VISIBLE);
        });
    }

    private boolean estaTocando() {
        if (controle == null) return false;
        PlaybackState st = controle.getPlaybackState();
        return st != null && st.getState() == PlaybackState.STATE_PLAYING;
    }

    private void teclaMidia(int code) {
        AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        long t = SystemClock.uptimeMillis();
        am.dispatchMediaKeyEvent(new KeyEvent(t, t, KeyEvent.ACTION_DOWN, code, 0));
        am.dispatchMediaKeyEvent(new KeyEvent(t, t, KeyEvent.ACTION_UP, code, 0));
    }

    // ================================================================ clima

    private boolean buscandoClima = false;

    /** Busca a previsão se a guardada tiver mais de 30 min ou se o local mudou. */
    private void atualizarClima(boolean forcar) {
        if (buscandoClima) return;
        final double lat, lon;
        final boolean fixa = !cfg.cidade().isEmpty();
        if (fixa) { lat = cfg.cidadeLat(); lon = cfg.cidadeLon(); }
        else if (cfg.temPosicao()) { lat = cfg.lat(); lon = cfg.lon(); }
        else { mostrarClima(); return; }
        boolean velho = System.currentTimeMillis() - cfg.climaHora() > MEIA_HORA;
        boolean outroLocal = fixa ? !cfg.cidade().equals(cfg.climaLocal()) : false;
        if (!forcar && !velho && !outroLocal) return;

        buscandoClima = true;
        // demorou mais de 2 s: avisa que está carregando
        relogio.postDelayed(() -> {
            if (buscandoClima) climaHoras.setText("atualizando o clima…");
        }, 2000);
        new Thread(() -> {
            try {
                String json = Clima.baixar(Clima.urlPrevisao(lat, lon));
                Clima.ler(json, 0); // confere se a resposta é válida
                String local = fixa ? cfg.cidade() : nomeDoLugar(lat, lon);
                cfg.clima(json, System.currentTimeMillis(), local);
            } catch (Exception ignored) {
                // sem internet: fica a previsão guardada
            }
            buscandoClima = false;
            runOnUiThread(this::mostrarClima);
        }).start();
    }

    private String nomeDoLugar(double lat, double lon) {
        try {
            List<Address> l = new Geocoder(this, new Locale("pt", "BR")).getFromLocation(lat, lon, 1);
            if (l != null && !l.isEmpty()) {
                String c = l.get(0).getSubAdminArea();
                if (c == null) c = l.get(0).getLocality();
                if (c != null) return c;
            }
        } catch (Exception ignored) { }
        return "Aqui";
    }

    private void mostrarClima() {
        String json = cfg.climaJson();
        if (json == null) {
            climaIcone.setText("");
            climaTemp.setText("");
            climaLocal.setText(cfg.cidade().isEmpty() && !cfg.temPosicao()
                    ? "clima: aguardando localização" : "clima indisponível");
            climaHoras.setText("");
            return;
        }
        Calendar agora = Calendar.getInstance();
        Calendar quando = Calendar.getInstance();
        quando.setTimeInMillis(cfg.climaHora());
        int dias = agora.get(Calendar.DAY_OF_YEAR) - quando.get(Calendar.DAY_OF_YEAR);
        if (dias < 0) dias += 365;
        int hora = agora.get(Calendar.HOUR_OF_DAY) + 24 * dias;
        Clima.Previsao p;
        try { p = Clima.ler(json, hora); } catch (Exception e) { return; }

        boolean f = cfg.fahrenheit();
        climaIcone.setText(Clima.icone(p.codigo, p.dia));
        climaTemp.setText(Clima.grau(p.temperatura, f));
        String local = cfg.climaLocal();
        if (System.currentTimeMillis() - cfg.climaHora() > 45 * 60 * 1000L)
            local += String.format(Locale.US, "\natualizado às %02d:%02d",
                    quando.get(Calendar.HOUR_OF_DAY), quando.get(Calendar.MINUTE));
        climaLocal.setText(local);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < p.proximas.size() && i < 3; i++) {
            Clima.Hora h = p.proximas.get(i);
            if (i > 0) sb.append("  ");
            sb.append(h.hora).append("h ").append(Clima.icone(h.codigo, h.hora >= 6 && h.hora < 18))
                    .append(' ').append(Clima.grau(h.temperatura, f));
        }
        climaHoras.setText(sb);
    }

    // ================================================================ dia e noite, letras, tela

    /** Aplica dia/noite; devolve true se mudou (aí a tela precisa ser remontada). */
    private boolean aplicarLuz() {
        String luz = cfg.luz();
        boolean n;
        if (Config.LUZ_NOITE.equals(luz)) n = true;
        else if (Config.LUZ_DIA.equals(luz)) n = false;
        else {
            Calendar agora = Calendar.getInstance();
            if (!cfg.cidade().isEmpty()) n = Sol.ehNoite(cfg.cidadeLat(), cfg.cidadeLon(), agora);
            else if (cfg.temPosicao()) n = Sol.ehNoite(cfg.lat(), cfg.lon(), agora);
            else { int h = agora.get(Calendar.HOUR_OF_DAY); n = h < 6 || h >= 18; }
        }
        boolean mudou = n != noite;
        noite = n;
        tema = new Tema(Tema.claro(luz, n)); // dia = claro; noite = escuro e brilho baixo
        WindowManager.LayoutParams lp = getWindow().getAttributes();
        lp.screenBrightness = noite ? 0.12f : WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
        getWindow().setAttributes(lp);
        infos.setAlpha(noite ? 0.8f : 1f);
        return mudou;
    }

    /** Multiplica o tamanho de todos os textos pelo fator (guardando o tamanho original). */
    private void aplicarLetras(View v, float fator) {
        if (v instanceof TextView) {
            TextView t = (TextView) v;
            Object base = t.getTag(R.id.tamanhoBase);
            if (base == null) { base = t.getTextSize(); t.setTag(R.id.tamanhoBase, base); }
            // textos que o motorista lê de relance (hora, temperatura, nome dos apps, velocidade)
            // nunca ficam menores que 90% do normal
            float f = "importante".equals(t.getTag()) ? Math.max(fator, MIN_IMPORTANTE) : fator;
            t.setTextSize(TypedValue.COMPLEX_UNIT_PX, (Float) base * f);
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) aplicarLetras(g.getChildAt(i), fator);
        }
    }

    /** Tempo para a tela apagar sem energia (com energia ela fica acesa: stay_on_while_plugged_in). */
    private void aplicarTempoDeTela() {
        if (!Settings.System.canWrite(this)) return;
        try {
            Settings.System.putInt(getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT,
                    cfg.apagarMin() * 60 * 1000);
        } catch (Exception ignored) { }
    }

    private void trocarTela(boolean paraFrente) {
        int alvo = paraFrente ? 1 : 0;
        if (telas.getDisplayedChild() == alvo) return;
        telas.setInAnimation(AnimationUtils.loadAnimation(this,
                paraFrente ? android.R.anim.fade_in : android.R.anim.slide_in_left));
        telas.setOutAnimation(AnimationUtils.loadAnimation(this,
                paraFrente ? android.R.anim.fade_out : android.R.anim.slide_out_right));
        telas.setDisplayedChild(alvo);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent e) {
        // o arrasto é visto antes dos botões; se foi arrasto, cancela o toque no botão
        if (gestos.onTouchEvent(e)) {
            MotionEvent c = MotionEvent.obtain(e);
            c.setAction(MotionEvent.ACTION_CANCEL);
            super.dispatchTouchEvent(c);
            c.recycle();
            return true;
        }
        return super.dispatchTouchEvent(e);
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    // ================================================================ GPS e indicadores

    private String gpsTexto = "";
    private long ultimoGps = 0;
    private int satUsados = 0, satVistos = 0;
    private int nivelCelular = -1;

    private final GnssStatus.Callback satelites = new GnssStatus.Callback() {
        @Override public void onSatelliteStatusChanged(GnssStatus s) {
            int u = 0;
            for (int i = 0; i < s.getSatelliteCount(); i++) if (s.usedInFix(i)) u++;
            satUsados = u;
            satVistos = s.getSatelliteCount();
        }
    };

    private void ligarGps() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            gpsTexto = "sem permissão";
            return;
        }
        try {
            lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2000, 0, this);
            if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER))
                lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 10000, 0, this);
            lm.registerGnssStatusCallback(satelites, relogio);
            if (!cfg.temPosicao()) {
                Location u = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                if (u == null) u = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                if (u != null) guardarPosicao(u);
            }
        } catch (Exception e) {
            gpsTexto = "indisponível";
        }
    }

    @Override
    public void onLocationChanged(Location l) {
        boolean doGps = LocationManager.GPS_PROVIDER.equals(l.getProvider());
        if (doGps) ultimoGps = SystemClock.elapsedRealtime();
        else if (SystemClock.elapsedRealtime() - ultimoGps < 10000) return;
        gpsTexto = doGps ? "" : "rede";
        kmh = doGps && l.hasSpeed() ? Math.round(l.getSpeed() * 3.6f) : 0;
        if (kmh < 3) kmh = 0; // parado: não fica mostrando 1, 2 km/h
        mostrarVelocidade();
        guardarPosicao(l);
    }

    private void mostrarVelocidade() {
        if (cfg.velocidade()) velocidade.setText(kmh + " km/h");
    }

    private void guardarPosicao(Location l) {
        boolean primeira = !cfg.temPosicao();
        if (primeira || Math.abs(cfg.lat() - l.getLatitude()) > 0.05
                || Math.abs(cfg.lon() - l.getLongitude()) > 0.05) {
            cfg.posicao(l.getLatitude(), l.getLongitude());
            if (cfg.cidade().isEmpty()) atualizarClima(true); // mudou de cidade
        }
    }

    @Override public void onProviderEnabled(String p) { }
    @Override public void onProviderDisabled(String p) {
        if (LocationManager.GPS_PROVIDER.equals(p)) gpsTexto = "desligado";
    }
    @Override public void onStatusChanged(String p, int s, Bundle b) { }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] res) {
        ligarGps();
        ligarSinal();
    }

    @SuppressWarnings("deprecation")
    private final PhoneStateListener sinal = new PhoneStateListener() {
        @Override public void onSignalStrengthsChanged(SignalStrength s) { nivelCelular = s.getLevel(); }
    };

    @SuppressWarnings("deprecation")
    private void ligarSinal() {
        try { tm.listen(sinal, PhoneStateListener.LISTEN_SIGNAL_STRENGTHS); } catch (Exception ignored) { }
    }

    @SuppressWarnings("deprecation")
    private void desligarSinal() {
        try { tm.listen(sinal, PhoneStateListener.LISTEN_NONE); } catch (Exception ignored) { }
    }

    private void atualizarData() {
        Calendar c = Calendar.getInstance();
        data.setText(String.format(Locale.US, "%s %02d/%02d/%02d",
                DIAS[c.get(Calendar.DAY_OF_WEEK) - 1], c.get(Calendar.DAY_OF_MONTH),
                c.get(Calendar.MONTH) + 1, c.get(Calendar.YEAR) % 100));
    }

    private void texto(SpannableStringBuilder sb, String t, int cor) {
        int ini = sb.length();
        sb.append(t);
        sb.setSpan(new ForegroundColorSpan(tema.status(cor)), ini, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    /** GPS e chip numa linha, Wi‑Fi e bateria na outra. */
    private void atualizarMostradores() {
        SpannableStringBuilder sb = new SpannableStringBuilder();
        int corGps = satUsados >= 4 ? VERDE : (satUsados > 0 || !gpsTexto.isEmpty()) ? LARANJA : VERMELHO;
        texto(sb, "GPS ", CINZA);
        texto(sb, gpsTexto.isEmpty() ? satUsados + "/" + satVistos : gpsTexto, corGps);

        sb.append("     ");
        String op = tm.getNetworkOperatorName();
        if (op == null || op.isEmpty()) texto(sb, "sem chip", APAGADO);
        else {
            int n = Math.max(nivelCelular, 0);
            texto(sb, op + " " + tipoRede() + " ", CINZA);
            texto(sb, n * 25 + "%", n >= 2 ? VERDE : LARANJA);
        }

        sb.append("\n");
        int w = nivelWifi();
        texto(sb, "Wi‑Fi ", CINZA);
        if (w < 0) texto(sb, "desligado", APAGADO);
        else texto(sb, w * 25 + "%", w >= 2 ? VERDE : LARANJA);

        Intent b = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (b != null) {
            int nivel = b.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int esc = b.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            boolean carregando = b.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0;
            int pct = nivel * 100 / Math.max(esc, 1);
            sb.append("     ");
            texto(sb, "Bateria ", CINZA);
            texto(sb, pct + "%" + (carregando ? " ⚡" : ""),
                    pct <= 15 && !carregando ? VERMELHO : 0xFFCCCCCC);
        }
        if (calor.quente()) {
            sb.append("\n");
            texto(sb, "⚠ celular quente: " + calor.graus() + " °C", VERMELHO);
        }
        mostradores.setText(sb);
    }

    private String tipoRede() {
        int t;
        try { t = tm.getDataNetworkType(); } catch (SecurityException e) { return ""; }
        switch (t) {
            case TelephonyManager.NETWORK_TYPE_NR: return "5G";
            case TelephonyManager.NETWORK_TYPE_LTE: return "4G";
            case TelephonyManager.NETWORK_TYPE_HSPAP:
            case TelephonyManager.NETWORK_TYPE_HSPA:
            case TelephonyManager.NETWORK_TYPE_HSDPA:
            case TelephonyManager.NETWORK_TYPE_HSUPA:
            case TelephonyManager.NETWORK_TYPE_UMTS: return "3G";
            case TelephonyManager.NETWORK_TYPE_EDGE:
            case TelephonyManager.NETWORK_TYPE_GPRS: return "2G";
            default: return "";
        }
    }

    /** 0 a 4, ou -1 se o Wi-Fi não estiver conectado. */
    @SuppressWarnings("deprecation")
    private int nivelWifi() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkCapabilities nc = cm.getNetworkCapabilities(cm.getActiveNetwork());
        if (nc == null || !nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return -1;
        WifiManager wm = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        return WifiManager.calculateSignalLevel(wm.getConnectionInfo().getRssi(), 5);
    }

    // ================================================================ ciclo de vida

    /** A cada 5 s: indicadores. A cada minuto: data, dia/noite e clima (se estiver velho). */
    private int tiques = 0;
    private final Runnable tique = new Runnable() {
        @Override public void run() {
            atualizarMostradores();
            if (tiques++ % 12 == 0) {
                // a cada minuto reconecta a música: se o app de música reiniciou ou a sessão
                // "travou", o quadro volta a mostrar a música certa sozinho
                if (tiques > 1) reconectarMusica();
                // versão nova: só pergunta com o carro parado e o painel na frente
                if (kmh == 0 && hasWindowFocus()) Atualizador.procurarSeFazTempo(Inicio.this);
                atualizarData();
                if (aplicarLuz()) montar(); // virou dia ou noite: cor de fundo dos quadros
                atualizarClima(false);
                mostrarClima();
            }
            relogio.postDelayed(this, 5000);
        }
    };

    @Override
    protected void onResume() {
        super.onResume();
        telaCheia();
        ligarGps();
        ligarSinal();
        conectarMusica();
        tiques = 0;
        relogio.removeCallbacks(tique);
        relogio.post(tique);
    }

    @Override
    protected void onPause() {
        super.onPause();
        relogio.removeCallbacks(tique);
        try { lm.removeUpdates(this); } catch (Exception ignored) { }
        try { lm.unregisterGnssStatusCallback(satelites); } catch (Exception ignored) { }
        desligarSinal();
        desconectarMusica();
        kmh = 0;
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (!hasFocus) return;
        telaCheia();
        // ao ligar o celular: abre a navegação, se escolhido na engrenagem
        if (!jaAbriuNavegacao) {
            jaAbriuNavegacao = true;
            String nav = cfg.quadro(0);
            if (cfg.abrirNavegacao() && nav != null && !nav.isEmpty())
                relogio.postDelayed(() -> abrirApp(nav), 1500);
        }
    }

    @SuppressWarnings("deprecation")
    private void telaCheia() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
    }

    /** Volta da tela de salvar/abrir arquivo (engrenagem → Copiar as configurações). */
    @Override
    protected void onActivityResult(int pedido, int resultado, Intent dados) {
        super.onActivityResult(pedido, resultado, dados);
        if (resultado != RESULT_OK || dados == null || dados.getData() == null) return;
        android.net.Uri u = dados.getData();
        if (pedido == Engrenagem.SALVAR) {
            try (java.io.OutputStream out = getContentResolver().openOutputStream(u, "wt")) {
                out.write(Backup.exportar(cfg.todas()).getBytes("UTF-8"));
                Toast.makeText(this, "Configurações salvas", Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Toast.makeText(this, "Não deu para salvar", Toast.LENGTH_LONG).show();
            }
        } else if (pedido == Engrenagem.IMPORTAR) {
            try (java.io.InputStream in = getContentResolver().openInputStream(u)) {
                java.io.ByteArrayOutputStream b = new java.io.ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int n;
                while ((n = in.read(buf)) > 0 && b.size() < 64 * 1024) b.write(buf, 0, n);
                cfg.aplicar(Backup.importar(b.toString("UTF-8")));
                aoMudarConfig();
                Toast.makeText(this, "Configurações importadas", Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Toast.makeText(this, "Esse arquivo não é de configurações do Bravo Car",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        calor.desligar();
        super.onDestroy();
    }

    /** "Voltar" na tela de início: só volta da tela do Carro para os quadros; nunca sai do painel. */
    private void voltar() {
        if (telas.getDisplayedChild() != 0) trocarTela(false);
    }

    /** Android 13+ (gesto de voltar): avisa o sistema que o painel cuida do "voltar". */
    private void registrarVoltar() {
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::voltar);
        }
    }

    /** Android 10 a 12 (botão voltar). */
    @SuppressWarnings({"deprecation", "GestureBackNavigation"})
    @Override
    public void onBackPressed() {
        voltar();
    }
}
