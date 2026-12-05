package com.jrocha.teclado;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

/** Backup e restauracao das configuracoes do JR Teclado (um unico arquivo .json). */
public class Backup {
    static final String[] ARQUIVOS = {"fonte_custom", "som_custom"};
    static final long MAX_ARQUIVO = 8L * 1024 * 1024;

    static boolean ignorada(String chave) {
        // chaves temporarias da previa do editor de temas
        return chave.equals("tema_previa") || chave.equals("flutuante_previa") || chave.equals("inicio_passo2");
    }

    public static String nomeSugerido() {
        return "JRTeclado-backup-" + new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(new Date()) + ".json";
    }

    public static String exportar(Context c) throws Exception {
        SharedPreferences sp = c.getSharedPreferences("jrteclado", Context.MODE_PRIVATE);
        JSONObject raiz = new JSONObject();
        raiz.put("app", "JRTeclado");
        raiz.put("versao", 1);
        raiz.put("data", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date()));
        JSONObject prefs = new JSONObject();
        for (Map.Entry<String, ?> e : sp.getAll().entrySet()) {
            if (ignorada(e.getKey())) continue;
            Object v = e.getValue();
            JSONObject o = new JSONObject();
            if (v instanceof Boolean) { o.put("t", "b"); o.put("v", ((Boolean) v).booleanValue()); }
            else if (v instanceof Integer) { o.put("t", "i"); o.put("v", ((Integer) v).intValue()); }
            else if (v instanceof Long) { o.put("t", "l"); o.put("v", ((Long) v).longValue()); }
            else if (v instanceof Float) { o.put("t", "f"); o.put("v", (double) ((Float) v).floatValue()); }
            else if (v instanceof String) { o.put("t", "s"); o.put("v", (String) v); }
            else continue;
            prefs.put(e.getKey(), o);
        }
        raiz.put("prefs", prefs);
        JSONObject arqs = new JSONObject();
        for (String nome : ARQUIVOS) {
            File f = new File(c.getFilesDir(), nome);
            if (f.exists() && f.length() > 0 && f.length() <= MAX_ARQUIVO)
                arqs.put(nome, Base64.encodeToString(ler(f), Base64.NO_WRAP));
        }
        raiz.put("arquivos", arqs);
        return raiz.toString(2);
    }

    /** Cria o backup numa pasta temporaria (cache) para ser compartilhado; nao fica salvo no aparelho de forma permanente. */
    public static File exportarParaCache(Context c) throws Exception {
        File pasta = new File(c.getCacheDir(), "backup");
        if (!pasta.exists()) pasta.mkdirs();
        File[] antigos = pasta.listFiles();
        if (antigos != null) for (File a : antigos) a.delete();
        File f = new File(pasta, nomeSugerido());
        FileOutputStream out = new FileOutputStream(f);
        try { out.write(exportar(c).getBytes("UTF-8")); } finally { out.close(); }
        return f;
    }

    /** Remove todas as personalizacoes e volta ao estado de fabrica do teclado. */
    public static void restaurarPadroes(Context c) {
        c.getSharedPreferences("jrteclado", Context.MODE_PRIVATE).edit().clear().commit();
        for (String nome : ARQUIVOS) new File(c.getFilesDir(), nome).delete();
    }

    /** Aplica o backup. Retorna um resumo; lanca excecao (sem alterar nada) se o arquivo for invalido. */
    public static String importar(Context c, String json) throws Exception {
        JSONObject raiz = new JSONObject(json);
        if (!"JRTeclado".equals(raiz.optString("app")))
            throw new Exception("Este arquivo não é um backup do JR Teclado.");
        JSONObject prefs = raiz.getJSONObject("prefs");
        SharedPreferences sp = c.getSharedPreferences("jrteclado", Context.MODE_PRIVATE);
        SharedPreferences.Editor ed = sp.edit();
        ed.clear();
        int n = 0;
        Iterator<String> it = prefs.keys();
        while (it.hasNext()) {
            String k = it.next();
            if (ignorada(k)) continue;
            JSONObject o = prefs.getJSONObject(k);
            String t = o.getString("t");
            if (t.equals("b")) ed.putBoolean(k, o.getBoolean("v"));
            else if (t.equals("i")) ed.putInt(k, o.getInt("v"));
            else if (t.equals("l")) ed.putLong(k, o.getLong("v"));
            else if (t.equals("f")) ed.putFloat(k, (float) o.getDouble("v"));
            else if (t.equals("s")) ed.putString(k, o.getString("v"));
            else continue;
            n++;
        }
        // decodifica os arquivos antes de gravar qualquer coisa
        JSONObject arqs = raiz.optJSONObject("arquivos");
        byte[][] dados = new byte[ARQUIVOS.length][];
        int na = 0;
        for (int i = 0; i < ARQUIVOS.length; i++) {
            if (arqs != null && arqs.has(ARQUIVOS[i])) {
                dados[i] = Base64.decode(arqs.getString(ARQUIVOS[i]), Base64.DEFAULT);
                na++;
            }
        }
        ed.commit();
        for (int i = 0; i < ARQUIVOS.length; i++) {
            if (dados[i] == null) continue;
            FileOutputStream out = new FileOutputStream(new File(c.getFilesDir(), ARQUIVOS[i]));
            try { out.write(dados[i]); } finally { out.close(); }
        }
        return n + " configurações" + (na > 0 ? " e " + na + " arquivo(s)" : "");
    }

    static byte[] ler(File f) throws Exception {
        FileInputStream in = new FileInputStream(f);
        try {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
            return bo.toByteArray();
        } finally {
            in.close();
        }
    }
}
