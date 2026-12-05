package com.jrocha.teclado;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class SubTelaActivity extends BaseTela {
    String tela = "aparencia";

    @Override protected void onCreate(Bundle b) {
        String t = getIntent().getStringExtra("tela");
        if (t != null) tela = t;
        super.onCreate(b);
    }

    @Override protected String titulo() {
        switch (tela) {
            case "som": return "Som e vibração";
            case "teclas": return "Teclas";
            case "barra": return "Barra superior";
            case "gestos": return "Gestos";
            case "modo": return "Modo do aplicativo";
            case "backup": return "Backup e restauração";
            case "fonte": return "Fontes e estilo do texto";
            case "flutuante": return "Teclado flutuante";
            default: return "Aparência";
        }
    }

    void escolher(int req) {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        startActivityForResult(i, req);
    }

    @Override protected void construir() {
        LinearLayout c = Ui.cartao(this);
        switch (tela) {
            case "som": {
                String[] vals = {"sistema", "nenhum", "custom"};
                String atual = sp.getString("som", "sistema");
                int idx = 0;
                for (int i = 0; i < vals.length; i++) if (vals[i].equals(atual)) idx = i;
                Ui.add(c, Ui.radio(this, new String[]{"Som do sistema", "Sem som", "Personalizado (arquivo)"}, idx,
                    x -> sp.edit().putString("som", vals[x]).apply()));
                Ui.add(c, Ui.item(this, "Escolher arquivo de som", ".ogg, .wav ou .mp3", v -> escolher(2)));
                Ui.add(c, Ui.seekItem(this, "Volume", 0, 100, sp.getInt("vol", 70), "%",
                    x -> sp.edit().putInt("vol", x).apply()));
                Ui.add(c, Ui.switchItem(this, "Vibração ao tocar", null, sp.getBoolean("vibrar", true),
                    on -> sp.edit().putBoolean("vibrar", on).apply()));
                break;
            }
            case "barra": {
                Ui.add(c, Ui.switchItem(this, "Mostrar sugestões de palavras", "Usa o corretor ortográfico do Android",
                    sp.getBoolean("sug_palavras", true), on -> sp.edit().putBoolean("sug_palavras", on).apply()));
                Ui.add(c, Ui.switchItem(this, "Sugestões de emoji", "Ao digitar uma palavra como \"amor\" ou \"fogo\", sugere o emoji",
                    sp.getBoolean("sug_emoji", true), on -> sp.edit().putBoolean("sug_emoji", on).apply()));
                Ui.add(c, Ui.switchItem(this, "Sugerir um e-mail", "Completa domínios como @gmail.com em campos de e-mail",
                    sp.getBoolean("sug_email", true), on -> sp.edit().putBoolean("sug_email", on).apply()));
                Ui.add(c, Ui.switchItem(this, "Corretor ortográfico", "Corrige a palavra ao digitar espaço ou pontuação; toque em ⌫ logo depois para desfazer",
                    sp.getBoolean("corretor", true), on -> sp.edit().putBoolean("corretor", on).apply()));
                Ui.add(c, Ui.switchItem(this, "Aprender palavras que eu digito", "Guarda nomes e palavras novas para sugerir e não corrigir",
                    sp.getBoolean("aprender", true), on -> sp.edit().putBoolean("aprender", on).apply()));
                Ui.add(c, Ui.item(this, "Esquecer palavras aprendidas", null, v -> {
                    sp.edit().remove("aprendidas").apply();
                    android.widget.Toast.makeText(this, "Palavras aprendidas apagadas", android.widget.Toast.LENGTH_SHORT).show();
                }));
                break;
            }
            case "backup": {
                Ui.add(c, Ui.item(this, "Backup", "Salvar as suas configurações atuais", v -> criarBackup()));
                IconeView icCompartilhar = new IconeView(this, 11, Ui.ACC, false);
                Ui.add(c, Ui.itemAcao(this, "Compartilhar um backup",
                    "Criar e compartilhar um backup em uma única etapa. O backup não será salvo localmente.",
                    icCompartilhar, v -> compartilharBackup()));
                Ui.add(c, Ui.item(this, "Restaurar backup", "Desfazer para uma configuração anterior", v -> escolher(4)));
                col.addView(c);
                c = Ui.cartao(this);
                Ui.add(c, Ui.item(this, "Início rápido", "Reiniciar o processo de configuração inicial", v -> inicioRapido()));
                Ui.add(c, Ui.item(this, "Restaurar padrões", "Remover personalizações e começar do zero", v -> confirmarPadroes()));
                break;
            }
            case "modo": {
                Ui.add(c, Ui.radio(this, new String[]{"Usar do sistema", "Claro", "Escuro"}, sp.getInt("modo_app", 0), x -> {
                    sp.edit().putInt("modo_app", x).apply();
                    getWindow().getDecorView().post(() -> recreate());
                }));
                break;
            }
            case "gestos": {
                Ui.add(c, Ui.switchItem(this, "Ativar digitação deslizante", "Deslize o dedo pelas letras para formar palavras (dicionário básico em português)",
                    sp.getBoolean("deslizar", true), on -> sp.edit().putBoolean("deslizar", on).apply()));
                break;
            }
            case "teclas": {
                Ui.add(c, Ui.switchItem(this, "Controle do cursor", "Pressione a barra de espaço e arraste para mover o cursor",
                    sp.getBoolean("cursor", true), on -> sp.edit().putBoolean("cursor", on).apply()));
                Ui.add(c, Ui.switchItem(this, "Linha numérica adicional", "Números 1-0 acima das letras",
                    sp.getBoolean("linhanum", true), on -> sp.edit().putBoolean("linhanum", on).apply()));
                Ui.add(c, Ui.switchItem(this, "Popup ao pressionar uma tecla", "Mostra a letra ampliada; segurando, abre as opções (acentos e símbolos) para escolher",
                    sp.getBoolean("popup", true), on -> sp.edit().putBoolean("popup", on).apply()));
                Ui.add(c, Ui.switchItem(this, "Caracteres especiais — @, #, %", "Símbolos pequenos nos cantos das teclas",
                    sp.getBoolean("especiais", true), on -> sp.edit().putBoolean("especiais", on).apply()));
                Ui.add(c, Ui.switchItem(this, "Ajuste automático", "A barra de sugestões aparece sozinha quando você digita",
                    sp.getBoolean("autosug", true), on -> sp.edit().putBoolean("autosug", on).apply()));
                break;
            }
            case "fonte": {
                Ui.add(c, Ui.radio(this, new String[]{"Padrão", "Negrito", "Itálico", "Serifada", "Mono", "Cursiva",
                    "Personalizada (arquivo)"}, sp.getInt("fonte", 0), x -> sp.edit().putInt("fonte", x).apply()));
                Ui.add(c, Ui.item(this, "Escolher arquivo de fonte", ".ttf ou .otf", v -> escolher(1)));
                col.addView(c);
                col.addView(Ui.secao(this, "Estilo do texto digitado"));
                c = Ui.cartao(this);
                Ui.add(c, Ui.radio(this, TecladoService.ESTILOS, sp.getInt("estilo", 0),
                    x -> sp.edit().putInt("estilo", x).apply()));
                break;
            }
            case "flutuante": {
                Ui.add(c, Ui.switchItem(this, "Teclado flutuante", "Arraste tocando nas margens de cima ou de baixo; os cantos de redimensionar aparecem ao tocar",
                    sp.getBoolean("flutuante", false), on -> sp.edit().putBoolean("flutuante", on).apply()));
                Ui.add(c, Ui.item(this, "Resetar tamanho e posição", null, v -> {
                    sp.edit().remove("fw").remove("fesc").remove("fx").remove("fy").apply();
                    Toast.makeText(this, "Resetado", Toast.LENGTH_SHORT).show();
                }));
                break;
            }
            default: {
                Ui.add(c, Ui.seekItem(this, "Largura das teclas", 60, 100, sp.getInt("larg_teclas", 100), "%",
                    x -> sp.edit().putInt("larg_teclas", x).apply()));
                Ui.add(c, Ui.seekItem(this, "Altura das teclas", 36, 64, sp.getInt("altura", 48), " dp",
                    x -> sp.edit().putInt("altura", x).apply()));
                Ui.add(c, Ui.seekItem(this, "Espaço entre as teclas", 1, 6, sp.getInt("espac", 2), " dp",
                    x -> sp.edit().putInt("espac", x).apply()));
                Ui.add(c, Ui.seekItem(this, "Margem inferior", 0, 40, sp.getInt("margem", 6), " dp",
                    x -> sp.edit().putInt("margem", x).apply()));
                Ui.add(c, Ui.switchItem(this, "Animação ao tocar", "A tecla encolhe um pouco ao ser tocada",
                    sp.getBoolean("efeitos", true), on -> sp.edit().putBoolean("efeitos", on).apply()));
            }
        }
        col.addView(c);
    }

    android.app.AlertDialog.Builder dialogo() {
        return new android.app.AlertDialog.Builder(this, Ui.escuro ? android.R.style.Theme_DeviceDefault_Dialog_Alert
            : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert);
    }

    void compartilharBackup() {
        try {
            File f = Backup.exportarParaCache(this);
            Uri uri = Uri.parse("content://" + BackupProvider.AUTORIDADE + "/" + Uri.encode(f.getName()));
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("application/json");
            i.putExtra(Intent.EXTRA_STREAM, uri);
            i.putExtra(Intent.EXTRA_SUBJECT, f.getName());
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(i, "Compartilhar backup"));
        } catch (Exception e) {
            Toast.makeText(this, "Não foi possível criar o backup para compartilhar", Toast.LENGTH_LONG).show();
        }
    }

    void inicioRapido() {
        sp.edit().putBoolean("inicio_passo2", true).apply();
        Toast.makeText(this, "Passo 1: ative o JR Teclado. Depois escolha-o na janela que vai abrir.", Toast.LENGTH_LONG).show();
        startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
    }

    @Override protected void onResume() {
        super.onResume();
        if (tela.equals("backup") && sp.getBoolean("inicio_passo2", false)) {
            sp.edit().putBoolean("inicio_passo2", false).apply();
            getWindow().getDecorView().postDelayed(new Runnable() {
                @Override public void run() {
                    ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE)).showInputMethodPicker();
                }
            }, 400);
        }
    }

    void confirmarPadroes() {
        new android.app.AlertDialog.Builder(this, Ui.escuro ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
            .setTitle("Restaurar padrões?")
            .setMessage("Isto apaga os temas criados, os textos salvos, as palavras aprendidas, a fonte e o som personalizados e todos os ajustes. Faça um backup antes se quiser guardar tudo.")
            .setPositiveButton("Restaurar padrões", (d, w) -> {
                Backup.restaurarPadroes(this);
                if (TecladoService.instancia != null) TecladoService.instancia.recarregarTudo();
                Toast.makeText(this, "Configurações restauradas para o padrão", Toast.LENGTH_LONG).show();
                recreate();
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    void criarBackup() {
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("application/json");
        i.putExtra(Intent.EXTRA_TITLE, Backup.nomeSugerido());
        startActivityForResult(i, 3);
    }

    void gravarBackup(Uri uri) {
        try {
            String json = Backup.exportar(this);
            OutputStream out = getContentResolver().openOutputStream(uri, "wt");
            try { out.write(json.getBytes("UTF-8")); } finally { out.close(); }
            Toast.makeText(this, "Backup salvo", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Não foi possível salvar o backup", Toast.LENGTH_LONG).show();
        }
    }

    void confirmarRestauracao(Uri uri) {
        String lido = null;
        try {
            InputStream in = getContentResolver().openInputStream(uri);
            try {
                ByteArrayOutputStream bo = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                long total = 0;
                while ((n = in.read(buf)) > 0) {
                    bo.write(buf, 0, n);
                    total += n;
                    if (total > 40L * 1024 * 1024) throw new Exception("arquivo grande demais");
                }
                lido = bo.toString("UTF-8");
            } finally {
                in.close();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Não foi possível ler o arquivo", Toast.LENGTH_LONG).show();
            return;
        }
        final String dados = lido;
        new android.app.AlertDialog.Builder(this, Ui.escuro ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
            .setTitle("Restaurar backup?")
            .setMessage("Isto substitui as configurações atuais: temas, textos salvos, palavras aprendidas e ajustes.")
            .setPositiveButton("Restaurar", (d, w) -> {
                try {
                    String resumo = Backup.importar(this, dados);
                    if (TecladoService.instancia != null) TecladoService.instancia.recarregarTudo();
                    Toast.makeText(this, "Restaurado: " + resumo, Toast.LENGTH_LONG).show();
                    recreate();
                } catch (Exception e) {
                    String m = e.getMessage();
                    Toast.makeText(this, (m != null && m.startsWith("Este arquivo")) ? m : "Backup inválido ou corrompido",
                        Toast.LENGTH_LONG).show();
                }
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (res != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (req == 3) { gravarBackup(uri); return; }
        if (req == 4) { confirmarRestauracao(uri); return; }
        String nome = (req == 1) ? "fonte_custom" : "som_custom";
        try (InputStream in = getContentResolver().openInputStream(uri);
             FileOutputStream out = new FileOutputStream(new File(getFilesDir(), nome))) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        } catch (Exception e) {
            Toast.makeText(this, "Erro ao copiar o arquivo", Toast.LENGTH_LONG).show();
            return;
        }
        if (req == 1) sp.edit().putInt("fonte", 6).apply();
        else sp.edit().putString("som", "custom").apply();
        Toast.makeText(this, "Arquivo aplicado", Toast.LENGTH_SHORT).show();
    }
}
