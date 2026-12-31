package com.jrocha.teclado;

import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.inputmethod.InputMethodManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class EditorTemaActivity extends BaseTela {
    Tema t;
    FrameLayout previewHolder;

    @Override protected String titulo() { return "Novo tema"; }
    @Override protected boolean recarregarAoVoltar() { return false; }

    IconeView iconeTeclado;
    EditText ponte;
    boolean previaAtiva = false;

    @Override protected View acaoTopo() {
        LinearLayout l = new LinearLayout(this);
        l.setGravity(Gravity.CENTER_VERTICAL);
        iconeTeclado = new IconeView(this, 7, Ui.TXT, false);
        iconeTeclado.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 40)));
        iconeTeclado.setOnClickListener(v -> alternarPrevia());
        TextView ok = new TextView(this);
        ok.setText("✓");
        ok.setTextSize(26);
        ok.setTextColor(Ui.TXT);
        ok.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 4), 0);
        ok.setOnClickListener(v -> {
            if (t != null) sp.edit().putString("tema_id", t.id).apply();
            finish();
        });
        l.addView(iconeTeclado);
        l.addView(ok);
        return l;
    }

    /** Mantem a tela exatamente onde estava (o Android as vezes rola para o topo ao mostrar o teclado). */
    void manterRolagem(final int y) {
        final ScrollView sv = (ScrollView) col.getParent();
        int[] atrasos = {0, 80, 250, 600};
        for (int d : atrasos) {
            sv.postDelayed(new Runnable() {
                @Override public void run() { sv.scrollTo(0, y); }
            }, d);
        }
    }

    void alternarPrevia() {
        if (t == null || ponte == null) return;
        final int yRolagem = ((ScrollView) col.getParent()).getScrollY();
        previaAtiva = !previaAtiva;
        iconeTeclado.setSel(previaAtiva);
        final InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (previaAtiva) {
            sp.edit().putString("tema_previa", t.id).putBoolean("flutuante_previa", true).apply();
            ponte.requestFocus();
            ponte.postDelayed(() -> imm.showSoftInput(ponte, 0), 120);
        } else {
            limparPrevia();
        }
        manterRolagem(yRolagem);
    }

    void limparPrevia() {
        sp.edit().remove("tema_previa").remove("flutuante_previa").apply();
        if (ponte != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(ponte.getWindowToken(), 0);
        }
    }

    @Override protected void onStop() {
        super.onStop();
        if (previaAtiva) {
            previaAtiva = false;
            if (iconeTeclado != null) iconeTeclado.setSel(false);
            limparPrevia();
        }
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        t = Tema.porId(sp, getIntent().getStringExtra("id"));
        if (t == null || t.ePronto()) { t = null; finish(); }
    }

    void alterado(boolean preview) {
        Tema.salvar(sp, t);
        if (preview) atualizarPreview();
    }

    void atualizarPreview() {
        previewHolder.removeAllViews();
        previewHolder.addView(Ui.preview(this, t));
    }

    void grupo(String nome, final Tema.Grupo g) {
        col.addView(Ui.secao(this, nome));
        LinearLayout c = Ui.cartao(this);
        Ui.add(c, Ui.seekItem(this, "Opacidade da tecla", 0, 100, g.alpha * 100 / 255, "%", x -> { g.alpha = x * 255 / 100; alterado(true); }));
        Ui.add(c, Ui.switchItem(this, "Fundo da tecla", null, g.fundo, on -> { g.fundo = on; alterado(true); }));
        Ui.add(c, Ui.corItem(this, "Cor de fundo", g.cor, x -> { g.cor = x; alterado(true); }));
        Ui.add(c, Ui.switchItem(this, "Fazer gradiente", null, g.grad, on -> { g.grad = on; alterado(true); }));
        Ui.add(c, Ui.switchItem(this, "Sombras e brilho", null, g.sombra, on -> { g.sombra = on; alterado(true); }));
        Ui.add(c, Ui.corItem(this, "Cor do texto", g.texto, x -> { g.texto = x; alterado(true); }));
        col.addView(c);
    }

    @Override protected void construir() {
        if (t == null) return;
        ponte = new EditText(this);
        ponte.setBackground(null);
        // fica FORA da rolagem, para a tela nao voltar ao topo quando o teclado de teste aparece
        ViewGroup raizTela = (ViewGroup) ((View) col.getParent()).getParent();
        raizTela.addView(ponte, new LinearLayout.LayoutParams(1, 1));
        previewHolder = new FrameLayout(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, Ui.dp(this, 6), 0, Ui.dp(this, 6));
        col.addView(previewHolder, lp);
        atualizarPreview();

        LinearLayout cn = Ui.cartao(this);
        EditText en = new EditText(this);
        en.setText(t.nome);
        en.setHint("Nome do tema");
        en.setTextColor(Ui.TXT);
        en.setHintTextColor(Ui.SUB);
        en.setSingleLine(true);
        en.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable e) { t.nome = e.toString(); alterado(false); }
        });
        cn.addView(en);
        col.addView(cn);

        col.addView(Ui.secao(this, "Estilo das teclas"));
        LinearLayout ce = Ui.cartao(this);
        Ui.add(ce, Ui.radio(this, new String[]{"Plano", "Neon (brilho)", "Relevo suave", "Pílula 3D"}, t.estilo,
            x -> { t.estilo = x; alterado(true); }));
        col.addView(ce);

        col.addView(Ui.secao(this, "Fundo"));
        LinearLayout cf = Ui.cartao(this);
        Ui.add(cf, Ui.corItem(this, "Cor de fundo", t.bg, x -> { t.bg = x; alterado(true); }));
        Ui.add(cf, Ui.switchItem(this, "Fazer gradiente de fundo", null, t.bgGrad, on -> { t.bgGrad = on; alterado(true); }));
        col.addView(cf);

        grupo("Teclas principais", t.principal);
        grupo("Teclas de função", t.funcao);
        grupo("Tecla Enter", t.enter);
        grupo("Barra de espaço", t.espaco);

        col.addView(Ui.secao(this, "Aparência das teclas"));
        LinearLayout ca = Ui.cartao(this);
        Ui.add(ca, Ui.switchItem(this, "Raio dos cantos personalizado", null, t.raioCustom, on -> { t.raioCustom = on; alterado(true); }));
        Ui.add(ca, Ui.seekItem(this, "Raio dos cantos", 0, 100, t.raio, "%", x -> { t.raio = x; alterado(true); }));
        Ui.add(ca, Ui.switchItem(this, "Contorno da tecla", null, t.contorno, on -> { t.contorno = on; alterado(true); }));
        Ui.add(ca, Ui.corItem(this, "Cor do contorno", t.corContorno, x -> { t.corContorno = x; alterado(true); }));
        Ui.add(ca, Ui.seekItem(this, "Largura do contorno", 1, 6, t.contornoLargura, " dp", x -> { t.contornoLargura = x; alterado(true); }));
        col.addView(ca);

        col.addView(Ui.secao(this, "Barra superior"));
        LinearLayout cb = Ui.cartao(this);
        Ui.add(cb, Ui.corItem(this, "Cor de fundo do painel superior", t.barraCor, x -> { t.barraCor = x; alterado(true); }));
        Ui.add(cb, Ui.seekItem(this, "Opacidade do fundo do painel", 0, 100, t.barraAlpha * 100 / 255, "%",
            x -> { t.barraAlpha = x * 255 / 100; alterado(true); }));
        Ui.add(cb, Ui.corItem(this, "Cor dos ícones e do texto", t.barraTexto, x -> { t.barraTexto = x; alterado(true); }));
        col.addView(cb);
        LinearLayout cl = Ui.cartao(this);
        Ui.add(cl, Ui.corItem(this, "Cor da linha de entrada contínua", t.linhaCor, x -> { t.linhaCor = x; alterado(false); }));
        col.addView(cl);

        col.addView(Ui.secao(this, "Cor de destaque"));
        LinearLayout cd = Ui.cartao(this);
        Ui.add(cd, Ui.corItem(this, "Brilho, contorno ao tocar e alça", t.accent, x -> {
            int velha = t.accent;
            t.accent = x;
            if (t.funcao.texto == velha) t.funcao.texto = x;
            if (t.enter.texto == velha) t.enter.texto = x;
            if (t.linhaCor == velha) t.linhaCor = x;
            alterado(true);
        }));
        col.addView(cd);

    }
}
