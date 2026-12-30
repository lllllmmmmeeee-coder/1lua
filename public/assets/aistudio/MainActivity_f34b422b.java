package cn.rjtool.mobile;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Base64;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Space;
import android.widget.TextView;
import android.widget.Toast;
import cn.rjtool.mobile.MainActivity;
import com.chaquo.python.PyObject;
import com.chaquo.python.Python;
import com.chaquo.python.internal.Common;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONException;
import org.json.JSONObject;
import p000r.fury;
import p000r.kevo;
import p000r.nxar;
import p000r.orpv;
import p000r.pluq;
import p000r.pyxe;
import p000r.qazu;
import p000r.revo;
import p000r.vexi;
import unluac.decompile.expression.Expression;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class MainActivity extends Activity {
    public static volatile MainActivity vorn;
    public TextView brum;
    public TextView cevo;
    public Button duke;
    public TextView fexu;
    public LinearLayout fury;
    public Button gavn;
    public volatile PyObject gora;
    public TextView hirq;
    public TextView lyta;
    public long mxel;
    public long myra;
    public long noqi;
    public Button nxar;
    public boolean nyxo;
    public volatile boolean pluq;
    public ProgressBar qafo;
    public int sylk;
    public boolean twiz;
    public int tyqa;
    public volatile boolean vexi;
    public TextView zirk;
    public static final File wexi = new File("/storage/emulated/0/RJTOOL");
    public static final String[] xaru = {"PAK_ORIGINAL", "PAK_UNPACK", "LUA_ORIGINAL", "LUA_UNPACK", "EDITTED", "RESULT_PAK"};
    public static final int yqel = Color.rgb(22, 25, 29);
    public static final int zova = Color.rgb(104, 112, 120);
    public static final int aqir = Color.rgb(244, 246, 247);
    public static final int bexu = Color.rgb(221, 226, 229);
    public static final int cylo = Color.rgb(11, 122, 104);
    public static final int deva = Color.rgb(226, 242, 238);
    public static final int ezur = Color.rgb(179, 38, 30);
    public final ExecutorService qvax = Executors.newSingleThreadExecutor();
    public final ExecutorService zemu = Executors.newSingleThreadExecutor();
    public final ArrayList krif = new ArrayList();
    public int uvex = 1;
    public final Handler juxa = new Handler(Looper.getMainLooper());
    public final orpv kevo = new orpv(this, 0);
    public final orpv lumz = new orpv(this, 1);
    public volatile int orpv = 1;
    public volatile int pyxe = 1;
    public volatile int qazu = 1;
    public volatile int revo = 1;

    public static void duke() throws IOException {
        File file = wexi;
        if ((!file.isDirectory() && !file.mkdirs()) || !file.canRead() || !file.canWrite()) {
            throw new IOException("无法访问固定目录: " + file.getAbsolutePath());
        }
        File fileMyvo = myvo("LUA_EDIT");
        File fileMyvo2 = myvo("EDITTED");
        if (fileMyvo.isDirectory() && !fileMyvo2.exists()) {
            fileMyvo.renameTo(fileMyvo2);
        }
        for (String str : xaru) {
            File fileMyvo3 = myvo(str);
            if (!fileMyvo3.isDirectory() && !fileMyvo3.mkdirs()) {
                throw new IOException("无法创建目录: " + fileMyvo3.getAbsolutePath());
            }
        }
    }

    public static boolean hirq(byte[] bArr) {
        try {
            byte[] bArrDigest = MessageDigest.getInstance("SHA-256").digest(bArr);
            int length = bArrDigest.length;
            byte[] bArr2 = new byte[length];
            for (int i = 0; i < length; i++) {
                int i2 = i * 2;
                bArr2[i] = (byte) Integer.parseInt("402E1D96855D6362DADCE825A12F7E39EF4077FCA392B6D6F8CB40839BCB0FF2".substring(i2, i2 + 2), 16);
            }
            return MessageDigest.isEqual(bArrDigest, bArr2);
        } catch (Throwable unused) {
            return false;
        }
    }

    public static File myvo(String str) {
        return new File(wexi, str);
    }

    public static JSONObject qafo(PyObject pyObject, String str, StringBuilder sb, Object... objArr) throws Exception {
        JSONObject jSONObject = new JSONObject(pyObject.callAttr(str, objArr).toString());
        String strOptString = jSONObject.optString("log");
        if (!TextUtils.isEmpty(strOptString)) {
            if (sb.length() > 0) {
                sb.append("\n");
            }
            sb.append(strOptString);
        }
        if (jSONObject.optBoolean("ok")) {
            return jSONObject;
        }
        String strOptString2 = jSONObject.optString("message", "处理失败");
        String strOptString3 = jSONObject.optString("trace");
        if (!TextUtils.isEmpty(strOptString3)) {
            strOptString2 = strOptString2 + "\n" + strOptString3;
        }
        throw new Exception(strOptString2);
    }

    public static void reportLuaCompileProgress(String str, String str2, int i) {
        MainActivity mainActivity = vorn;
        if (mainActivity != null) {
            mainActivity.uvex(str, str2, i);
        }
    }

    public static void reportPakProgress(final String str, final int i, final int i2) {
        final MainActivity mainActivity = vorn;
        if (mainActivity != null) {
            long jNanoTime = System.nanoTime();
            if (i >= i2 || jNanoTime - mainActivity.myra >= 50000000) {
                mainActivity.myra = jNanoTime;
                final int iMax = Math.max(1, mainActivity.orpv);
                final int iMax2 = Math.max(1, mainActivity.pyxe);
                mainActivity.runOnUiThread(new Runnable() { // from class: r.mxel
                    @Override // java.lang.Runnable
                    public final void run() {
                        MainActivity mainActivity2 = this.qvax;
                        if (mainActivity2.nyxo) {
                            ProgressBar progressBar = mainActivity2.qafo;
                            int i3 = i2;
                            progressBar.setIndeterminate(i3 <= 0);
                            int i4 = i;
                            if (i3 > 0) {
                                mainActivity2.qafo.setMax(i3);
                                mainActivity2.qafo.setProgress(i4);
                            }
                            String str2 = mainActivity2.jexa("正在解包", "Unpacking") + " " + iMax + "/" + iMax2 + "\n" + mainActivity2.jexa("当前文件", "Current file") + " " + i4 + "/" + i3;
                            String str3 = str;
                            if (!TextUtils.isEmpty(str3)) {
                                str2 = str2 + "\n" + str3;
                            }
                            mainActivity2.hylq(str2 + "\n" + mainActivity2.jexa("已用时: ", "Elapsed: ") + mainActivity2.cevo() + mainActivity2.jexa(" 秒", " s"), MainActivity.zova);
                        }
                    }
                });
            }
        }
    }

    public static String wexi(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
        while (true) {
            try {
                String line = bufferedReader.readLine();
                if (line == null) {
                    bufferedReader.close();
                    return sb.toString();
                }
                sb.append(line);
            } catch (Throwable th) {
                try {
                    bufferedReader.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        }
    }

    public static String xaru(Exception exc) {
        Throwable cause = exc;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        String message = cause.getMessage();
        return TextUtils.isEmpty(message) ? cause.getClass().getSimpleName() : message;
    }

    public final void aqir() {
        if (!this.pluq) {
            zova(jexa("授权服务器未允许进入", "The authorization server denied access"));
            return;
        }
        this.sylk = 0;
        this.uvex = 2;
        this.juxa.removeCallbacks(this.kevo);
        this.hirq = null;
        this.duke.setVisibility(0);
        this.fury.removeAllViews();
        String strMxel = mxel();
        int i = yqel;
        TextView textViewIvor = ivor(strMxel, 20, i, 1);
        this.hirq = textViewIvor;
        textViewIvor.setPadding(0, 0, 0, lyta(3));
        this.fury.addView(this.hirq);
        String str = Build.MODEL + " · Android " + Build.VERSION.RELEASE;
        int i2 = zova;
        TextView textViewIvor2 = ivor(str, 11, i2, 0);
        textViewIvor2.setPadding(0, 0, 0, lyta(20));
        this.fury.addView(textViewIvor2);
        this.juxa.post(this.kevo);
        LinearLayout linearLayoutZirk = zirk();
        linearLayoutZirk.addView(ivor(jexa("固定工作目录", "Fixed workspace"), 14, i, 1));
        TextView textViewKuzi = kuzi(wexi.getAbsolutePath());
        textViewKuzi.setTextIsSelectable(true);
        linearLayoutZirk.addView(textViewKuzi);
        boolean zJuxa = juxa();
        TextView textViewIvor3 = ivor(zJuxa ? jexa("已获得文件访问权限", "Storage access granted") : jexa("需要授予文件访问权限", "Storage access required"), 12, zJuxa ? cylo : ezur, 1);
        textViewIvor3.setPadding(0, lyta(10), 0, 0);
        linearLayoutZirk.addView(textViewIvor3);
        if (!zJuxa) {
            Button buttonFaro = faro(jexa("授予权限", "Grant access"));
            buttonFaro.setOnClickListener(new vexi(this, 1));
            linearLayoutZirk.addView(buttonFaro, fury(12, 0));
        }
        this.fury.addView(linearLayoutZirk, fury(0, 16));
        GridLayout gridLayout = new GridLayout(this);
        gridLayout.setColumnCount(getResources().getConfiguration().smallestScreenWidthDp >= 600 ? 2 : 1);
        gridLayout.setUseDefaultMargins(false);
        this.fury.addView(gridLayout, new LinearLayout.LayoutParams(-1, -2));
        TextView textViewIvor4 = ivor(jexa("工具", "TOOLS"), 12, i2, 1);
        textViewIvor4.setPadding(0, 0, 0, lyta(10));
        this.fury.addView(textViewIvor4);
        qvax(gridLayout, 1, "↓");
        qvax(gridLayout, 2, "↑");
        qvax(gridLayout, 3, "{ }");
        qvax(gridLayout, 4, "</>");
        twiz();
    }

    public final void bexu() {
        String strJexa;
        this.uvex = 4;
        this.fury.removeAllViews();
        String str = "‹  " + jexa("返回", "Back");
        int i = cylo;
        TextView textViewIvor = ivor(str, 14, i, 1);
        textViewIvor.setGravity(16);
        textViewIvor.setPadding(lyta(2), 0, lyta(12), 0);
        textViewIvor.setClickable(true);
        textViewIvor.setOnClickListener(new vexi(this, 4));
        this.fury.addView(textViewIvor, new LinearLayout.LayoutParams(-2, lyta(40)));
        zemu(sylk(this.sylk), revo(this.sylk));
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        this.fury.addView(linearLayout, fury(0, 16));
        this.brum = kuzi(kevo());
        String str2 = qazu(this.sylk) + " · " + revo.qvax(this.sylk);
        TextView textView = this.brum;
        vexi vexiVar = new vexi(this, 5);
        LinearLayout linearLayoutZirk = zirk();
        linearLayoutZirk.setPadding(lyta(16), lyta(14), lyta(12), lyta(14));
        linearLayoutZirk.setOrientation(0);
        linearLayoutZirk.setGravity(16);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        int i2 = yqel;
        linearLayout2.addView(ivor(str2, 14, i2, 1));
        linearLayout2.addView(textView);
        linearLayoutZirk.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        Button buttonFaro = faro(jexa("选择", "Choose"));
        buttonFaro.setOnClickListener(vexiVar);
        linearLayoutZirk.addView(buttonFaro, new LinearLayout.LayoutParams(lyta(76), lyta(40)));
        linearLayout.addView(linearLayoutZirk);
        int i3 = this.sylk;
        boolean z = false;
        if (i3 != 1) {
            if (i3 == 2) {
                z = true;
            } else if (i3 != 3 && i3 != 4) {
                throw null;
            }
        }
        if (z) {
            View space = new Space(this);
            space.setLayoutParams(new LinearLayout.LayoutParams(1, lyta(10)));
            linearLayout.addView(space);
            this.lyta = kuzi(myvo("EDITTED").getAbsolutePath());
            linearLayout.addView(gavn(jexa("固定编辑目录", "Fixed edit directory"), this.lyta));
        } else {
            this.lyta = null;
        }
        View space2 = new Space(this);
        space2.setLayoutParams(new LinearLayout.LayoutParams(1, lyta(10)));
        linearLayout.addView(space2);
        this.cevo = kuzi(myvo(revo.zemu(this.sylk)).getAbsolutePath());
        linearLayout.addView(gavn(jexa("固定输出目录", "Fixed output directory"), this.cevo));
        if (this.sylk == 1) {
            LinearLayout linearLayoutZirk2 = zirk();
            SharedPreferences sharedPreferences = getSharedPreferences("rjtool_preferences", 0);
            CheckBox checkBox = new CheckBox(this);
            checkBox.setText(jexa("仅解密 .lua 后缀文件", "Decrypt .lua files only"));
            checkBox.setTextSize(14.0f);
            checkBox.setTextColor(i2);
            checkBox.setButtonTintList(ColorStateList.valueOf(i));
            checkBox.setChecked(sharedPreferences.getBoolean("pak_lua_only", false));
            checkBox.setOnCheckedChangeListener(new nxar(0, sharedPreferences));
            linearLayoutZirk2.addView(checkBox, new LinearLayout.LayoutParams(-1, -2));
            CheckBox checkBox2 = new CheckBox(this);
            checkBox2.setText(jexa("同时反编译 Lua 并覆盖原字节码", "Also decompile Lua and replace the original bytecode"));
            checkBox2.setTextSize(14.0f);
            checkBox2.setTextColor(i2);
            checkBox2.setButtonTintList(ColorStateList.valueOf(i));
            checkBox2.setChecked(sharedPreferences.getBoolean("pak_decompile_lua", false));
            checkBox2.setOnCheckedChangeListener(new nxar(1, sharedPreferences));
            linearLayoutZirk2.addView(checkBox2, new LinearLayout.LayoutParams(-1, -2));
            this.fury.addView(linearLayoutZirk2, fury(10, 12));
        }
        int i4 = this.sylk;
        int i5 = zova;
        if (i4 == 2) {
            LinearLayout linearLayoutZirk3 = zirk();
            final SharedPreferences sharedPreferences2 = getSharedPreferences("rjtool_preferences", 0);
            final CheckBox checkBox3 = new CheckBox(this);
            checkBox3.setText(jexa("启用自定义重新包装 PAK", "Enable custom PAK repacking"));
            checkBox3.setTextSize(14.0f);
            checkBox3.setTextColor(i2);
            checkBox3.setButtonTintList(ColorStateList.valueOf(i));
            checkBox3.setChecked(sharedPreferences2.getBoolean("pak_custom_index", false));
            linearLayoutZirk3.addView(checkBox3, new LinearLayout.LayoutParams(-1, -2));
            final RadioGroup radioGroup = new RadioGroup(this);
            radioGroup.setOrientation(1);
            final RadioButton radioButton = new RadioButton(this);
            radioButton.setId(View.generateViewId());
            radioButton.setText(jexa("1. 按 index.csv 自动匹配路径", "1. Match paths using index.csv"));
            radioButton.setTextSize(13.0f);
            radioButton.setTextColor(i2);
            radioButton.setButtonTintList(ColorStateList.valueOf(i));
            radioGroup.addView(radioButton, new RadioGroup.LayoutParams(-1, -2));
            final RadioButton radioButton2 = new RadioButton(this);
            radioButton2.setId(View.generateViewId());
            radioButton2.setText(jexa("2. 按 EDITTED 目录生成", "2. Use the EDITTED directory structure"));
            radioButton2.setTextSize(13.0f);
            radioButton2.setTextColor(i2);
            radioButton2.setButtonTintList(ColorStateList.valueOf(i));
            radioGroup.addView(radioButton2, new RadioGroup.LayoutParams(-1, -2));
            linearLayoutZirk3.addView(radioGroup, fury(4, 0));
            final TextView textViewIvor2 = ivor(myvo("index.csv").getAbsolutePath(), 12, i5, 0);
            textViewIvor2.setTextIsSelectable(true);
            linearLayoutZirk3.addView(textViewIvor2, fury(4, 0));
            if ("edited".equals(sharedPreferences2.getString("pak_custom_mode", "index"))) {
                radioButton2.setChecked(true);
            } else {
                radioButton.setChecked(true);
            }
            boolean zIsChecked = checkBox3.isChecked();
            radioButton.setEnabled(zIsChecked);
            radioButton2.setEnabled(zIsChecked);
            radioGroup.setAlpha(zIsChecked ? 1.0f : 0.45f);
            textViewIvor2.setVisibility((zIsChecked && radioButton.isChecked()) ? 0 : 8);
            radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() { // from class: r.qafo
                @Override // android.widget.RadioGroup.OnCheckedChangeListener
                public final void onCheckedChanged(RadioGroup radioGroup2, int i6) {
                    RadioButton radioButton3 = radioButton2;
                    SharedPreferences sharedPreferences3 = sharedPreferences2;
                    TextView textView2 = textViewIvor2;
                    CheckBox checkBox4 = checkBox3;
                    RadioButton radioButton4 = radioButton;
                    MainActivity mainActivity = MainActivity.vorn;
                    sharedPreferences3.edit().putString("pak_custom_mode", i6 == radioButton3.getId() ? "edited" : "index").apply();
                    textView2.setVisibility((checkBox4.isChecked() && i6 == radioButton4.getId()) ? 0 : 8);
                }
            });
            checkBox3.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: r.zirk
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public final void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
                    SharedPreferences sharedPreferences3 = sharedPreferences2;
                    RadioButton radioButton3 = radioButton;
                    RadioButton radioButton4 = radioButton2;
                    RadioGroup radioGroup2 = radioGroup;
                    TextView textView2 = textViewIvor2;
                    MainActivity mainActivity = MainActivity.vorn;
                    sharedPreferences3.edit().putBoolean("pak_custom_index", z2).apply();
                    radioButton3.setEnabled(z2);
                    radioButton4.setEnabled(z2);
                    radioGroup2.setAlpha(z2 ? 1.0f : 0.45f);
                    textView2.setVisibility((z2 && radioButton3.isChecked()) ? 0 : 8);
                }
            });
            this.fury.addView(linearLayoutZirk3, fury(10, 12));
        }
        if (this.sylk == 4) {
            LinearLayout linearLayoutZirk4 = zirk();
            linearLayoutZirk4.addView(ivor(jexa("编译设置", "Compile settings"), 14, i2, 1));
            linearLayoutZirk4.addView(ivor(jexa("选择预设，也可以单独调整。", "Choose a preset or adjust each item."), 12, i5, 0), fury(6, 4));
            LinearLayout linearLayout3 = new LinearLayout(this);
            linearLayout3.setOrientation(0);
            linearLayout3.setWeightSum(3.0f);
            nyxo(linearLayout3, jexa("普通", "Normal"), 0);
            nyxo(linearLayout3, jexa("加强", "Enhanced"), 1);
            nyxo(linearLayout3, jexa("最强", "Maximum"), 2);
            linearLayoutZirk4.addView(linearLayout3, fury(4, 12));
            pluq(linearLayoutZirk4, jexa("代码保护", "Code protection"), "lua_first_layer_strength", 60);
            pluq(linearLayoutZirk4, jexa("文本保护", "Text protection"), "lua_string_strength", 60);
            pluq(linearLayoutZirk4, jexa("文件填充", "File padding"), "lua_decoy_padding", 0);
            vexi(linearLayoutZirk4, jexa("深度保护", "Extra protection"), "lua_payload_protection", false);
            vexi(linearLayoutZirk4, jexa("加入干扰", "Add decoys"), "lua_control_flow_traps", true);
            vexi(linearLayoutZirk4, jexa("反编译保护", "Decompiler protection"), "lua_protected_jumps", false);
            this.fury.addView(linearLayoutZirk4, fury(10, 12));
        }
        int iPluq = revo.pluq(this.sylk);
        if (iPluq == 0) {
            strJexa = jexa("开始解包", "Unpack PAK");
        } else if (iPluq != 1) {
            strJexa = iPluq != 2 ? jexa("开始编译", "Compile Lua") : jexa("开始反编译", "Decompile Lua");
        } else {
            strJexa = jexa("开始打包", "Repack PAK");
        }
        Button button = new Button(this);
        button.setText(strJexa);
        button.setTextSize(14.0f);
        button.setTypeface(Typeface.DEFAULT, 1);
        button.setTextColor(-1);
        button.setAllCaps(false);
        button.setPadding(lyta(16), 0, lyta(16), 0);
        button.setBackgroundTintList(new ColorStateList(new int[][]{new int[]{-16842910}, new int[0]}, new int[]{Color.rgb(166, 178, 176), i}));
        this.nxar = button;
        button.setOnClickListener(new vexi(this, 6));
        this.fury.addView(this.nxar, new LinearLayout.LayoutParams(-1, lyta(50)));
        ProgressBar progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        this.qafo = progressBar;
        progressBar.setIndeterminate(true);
        this.qafo.setIndeterminateTintList(ColorStateList.valueOf(i));
        this.qafo.setVisibility(8);
        this.fury.addView(this.qafo, fury(14, 0));
        TextView textViewIvor3 = ivor("", 12, i5, 0);
        textViewIvor3.setTypeface(Typeface.MONOSPACE);
        textViewIvor3.setTextIsSelectable(true);
        textViewIvor3.setLineSpacing(0.0f, 1.15f);
        textViewIvor3.setPadding(lyta(14), lyta(13), lyta(14), lyta(13));
        textViewIvor3.setBackground(gixu(-1, bexu, 6));
        this.zirk = textViewIvor3;
        textViewIvor3.setVisibility(8);
        this.fury.addView(this.zirk, fury(14, 0));
        yqel();
    }

    public final void brum(final boolean z) {
        if (this.vexi) {
            return;
        }
        if (z) {
            this.pluq = false;
            zova(null);
        }
        this.vexi = true;
        Button button = this.gavn;
        if (button != null) {
            button.setEnabled(false);
        }
        this.zemu.execute(new Runnable() { // from class: r.gora
            @Override // java.lang.Runnable
            public final void run() {
                final qazu qazuVar;
                final MainActivity mainActivity = this.qvax;
                final boolean z2 = z;
                MainActivity mainActivity2 = MainActivity.vorn;
                try {
                    qazuVar = mainActivity.deva();
                } catch (Exception e) {
                    qazuVar = new qazu(mainActivity.jexa("无法连接授权服务器: ", "Unable to reach authorization server: ") + MainActivity.xaru(e), false);
                }
                mainActivity.runOnUiThread(new Runnable() { // from class: r.cevo
                    @Override // java.lang.Runnable
                    public final void run() {
                        MainActivity mainActivity3 = mainActivity;
                        qazu qazuVar2 = qazuVar;
                        boolean z3 = z2;
                        mainActivity3.vexi = false;
                        if (!qazuVar2.qvax) {
                            mainActivity3.pluq = false;
                            mainActivity3.juxa.removeCallbacks(mainActivity3.lumz);
                            mainActivity3.zova(qazuVar2.zemu);
                            return;
                        }
                        boolean z4 = mainActivity3.pluq;
                        mainActivity3.pluq = true;
                        mainActivity3.juxa.removeCallbacks(mainActivity3.lumz);
                        mainActivity3.juxa.postDelayed(mainActivity3.lumz, 21600000L);
                        if (z3 || !z4) {
                            mainActivity3.aqir();
                        }
                    }
                });
            }
        });
    }

    public final String cevo() {
        return String.format(Locale.CHINA, "%.1f", Double.valueOf((System.nanoTime() - this.mxel) / 1.0E9d));
    }

    public final void cylo() {
        if (!this.pluq) {
            zova(jexa("授权已失效", "Authorization expired"));
            return;
        }
        this.sylk = 0;
        this.uvex = 3;
        this.juxa.removeCallbacks(this.kevo);
        this.hirq = null;
        this.fury.removeAllViews();
        zemu(jexa("设置", "Settings"), "RJTOOL · TG @byrj6");
        LinearLayout linearLayoutZirk = zirk();
        linearLayoutZirk.addView(ivor(jexa("语言", "Language"), 16, yqel, 1));
        linearLayoutZirk.addView(ivor(jexa("自动跟随系统语言，也可以手动固定。", "Follow the system language or choose one manually."), 12, zova, 0), fury(6, 12));
        String strMyra = myra();
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        String[][] strArr = {new String[]{jexa("自动", "Auto"), "auto"}, new String[]{"简体中文", "zh"}, new String[]{"繁體中文", "zh_tw"}, new String[]{"English", "en"}, new String[]{"日本語", "ja"}, new String[]{"한국어", "ko"}, new String[]{"Español", "es"}, new String[]{"Tiếng Việt", "vi"}, new String[]{"Русский", "ru"}, new String[]{"हिन्दी", "hi"}};
        int i = 0;
        while (i < 10) {
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setOrientation(0);
            linearLayout2.setWeightSum(2.0f);
            String[] strArr2 = strArr[i];
            krif(linearLayout2, strArr2[0], strArr2[1], strMyra);
            int i2 = i + 1;
            if (i2 < 10) {
                String[] strArr3 = strArr[i2];
                krif(linearLayout2, strArr3[0], strArr3[1], strMyra);
            }
            linearLayout.addView(linearLayout2, fury(i == 0 ? 0 : 6, 0));
            i += 2;
        }
        linearLayoutZirk.addView(linearLayout);
        this.fury.addView(linearLayoutZirk, fury(0, 12));
        LinearLayout linearLayoutZirk2 = zirk();
        String strJexa = jexa("Lua 文件排列", "Lua file order");
        int i3 = yqel;
        linearLayoutZirk2.addView(ivor(strJexa, 16, i3, 1));
        String strJexa2 = jexa("选择反编译和编译页面中的 Lua 文件排列方式。", "Choose how Lua files are ordered on compile and decompile pages.");
        int i4 = zova;
        linearLayoutZirk2.addView(ivor(strJexa2, 12, i4, 0), fury(6, 12));
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(0);
        linearLayout3.setWeightSum(3.0f);
        String strPyxe = pyxe();
        gora(linearLayout3, jexa("最新修改", "Newest"), "modified_desc", strPyxe);
        gora(linearLayout3, jexa("按名称", "Name"), "name_asc", strPyxe);
        gora(linearLayout3, jexa("最早修改", "Oldest"), "modified_asc", strPyxe);
        linearLayoutZirk2.addView(linearLayout3);
        this.fury.addView(linearLayoutZirk2, fury(0, 12));
        LinearLayout linearLayoutZirk3 = zirk();
        linearLayoutZirk3.addView(ivor(jexa("Lua 反编译", "Lua decompilation"), 16, i3, 1));
        CheckBox checkBox = new CheckBox(this);
        checkBox.setText(jexa("启用容错模式", "Enable tolerant mode"));
        checkBox.setTextSize(14.0f);
        checkBox.setTextColor(i3);
        int i5 = cylo;
        checkBox.setButtonTintList(ColorStateList.valueOf(i5));
        checkBox.setChecked(getSharedPreferences("rjtool_preferences", 0).getBoolean("lua_decompile_tolerant", true));
        checkBox.setOnCheckedChangeListener(new nxar(2, this));
        linearLayoutZirk3.addView(checkBox, fury(8, 0));
        linearLayoutZirk3.addView(ivor(jexa("开启后会在普通反编译失败时忽略调试信息，并清理保护层中的无效跳转。", "When normal decompilation fails, retry without debug data and clean invalid protected jumps."), 12, i4, 0), fury(4, 0));
        this.fury.addView(linearLayoutZirk3, fury(0, 12));
        LinearLayout linearLayoutZirk4 = zirk();
        linearLayoutZirk4.addView(ivor(jexa("应用保护", "App protection"), 16, i3, 1));
        linearLayoutZirk4.addView(ivor(jexa("发布版本启用优化混淆、资源压缩和 JNI 调试关闭。Python 核心与 native 模块仍按功能需要打包。", "Release builds enable optimized obfuscation, resource shrinking, and JNI debugging disabled. Python and native modules remain packaged for runtime."), 12, i4, 0), fury(8, 0));
        this.fury.addView(linearLayoutZirk4, fury(0, 12));
        LinearLayout linearLayoutZirk5 = zirk();
        ImageView imageView = new ImageView(this);
        imageView.setImageResource(R.drawable.rjtool_icon_original);
        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        imageView.setAdjustViewBounds(false);
        imageView.setContentDescription("RJTOOL");
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(lyta(72), lyta(72));
        layoutParams.bottomMargin = lyta(12);
        linearLayoutZirk5.addView(imageView, layoutParams);
        linearLayoutZirk5.addView(ivor("RJTOOL", 20, i3, 1));
        linearLayoutZirk5.addView(ivor(jexa("PAK / LUA 工具", "PAK / LUA toolkit"), 13, i4, 0), fury(6, 0));
        linearLayoutZirk5.addView(ivor("TG @byrj6", 13, i5, 1), fury(8, 0));
        this.fury.addView(linearLayoutZirk5, fury(0, 18));
        Button buttonFaro = faro(jexa("返回工具箱", "Back to tools"));
        buttonFaro.setOnClickListener(new vexi(this, 3));
        this.fury.addView(buttonFaro, new LinearLayout.LayoutParams(-1, lyta(46)));
        twiz();
    }

    public final qazu deva() throws JSONException, IOException {
        URL url = new URL(getString(R.string.license_url));
        if (!"https".equalsIgnoreCase(url.getProtocol())) {
            throw new IOException("授权接口必须使用 HTTPS");
        }
        JSONObject jSONObject = new JSONObject();
        jSONObject.put(Common.ASSET_APP, "rjtool");
        jSONObject.put("version", getString(R.string.app_version));
        SharedPreferences sharedPreferences = getSharedPreferences("rjtool_preferences", 0);
        String string = sharedPreferences.getString("install_id", null);
        if (TextUtils.isEmpty(string)) {
            string = UUID.randomUUID().toString();
            sharedPreferences.edit().putString("install_id", string).apply();
        }
        jSONObject.put("install_id", string);
        jSONObject.put("nonce", UUID.randomUUID().toString());
        byte[] bytes = jSONObject.toString().getBytes(StandardCharsets.UTF_8);
        HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
        httpURLConnection.setRequestMethod("POST");
        httpURLConnection.setConnectTimeout(6000);
        httpURLConnection.setReadTimeout(6000);
        httpURLConnection.setDoOutput(true);
        httpURLConnection.setFixedLengthStreamingMode(bytes.length);
        httpURLConnection.setRequestProperty("Accept", "application/json");
        httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        try {
            OutputStream outputStream = httpURLConnection.getOutputStream();
            try {
                outputStream.write(bytes);
                outputStream.close();
                int responseCode = httpURLConnection.getResponseCode();
                String strWexi = wexi((responseCode < 200 || responseCode >= 400) ? httpURLConnection.getErrorStream() : httpURLConnection.getInputStream());
                if (responseCode < 200 || responseCode >= 300) {
                    try {
                        String strOptString = new JSONObject(strWexi).optString("message");
                        if (!TextUtils.isEmpty(strOptString)) {
                            qazu qazuVar = new qazu(strOptString, false);
                            httpURLConnection.disconnect();
                            return qazuVar;
                        }
                    } catch (Exception unused) {
                    }
                    qazu qazuVar2 = new qazu(jexa("服务器拒绝请求 (HTTP ", "Server rejected the request (HTTP ") + responseCode + ")", false);
                    httpURLConnection.disconnect();
                    return qazuVar2;
                }
                JSONObject jSONObject2 = new JSONObject(strWexi);
                boolean z = jSONObject2.optBoolean("ok", false) && jSONObject2.optBoolean("enabled", false);
                String strOptString2 = jSONObject2.optString("message");
                if (z) {
                    qazu qazuVar3 = new qazu(strOptString2, true);
                    httpURLConnection.disconnect();
                    return qazuVar3;
                }
                if (TextUtils.isEmpty(strOptString2)) {
                    strOptString2 = jexa("服务器未授权此应用", "The server did not authorize this app");
                }
                qazu qazuVar4 = new qazu(strOptString2, false);
                httpURLConnection.disconnect();
                return qazuVar4;
            } catch (Throwable th) {
                if (outputStream != null) {
                    try {
                        outputStream.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } catch (Throwable th3) {
            httpURLConnection.disconnect();
            throw th3;
        }
    }

    public final void ezur(int i) {
        this.tyqa = i;
        if (Build.VERSION.SDK_INT < 30) {
            requestPermissions(new String[]{"android.permission.READ_EXTERNAL_STORAGE", "android.permission.WRITE_EXTERNAL_STORAGE"}, 200);
            return;
        }
        this.twiz = true;
        try {
            startActivity(new Intent("android.settings.MANAGE_APP_ALL_FILES_ACCESS_PERMISSION", Uri.parse("package:" + getPackageName())));
        } catch (Exception unused) {
            startActivity(new Intent("android.settings.MANAGE_ALL_FILES_ACCESS_PERMISSION"));
        }
    }

    public final Button faro(String str) {
        Button button = new Button(this);
        button.setText(str);
        button.setTextSize(13.0f);
        button.setTypeface(Typeface.DEFAULT, 1);
        button.setTextColor(cylo);
        button.setAllCaps(false);
        button.setPadding(lyta(10), 0, lyta(10), 0);
        button.setBackgroundTintList(ColorStateList.valueOf(deva));
        return button;
    }

    public final void fexu(boolean z, String str, String str2) {
        this.nyxo = false;
        this.qafo.setVisibility(8);
        yqel();
        if (!TextUtils.isEmpty(str2)) {
            str = str + "\n\n" + str2;
        }
        hylq(str, z ? cylo : ezur);
    }

    public final LinearLayout.LayoutParams fury(int i, int i2) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.setMargins(lyta(0), lyta(i), lyta(0), lyta(i2));
        return layoutParams;
    }

    public final LinearLayout gavn(String str, TextView textView) {
        LinearLayout linearLayoutZirk = zirk();
        linearLayoutZirk.setPadding(lyta(16), lyta(14), lyta(16), lyta(14));
        linearLayoutZirk.addView(ivor(str, 14, yqel, 1));
        textView.setTextIsSelectable(true);
        linearLayoutZirk.addView(textView);
        return linearLayoutZirk;
    }

    public final GradientDrawable gixu(int i, int i2, int i3) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(lyta(i3));
        gradientDrawable.setStroke(lyta(1), i2);
        return gradientDrawable;
    }

    public final void gora(LinearLayout linearLayout, String str, String str2, String str3) {
        Button buttonFaro = faro(str);
        boolean zEquals = str2.equals(str3);
        buttonFaro.setSelected(zEquals);
        int i = cylo;
        buttonFaro.setTextColor(zEquals ? -1 : i);
        if (!zEquals) {
            i = deva;
        }
        buttonFaro.setBackgroundTintList(ColorStateList.valueOf(i));
        buttonFaro.setOnClickListener(new kevo(this, str2, 0));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, lyta(44), 1.0f);
        if (linearLayout.getChildCount() > 0) {
            layoutParams.leftMargin = lyta(6);
        }
        linearLayout.addView(buttonFaro, layoutParams);
    }

    public final void hylq(String str, int i) {
        TextView textView = this.zirk;
        if (textView == null) {
            return;
        }
        textView.setText(str);
        this.zirk.setTextColor(i);
        this.zirk.setVisibility(0);
    }

    public final TextView ivor(String str, int i, int i2, int i3) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(i);
        textView.setTextColor(i2);
        textView.setTypeface(Typeface.DEFAULT, i3);
        textView.setIncludeFontPadding(false);
        textView.setLetterSpacing(0.0f);
        return textView;
    }

    public final String jexa(String str, String str2) {
        String strLumz = lumz();
        if ("zh".equals(strLumz)) {
            return str;
        }
        if ("zh_tw".equals(strLumz)) {
            return str.replace("语言", "語言").replace("设置", "設定").replace("文件", "檔案").replace("目录", "目錄").replace("选择", "選擇").replace("自动", "自動").replace("启用", "啟用").replace("自定义", "自訂").replace("路径", "路徑").replace("覆盖", "覆蓋").replace("同时", "同時").replace("编译", "編譯").replace("反编译", "反編譯").replace("开始", "開始").replace("应用", "應用").replace("保护", "保護").replace("返回", "返回").replace("工具", "工具").replace("已选择", "已選擇").replace("个", "個").replace("用时", "用時");
        }
        if (!"en".equals(strLumz)) {
            if ("ja".equals(strLumz)) {
                switch (str2) {
                    case "Newest":
                        return "更新が新しい順";
                    case "Oldest":
                        return "更新が古い順";
                    case "LUA Compile":
                        return "LUA コンパイル";
                    case "1. Match paths using index.csv":
                        return "1. index.csv でパスを自動照合";
                    case "PAK Repack":
                        return "PAK 再パック";
                    case "PAK Unpack":
                        return "PAK 展開";
                    case "Language":
                        return "言語";
                    case "Select original PAK files":
                        return "元の PAK を選択";
                    case "Back to tools":
                        return "ツールに戻る";
                    case "Compile Lua":
                        return "Lua をコンパイル";
                    case "Decompile Lua":
                        return "Lua を逆コンパイル";
                    case "Repack PAK":
                        return "PAK を再パック";
                    case "Enable custom PAK repacking":
                        return "カスタム PAK 再パックを有効化";
                    case "Unpack PAK":
                        return "PAK を展開";
                    case "Auto":
                        return "自動";
                    case "Name":
                        return "名前順";
                    case "Tools":
                        return "ツール";
                    case "Grant access":
                        return "アクセスを許可";
                    case "Also decompile Lua and replace the original bytecode":
                        return "Lua を逆コンパイルして元のバイトコードを置換";
                    case "App protection":
                        return "アプリ保護";
                    case "LUA Decompile":
                        return "LUA 逆コンパイル";
                    case "Decrypt .lua files only":
                        return "Lua ファイルのみ復号";
                    case "Settings":
                        return "設定";
                    case "Storage access required":
                        return "ストレージ権限が必要";
                    case "Choose":
                        return "選択";
                    case "2. Use the EDITTED directory structure":
                        return "2. EDITTED の構成を使用";
                }
            }
            if ("ko".equals(strLumz)) {
                switch (str2) {
                    case "Newest":
                        return "최신 수정";
                    case "Oldest":
                        return "오래된 수정";
                    case "1. Match paths using index.csv":
                        return "1. index.csv 경로 자동 일치";
                    case "Language":
                        return "언어";
                    case "Back to tools":
                        return "도구로 돌아가기";
                    case "Compile Lua":
                        return "Lua 컴파일";
                    case "Decompile Lua":
                        return "Lua 디컴파일";
                    case "Repack PAK":
                        return "PAK 다시 패키징";
                    case "Enable custom PAK repacking":
                        return "사용자 지정 PAK 다시 패키징";
                    case "Unpack PAK":
                        return "PAK 압축 해제";
                    case "Auto":
                        return "자동";
                    case "Name":
                        return "이름순";
                    case "Tools":
                        return "도구";
                    case "Grant access":
                        return "권한 허용";
                    case "Also decompile Lua and replace the original bytecode":
                        return "Lua 디컴파일 후 원본 바이트코드 교체";
                    case "App protection":
                        return "앱 보호";
                    case "Decrypt .lua files only":
                        return "Lua 파일만 복호화";
                    case "Settings":
                        return "설정";
                    case "Choose":
                        return "선택";
                    case "2. Use the EDITTED directory structure":
                        return "2. EDITTED 폴더 구조 사용";
                }
            }
            if ("es".equals(strLumz)) {
                switch (str2) {
                    case "Newest":
                        return "Más recientes";
                    case "Oldest":
                        return "Más antiguos";
                    case "1. Match paths using index.csv":
                        return "1. Coincidir rutas con index.csv";
                    case "Language":
                        return "Idioma";
                    case "Back to tools":
                        return "Volver a las herramientas";
                    case "Compile Lua":
                        return "Compilar Lua";
                    case "Decompile Lua":
                        return "Decompilar Lua";
                    case "Repack PAK":
                        return "Reempaquetar PAK";
                    case "Enable custom PAK repacking":
                        return "Activar reempaquetado PAK personalizado";
                    case "Unpack PAK":
                        return "Extraer PAK";
                    case "Auto":
                        return "Automático";
                    case "Name":
                        return "Nombre";
                    case "Tools":
                        return "HERRAMIENTAS";
                    case "Grant access":
                        return "Conceder acceso";
                    case "Also decompile Lua and replace the original bytecode":
                        return "Decompilar Lua y reemplazar el bytecode original";
                    case "App protection":
                        return "Protección de la aplicación";
                    case "Decrypt .lua files only":
                        return "Descifrar solo archivos .lua";
                    case "Settings":
                        return "Ajustes";
                    case "Choose":
                        return "Elegir";
                    case "2. Use the EDITTED directory structure":
                        return "2. Usar la estructura de EDITTED";
                }
            }
            if ("vi".equals(strLumz)) {
                switch (str2) {
                    case "Newest":
                        return "Mới sửa đổi";
                    case "Oldest":
                        return "Cũ nhất";
                    case "1. Match paths using index.csv":
                        return "1. Tự động khớp đường dẫn bằng index.csv";
                    case "Language":
                        return "Ngôn ngữ";
                    case "Back to tools":
                        return "Quay lại công cụ";
                    case "Compile Lua":
                        return "Biên dịch Lua";
                    case "Decompile Lua":
                        return "Dịch ngược Lua";
                    case "Repack PAK":
                        return "Đóng gói lại PAK";
                    case "Enable custom PAK repacking":
                        return "Bật đóng gói PAK tùy chỉnh";
                    case "Unpack PAK":
                        return "Giải nén PAK";
                    case "Auto":
                        return "Tự động";
                    case "Name":
                        return "Tên";
                    case "Tools":
                        return "CÔNG CỤ";
                    case "Grant access":
                        return "Cấp quyền truy cập";
                    case "Also decompile Lua and replace the original bytecode":
                        return "Dịch ngược Lua và thay bytecode gốc";
                    case "App protection":
                        return "Bảo vệ ứng dụng";
                    case "Decrypt .lua files only":
                        return "Chỉ giải mã tệp .lua";
                    case "Settings":
                        return "Cài đặt";
                    case "Choose":
                        return "Chọn";
                    case "2. Use the EDITTED directory structure":
                        return "2. Dùng cấu trúc thư mục EDITTED";
                }
            }
            if ("ru".equals(strLumz)) {
                switch (str2) {
                    case "Newest":
                        return "Сначала новые";
                    case "Oldest":
                        return "Сначала старые";
                    case "1. Match paths using index.csv":
                        return "1. Сопоставлять пути через index.csv";
                    case "Language":
                        return "Язык";
                    case "Back to tools":
                        return "Назад к инструментам";
                    case "Compile Lua":
                        return "Компилировать Lua";
                    case "Decompile Lua":
                        return "Декомпилировать Lua";
                    case "Repack PAK":
                        return "Упаковать PAK";
                    case "Enable custom PAK repacking":
                        return "Включить особую упаковку PAK";
                    case "Unpack PAK":
                        return "Распаковать PAK";
                    case "Auto":
                        return "Авто";
                    case "Name":
                        return "По имени";
                    case "Tools":
                        return "ИНСТРУМЕНТЫ";
                    case "Grant access":
                        return "Предоставить доступ";
                    case "Also decompile Lua and replace the original bytecode":
                        return "Декомпилировать Lua и заменить байткод";
                    case "App protection":
                        return "Защита приложения";
                    case "Decrypt .lua files only":
                        return "Расшифровывать только .lua";
                    case "Settings":
                        return "Настройки";
                    case "Choose":
                        return "Выбрать";
                    case "2. Use the EDITTED directory structure":
                        return "2. Использовать структуру EDITTED";
                }
            }
            if ("hi".equals(strLumz)) {
                switch (str2) {
                    case "Enable tolerant mode":
                        return "सहनशील मोड सक्षम करें";
                    case "File padding":
                        return "फ़ाइल भराव";
                    case "Initializing engine...":
                        return "इंजन शुरू हो रहा है...";
                    case "Newest":
                        return "नवीनतम";
                    case "Normal":
                        return "सामान्य";
                    case "Oldest":
                        return "सबसे पुराना";
                    case "LUA Compile":
                        return "LUA कंपाइल";
                    case "When normal decompilation fails, retry without debug data and clean invalid protected jumps.":
                        return "सामान्य डीकंपाइल विफल होने पर डिबग डेटा के बिना दोबारा प्रयास करें और अमान्य सुरक्षित जंप साफ करें।";
                    case "Processing":
                        return "प्रसंस्करण जारी है";
                    case "1. Match paths using index.csv":
                        return "1. index.csv से पथ मिलाएं";
                    case "Maximum":
                        return "अधिकतम";
                    case "PAK Repack":
                        return "PAK दोबारा पैक करना";
                    case "Decompiling":
                        return "डीकंपाइल हो रहा है";
                    case "Extra protection":
                        return "गहरी सुरक्षा";
                    case "PAK Unpack":
                        return "PAK निकालना";
                    case "Language":
                        return "भाषा";
                    case "Lua file order":
                        return "Lua फ़ाइल क्रम";
                    case "Unpacking":
                        return "निकाला जा रहा है";
                    case "Compile settings":
                        return "कंपाइल सेटिंग्स";
                    case "Add decoys":
                        return "भ्रम कोड जोड़ें";
                    case "Back to tools":
                        return "उपकरणों पर वापस जाएं";
                    case "Code protection":
                        return "कोड सुरक्षा";
                    case "Compile Lua":
                        return "Lua कंपाइल करें";
                    case "Decompile Lua":
                        return "Lua डीकंपाइल करें";
                    case "Repack PAK":
                        return "PAK दोबारा पैक करें";
                    case "Enable custom PAK repacking":
                        return "कस्टम PAK रीपैक सक्षम करें";
                    case "Unpack PAK":
                        return "PAK निकालें";
                    case "Auto":
                        return "स्वचालित";
                    case "Back":
                        return "वापस";
                    case "Name":
                        return "नाम";
                    case "Fixed workspace":
                        return "निश्चित कार्य फ़ोल्डर";
                    case "TOOLS":
                    case "Tools":
                        return "उपकरण";
                    case "Choose how Lua files are ordered on compile and decompile pages.":
                        return "कंपाइल और डीकंपाइल पृष्ठों में Lua फ़ाइलों का क्रम चुनें।";
                    case "Lua decompilation":
                        return "Lua डीकंपाइल";
                    case "Grant access":
                        return "अनुमति दें";
                    case "Text protection":
                        return "टेक्स्ट सुरक्षा";
                    case "Compiling":
                        return "कंपाइल हो रहा है";
                    case "Also decompile Lua and replace the original bytecode":
                        return "Lua डीकंपाइल करके मूल बाइटकोड बदलें";
                    case "Fixed edit directory":
                        return "निश्चित संपादन फ़ोल्डर";
                    case "App protection":
                        return "ऐप सुरक्षा";
                    case "Repacking":
                        return "दोबारा पैक हो रहा है";
                    case "LUA Decompile":
                        return "LUA डीकंपाइल";
                    case "Decrypt .lua files only":
                        return "केवल .lua फ़ाइलें डिक्रिप्ट करें";
                    case "Settings":
                        return "सेटिंग्स";
                    case "Follow the system language or choose one manually.":
                        return "सिस्टम भाषा अपनाएं या भाषा स्वयं चुनें।";
                    case "Storage access required":
                        return "स्टोरेज अनुमति आवश्यक है";
                    case "Fixed output directory":
                        return "निश्चित आउटपुट फ़ोल्डर";
                    case "Not selected":
                        return "चुना नहीं गया";
                    case "Decompiler protection":
                        return "डीकंपाइलर सुरक्षा";
                    case "Storage access granted":
                        return "स्टोरेज अनुमति मिल गई";
                    case "Enhanced":
                        return "उन्नत";
                    case "Starting task...":
                        return "कार्य शुरू हो रहा है...";
                    case "Choose":
                        return "चुनें";
                    case "2. Use the EDITTED directory structure":
                        return "2. EDITTED फ़ोल्डर संरचना का उपयोग करें";
                }
            }
        }
        return str2;
    }

    public final boolean juxa() {
        if (Build.VERSION.SDK_INT >= 30) {
            return Environment.isExternalStorageManager();
        }
        return checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE") == 0;
    }

    public final String kevo() {
        ArrayList arrayList = this.krif;
        if (arrayList.isEmpty()) {
            return jexa("尚未选择", "Not selected");
        }
        if (arrayList.size() == 1) {
            return ((File) arrayList.get(0)).getName();
        }
        return String.format("en".equals(lumz()) ? Locale.US : Locale.CHINA, jexa("已选择 %d 个文件", "%d files selected"), Integer.valueOf(arrayList.size()));
    }

    public final void krif(LinearLayout linearLayout, String str, String str2, String str3) {
        Button buttonFaro = faro(str);
        buttonFaro.setSelected(str2.equals(str3));
        boolean zEquals = str2.equals(str3);
        int i = cylo;
        buttonFaro.setTextColor(zEquals ? -1 : i);
        if (!str2.equals(str3)) {
            i = deva;
        }
        buttonFaro.setBackgroundTintList(ColorStateList.valueOf(i));
        buttonFaro.setOnClickListener(new kevo(this, str2, 1));
        linearLayout.addView(buttonFaro, new LinearLayout.LayoutParams(0, lyta(44), 1.0f));
    }

    public final TextView kuzi(String str) {
        TextView textViewIvor = ivor(str, 12, zova, 0);
        textViewIvor.setMaxLines(2);
        textViewIvor.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        textViewIvor.setPadding(0, lyta(5), lyta(8), 0);
        return textViewIvor;
    }

    /* JADX WARN: Code duplicated, block: B:41:0x004a A[EXC_TOP_SPLITTER, SYNTHETIC] */
    public final boolean lexa() {
        if (C0000G.m0c(this) && !C0000G.m1d()) {
            try {
                InputStream inputStreamOpenRawResource = getResources().openRawResource(R.raw.rjcore);
                try {
                    ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                    try {
                        byte[] bArr = new byte[16384];
                        while (true) {
                            int i = inputStreamOpenRawResource.read(bArr);
                            if (i == -1) {
                                boolean zHirq = hirq(byteArrayOutputStream.toByteArray());
                                byteArrayOutputStream.close();
                                inputStreamOpenRawResource.close();
                                return zHirq;
                            }
                            byteArrayOutputStream.write(bArr, 0, i);
                            if (inputStreamOpenRawResource != null) {
                                try {
                                    inputStreamOpenRawResource.close();
                                } catch (Throwable th) {
                                    th.addSuppressed(th);
                                }
                            }
                            throw th;
                        }
                    } catch (Throwable th2) {
                        try {
                            byteArrayOutputStream.close();
                        } catch (Throwable th3) {
                            th2.addSuppressed(th3);
                        }
                        throw th2;
                    }
                } catch (Throwable th4) {
                    if (inputStreamOpenRawResource != null) {
                        inputStreamOpenRawResource.close();
                    }
                    throw th4;
                }
            } catch (Throwable unused) {
            }
        }
        return false;
    }

    public final String lumz() {
        String strMyra = myra();
        if (!"auto".equals(strMyra)) {
            return strMyra;
        }
        Locale locale = Locale.getDefault();
        String language = locale.getLanguage();
        Locale locale2 = Locale.ROOT;
        String lowerCase = language.toLowerCase(locale2);
        if ("zh".equals(lowerCase)) {
            String upperCase = locale.getCountry().toUpperCase(locale2);
            return ("HANT".equalsIgnoreCase(locale.getScript()) || "TW".equals(upperCase) || "HK".equals(upperCase) || "MO".equals(upperCase)) ? "zh_tw" : "zh";
        }
        if ("ja".equals(lowerCase)) {
            return "ja";
        }
        if ("ko".equals(lowerCase)) {
            return "ko";
        }
        if ("es".equals(lowerCase)) {
            return "es";
        }
        if ("vi".equals(lowerCase)) {
            return "vi";
        }
        if ("ru".equals(lowerCase)) {
            return "ru";
        }
        return "hi".equals(lowerCase) ? "hi" : "en";
    }

    public final int lyta(int i) {
        return Math.round(i * getResources().getDisplayMetrics().density);
    }

    public final String mxel() {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
        return jexa("北京时间 ", "Beijing time ") + simpleDateFormat.format(new Date());
    }

    public final String myra() {
        String string = getSharedPreferences("rjtool_preferences", 0).getString("language_mode", "auto");
        return ("zh".equals(string) || "zh_tw".equals(string) || "en".equals(string) || "ja".equals(string) || "ko".equals(string) || "es".equals(string) || "vi".equals(string) || "ru".equals(string) || "hi".equals(string)) ? string : "auto";
    }

    public final boolean noqi(String str, boolean z) {
        return getSharedPreferences("rjtool_preferences", 0).getBoolean(str, z);
    }

    /* JADX WARN: Code duplicated, block: B:54:0x009b A[EXC_TOP_SPLITTER, SYNTHETIC] */
    public final void nxar() throws IOException {
        File fileMyvo = myvo("index.csv");
        if (!fileMyvo.isFile() || fileMyvo.length() <= 0) {
            File fileMyvo2 = myvo("index.csv.part");
            try {
                InputStream inputStreamOpen = getAssets().open("index.csv");
                try {
                    FileOutputStream fileOutputStream = new FileOutputStream(fileMyvo2, false);
                    try {
                        byte[] bArr = new byte[262144];
                        while (true) {
                            int i = inputStreamOpen.read(bArr);
                            if (i == -1) {
                                break;
                            } else {
                                fileOutputStream.write(bArr, 0, i);
                            }
                            if (inputStreamOpen != null) {
                                try {
                                    inputStreamOpen.close();
                                } catch (Throwable th) {
                                    th.addSuppressed(th);
                                }
                            }
                            throw th;
                        }
                        fileOutputStream.close();
                        inputStreamOpen.close();
                        if (fileMyvo.exists() && !fileMyvo.delete()) {
                            fileMyvo2.delete();
                            throw new IOException("无法更新索引文件: " + fileMyvo.getAbsolutePath());
                        }
                        if (fileMyvo2.renameTo(fileMyvo)) {
                            return;
                        }
                        fileMyvo2.delete();
                        throw new IOException("无法创建索引文件: " + fileMyvo.getAbsolutePath());
                    } catch (Throwable th2) {
                        try {
                            fileOutputStream.close();
                        } catch (Throwable th3) {
                            th2.addSuppressed(th3);
                        }
                        throw th2;
                    }
                } catch (Throwable th4) {
                    if (inputStreamOpen != null) {
                        inputStreamOpen.close();
                    }
                    throw th4;
                }
            } catch (IOException e) {
                fileMyvo2.delete();
                throw e;
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:33:0x0058  */
    public final void nyxo(LinearLayout linearLayout, String str, int i) {
        int i2;
        boolean z;
        Button buttonFaro = faro(str);
        if (i == 0) {
            i2 = 0;
        } else {
            i2 = i == 1 ? 60 : 100;
        }
        if (orpv("lua_first_layer_strength", 60) == i2 && orpv("lua_string_strength", 60) == i2) {
            if (orpv("lua_decoy_padding", 0) == (i != 2 ? 0 : 100)) {
                if (noqi("lua_payload_protection", false) == (i == 2)) {
                    if (noqi("lua_control_flow_traps", true) == (i >= 1)) {
                        z = noqi("lua_protected_jumps", false) == (i == 2);
                    }
                }
            }
        }
        int i3 = cylo;
        buttonFaro.setTextColor(z ? -1 : i3);
        if (!z) {
            i3 = deva;
        }
        buttonFaro.setBackgroundTintList(ColorStateList.valueOf(i3));
        buttonFaro.setOnClickListener(new fury(this, i, 0));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, lyta(44), 1.0f);
        if (linearLayout.getChildCount() > 0) {
            layoutParams.leftMargin = lyta(6);
        }
        linearLayout.addView(buttonFaro, layoutParams);
    }

    @Override // android.app.Activity
    public final void onBackPressed() {
        int i = this.uvex;
        if (i == 4 && !this.nyxo) {
            this.sylk = 0;
            aqir();
        } else if (i == 3) {
            aqir();
        } else {
            moveTaskToBack(true);
        }
    }

    @Override // android.app.Activity
    public final void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (!lexa()) {
            Toast.makeText(this, "RJTOOL integrity check failed", 1).show();
            finish();
            return;
        }
        vorn = this;
        Window window = getWindow();
        int i = aqir;
        window.setStatusBarColor(i);
        getWindow().setNavigationBarColor(-1);
        getWindow().getDecorView().setSystemUiVisibility(8192);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(i);
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
        }
        linearLayout.setOnApplyWindowInsetsListener(new pluq());
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setPadding(lyta(20), lyta(14), lyta(20), lyta(14));
        linearLayout2.setBackgroundColor(-1);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, lyta(72)));
        ImageView imageView = new ImageView(this);
        imageView.setImageResource(R.drawable.rjtool_icon_original);
        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        imageView.setAdjustViewBounds(false);
        imageView.setContentDescription("RJTOOL");
        linearLayout2.addView(imageView, new LinearLayout.LayoutParams(lyta(42), lyta(42)));
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        linearLayout3.setPadding(lyta(12), 0, 0, 0);
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout3.addView(ivor("RJTOOL v" + getString(R.string.app_version), 18, yqel, 1));
        linearLayout3.addView(ivor("TG @byrj6", 12, zova, 0));
        Button buttonFaro = faro("⚙");
        this.duke = buttonFaro;
        buttonFaro.setContentDescription("Settings");
        this.duke.setOnClickListener(new vexi(this, 0));
        linearLayout2.addView(this.duke, new LinearLayout.LayoutParams(lyta(48), lyta(40)));
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        linearLayout.addView(scrollView, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        LinearLayout linearLayout4 = new LinearLayout(this);
        this.fury = linearLayout4;
        linearLayout4.setOrientation(1);
        this.fury.setPadding(lyta(20), lyta(24), lyta(20), lyta(36));
        scrollView.addView(this.fury, new FrameLayout.LayoutParams(-1, -2));
        setContentView(linearLayout);
        zova(null);
        brum(true);
    }

    @Override // android.app.Activity
    public final void onDestroy() {
        this.juxa.removeCallbacks(this.kevo);
        this.hirq = null;
        this.juxa.removeCallbacks(this.lumz);
        if (vorn == this) {
            vorn = null;
        }
        this.qvax.shutdownNow();
        this.zemu.shutdownNow();
        super.onDestroy();
    }

    @Override // android.app.Activity
    public final void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (i != 200) {
            return;
        }
        if (!juxa()) {
            this.tyqa = 0;
            Toast.makeText(this, jexa("未获得文件访问权限", "Storage access was not granted"), 1).show();
            aqir();
            return;
        }
        try {
            duke();
            int i2 = this.tyqa;
            this.tyqa = 0;
            if (i2 == 0) {
                aqir();
            } else {
                tyqa(i2);
            }
        } catch (IOException e) {
            this.tyqa = 0;
            Toast.makeText(this, e.getMessage(), 1).show();
            aqir();
        }
    }

    @Override // android.app.Activity
    public final void onResume() {
        super.onResume();
        if (this.twiz) {
            this.twiz = false;
            if (!juxa()) {
                this.tyqa = 0;
                Toast.makeText(this, jexa("未获得文件访问权限", "Storage access was not granted"), 1).show();
                aqir();
                return;
            }
            try {
                duke();
                int i = this.tyqa;
                this.tyqa = 0;
                if (i == 0) {
                    aqir();
                } else {
                    tyqa(i);
                }
            } catch (IOException e) {
                this.tyqa = 0;
                Toast.makeText(this, e.getMessage(), 1).show();
                aqir();
            }
        }
    }

    public final int orpv(String str, int i) {
        return Math.max(0, Math.min(100, getSharedPreferences("rjtool_preferences", 0).getInt(str, i)));
    }

    public final void pluq(LinearLayout linearLayout, String str, String str2, int i) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.addView(ivor(str, 13, yqel, 1), new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewIvor = ivor("", 12, cylo, 1);
        textViewIvor.setGravity(5);
        linearLayout2.addView(textViewIvor, new LinearLayout.LayoutParams(lyta(52), -2));
        linearLayout.addView(linearLayout2);
        SeekBar seekBar = new SeekBar(this);
        seekBar.setMax(100);
        seekBar.setProgress(orpv(str2, i));
        textViewIvor.setText(seekBar.getProgress() + "%");
        seekBar.setOnSeekBarChangeListener(new pyxe(this, textViewIvor, str2));
        linearLayout.addView(seekBar, fury(0, 4));
    }

    public final String pyxe() {
        String string = getSharedPreferences("rjtool_preferences", 0).getString("lua_sort_order", "modified_desc");
        return ("name_asc".equals(string) || "modified_asc".equals(string)) ? string : "modified_desc";
    }

    public final String qazu(int i) {
        int iPluq = revo.pluq(i);
        if (iPluq == 0) {
            return jexa("选择 PAK，可多选", "Choose PAK files");
        }
        if (iPluq == 1) {
            return jexa("选择原始 PAK，可多选", "Choose original PAK files");
        }
        if (iPluq == 2) {
            return jexa("选择 LUA，可多选", "Choose Lua files");
        }
        if (iPluq == 3) {
            return jexa("选择 LUA，可多选", "Choose Lua files");
        }
        throw new IllegalArgumentException("Unsupported mode");
    }

    public final void qvax(GridLayout gridLayout, int i, String str) {
        LinearLayout linearLayoutZirk = zirk();
        linearLayoutZirk.setOrientation(0);
        linearLayoutZirk.setGravity(16);
        linearLayoutZirk.setClickable(true);
        linearLayoutZirk.setFocusable(true);
        linearLayoutZirk.setForeground(new RippleDrawable(ColorStateList.valueOf(Color.argb(20, 11, 122, 104)), null, null));
        linearLayoutZirk.setOnClickListener(new fury(this, i, 1));
        TextView textViewIvor = ivor(str, str.length() > 2 ? 14 : 24, cylo, 1);
        textViewIvor.setGravity(17);
        int i2 = deva;
        textViewIvor.setBackground(gixu(i2, i2, 8));
        linearLayoutZirk.addView(textViewIvor, new LinearLayout.LayoutParams(lyta(48), lyta(48)));
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(lyta(14), 0, lyta(8), 0);
        linearLayoutZirk.addView(linearLayout, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout.addView(ivor(sylk(i), 16, yqel, 1));
        String strRevo = revo(i);
        int i3 = zova;
        TextView textViewIvor2 = ivor(strRevo, 13, i3, 0);
        textViewIvor2.setPadding(0, lyta(4), 0, 0);
        linearLayout.addView(textViewIvor2);
        TextView textViewIvor3 = ivor("›", 28, i3, 0);
        textViewIvor3.setGravity(17);
        linearLayoutZirk.addView(textViewIvor3, new LinearLayout.LayoutParams(lyta(24), lyta(48)));
        GridLayout.LayoutParams layoutParams = new GridLayout.LayoutParams();
        layoutParams.width = 0;
        layoutParams.height = -2;
        layoutParams.columnSpec = GridLayout.spec(Integer.MIN_VALUE, 1.0f);
        layoutParams.setMargins(gridLayout.getColumnCount() > 1 ? lyta(5) : 0, 0, gridLayout.getColumnCount() > 1 ? lyta(5) : 0, lyta(12));
        gridLayout.addView(linearLayoutZirk, layoutParams);
    }

    public final String revo(int i) {
        int iPluq = revo.pluq(i);
        if (iPluq == 0) {
            return jexa("PAK → 文件目录", "PAK -> files");
        }
        if (iPluq == 1) {
            return jexa("EDITTED → PAK", "EDITTED -> PAK");
        }
        if (iPluq == 2) {
            return jexa("字节码 → Lua 源码", "bytecode -> Lua source");
        }
        if (iPluq == 3) {
            return jexa("Lua 源码 → 字节码", "Lua source -> bytecode");
        }
        throw new IllegalArgumentException("Unsupported mode");
    }

    public final String sylk(int i) {
        int iPluq = revo.pluq(i);
        if (iPluq == 0) {
            return jexa("PAK 解包", "PAK Unpack");
        }
        if (iPluq == 1) {
            return jexa("PAK 打包", "PAK Repack");
        }
        if (iPluq == 2) {
            return jexa("LUA 反编译", "LUA Decompile");
        }
        if (iPluq == 3) {
            return jexa("LUA 编译", "LUA Compile");
        }
        throw new IllegalArgumentException("Unsupported mode");
    }

    public final void twiz() {
        TextView textViewIvor = ivor("TG @byrj6", 11, zova, 1);
        textViewIvor.setGravity(17);
        textViewIvor.setPadding(0, lyta(22), 0, 0);
        this.fury.addView(textViewIvor, new LinearLayout.LayoutParams(-1, lyta(42)));
    }

    public final void tyqa(int i) {
        if (!this.pluq) {
            zova(jexa("授权已失效，请重新连接服务器", "Authorization expired; reconnect to the server"));
            return;
        }
        if (!juxa()) {
            ezur(i);
            return;
        }
        try {
            duke();
            this.sylk = i;
            this.krif.clear();
            bexu();
        } catch (IOException e) {
            Toast.makeText(this, e.getMessage(), 1).show();
        }
    }

    public final void uvex(final String str, final String str2, int i) {
        final int iMax = Math.max(0, Math.min(100, i));
        long jNanoTime = System.nanoTime();
        if (iMax >= 100 || jNanoTime - this.noqi >= 50000000) {
            this.noqi = jNanoTime;
            final int iMax2 = Math.max(1, this.qazu);
            final int iMax3 = Math.max(1, this.revo);
            final int i2 = iMax3 * 100;
            final int iMin = Math.min(i2, ((iMax2 - 1) * 100) + iMax);
            runOnUiThread(new Runnable() { // from class: r.twiz
                @Override // java.lang.Runnable
                public final void run() {
                    String strJexa;
                    MainActivity mainActivity = this.qvax;
                    if (mainActivity.nyxo) {
                        byte b = 0;
                        mainActivity.qafo.setIndeterminate(false);
                        mainActivity.qafo.setMax(i2);
                        mainActivity.qafo.setProgress(iMin);
                        StringBuilder sb = new StringBuilder();
                        sb.append(mainActivity.jexa("正在编译", "Compiling"));
                        sb.append(" ");
                        sb.append(iMax2);
                        sb.append("/");
                        sb.append(iMax3);
                        sb.append("  ·  ");
                        sb.append(iMax);
                        sb.append("%\n");
                        String str3 = str2;
                        if (str3 == null) {
                            str3 = "";
                        }
                        switch (str3.hashCode()) {
                            case -948696717:
                                if (!str3.equals("queued")) {
                                    b = -1;
                                }
                                break;
                            case -888959147:
                                b = !str3.equals("write_bytecode") ? (byte) -1 : (byte) 1;
                                break;
                            case -681255906:
                                b = !str3.equals("finalize") ? (byte) -1 : (byte) 2;
                                break;
                            case -672836472:
                                b = !str3.equals("analyze_bytecode") ? (byte) -1 : (byte) 3;
                                break;
                            case -592103708:
                                b = !str3.equals("read_source") ? (byte) -1 : (byte) 4;
                                break;
                            case -141785676:
                                b = !str3.equals("encrypt_payload") ? (byte) -1 : (byte) 5;
                                break;
                            case 3089282:
                                b = !str3.equals("done") ? (byte) -1 : (byte) 6;
                                break;
                            case 33873316:
                                b = !str3.equals("compile_first") ? (byte) -1 : (byte) 7;
                                break;
                            case 42543983:
                                b = !str3.equals("compile_outer") ? (byte) -1 : (byte) 8;
                                break;
                            case 849998419:
                                b = !str3.equals("prepare_source") ? (byte) -1 : (byte) 9;
                                break;
                            case 1404885743:
                                b = !str3.equals("remap_opcodes") ? (byte) -1 : (byte) 10;
                                break;
                            case 1539252600:
                                b = !str3.equals("prepare_first") ? (byte) -1 : (byte) 11;
                                break;
                            case 1547923267:
                                b = !str3.equals("prepare_outer") ? (byte) -1 : (byte) 12;
                                break;
                            default:
                                b = -1;
                                break;
                        }
                        switch (b) {
                            case Expression.ASSOCIATIVITY_NONE /* 0 */:
                                strJexa = mainActivity.jexa("等待开始", "Waiting");
                                break;
                            case 1:
                                strJexa = mainActivity.jexa("保存文件", "Saving file");
                                break;
                            case 2:
                                strJexa = mainActivity.jexa("完成文件写入", "Finalizing output");
                                break;
                            case Expression.PRECEDENCE_COMPARE /* 3 */:
                                strJexa = mainActivity.jexa("检查输出", "Checking output");
                                break;
                            case 4:
                                strJexa = mainActivity.jexa("读取 Lua 源码", "Reading Lua source");
                                break;
                            case Expression.PRECEDENCE_BXOR /* 5 */:
                                strJexa = mainActivity.jexa("保护内容", "Protecting content");
                                break;
                            case Expression.PRECEDENCE_BAND /* 6 */:
                                strJexa = mainActivity.jexa("编译完成", "Compile completed");
                                break;
                            case Expression.PRECEDENCE_SHIFT /* 7 */:
                                strJexa = mainActivity.jexa("正在编译", "Compiling");
                                break;
                            case 8:
                                strJexa = mainActivity.jexa("生成文件", "Generating file");
                                break;
                            case Expression.PRECEDENCE_ADD /* 9 */:
                                strJexa = mainActivity.jexa("准备编译", "Preparing compile");
                                break;
                            case Expression.PRECEDENCE_MUL /* 10 */:
                                strJexa = mainActivity.jexa("适配游戏格式", "Adapting game format");
                                break;
                            case Expression.PRECEDENCE_UNARY /* 11 */:
                                strJexa = mainActivity.jexa("准备代码", "Preparing code");
                                break;
                            case Expression.PRECEDENCE_POW /* 12 */:
                                strJexa = mainActivity.jexa("加入保护", "Adding protection");
                                break;
                            default:
                                strJexa = mainActivity.jexa("正在处理", "Processing");
                                break;
                        }
                        sb.append(strJexa);
                        String string = sb.toString();
                        String str4 = str;
                        if (!TextUtils.isEmpty(str4)) {
                            string = string + "\n" + str4;
                        }
                        mainActivity.hylq(string + "\n" + mainActivity.jexa("已用时: ", "Elapsed: ") + mainActivity.cevo() + mainActivity.jexa(" 秒", " s"), MainActivity.zova);
                    }
                }
            });
        }
    }

    public final void vexi(LinearLayout linearLayout, String str, final String str2, boolean z) {
        CheckBox checkBox = new CheckBox(this);
        checkBox.setText(str);
        checkBox.setTextSize(13.0f);
        checkBox.setTextColor(yqel);
        checkBox.setButtonTintList(ColorStateList.valueOf(cylo));
        checkBox.setChecked(noqi(str2, z));
        checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: r.lyta
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
                MainActivity mainActivity = this.qvax;
                String str3 = str2;
                MainActivity mainActivity2 = MainActivity.vorn;
                mainActivity.getSharedPreferences("rjtool_preferences", 0).edit().putBoolean(str3, z2).apply();
            }
        });
        linearLayout.addView(checkBox, fury(2, 0));
    }

    /* JADX WARN: Code duplicated, block: B:62:0x009d A[EXC_TOP_SPLITTER, SYNTHETIC] */
    public final PyObject vorn() {
        PyObject pyObject = this.gora;
        if (pyObject != null) {
            return pyObject;
        }
        synchronized (this) {
            try {
                PyObject pyObject2 = this.gora;
                if (pyObject2 != null) {
                    return pyObject2;
                }
                if (!lexa()) {
                    throw new SecurityException("Package integrity check failed");
                }
                InputStream inputStreamOpenRawResource = getResources().openRawResource(R.raw.rjcore);
                try {
                    ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                    try {
                        byte[] bArr = new byte[16384];
                        while (true) {
                            int i = inputStreamOpenRawResource.read(bArr);
                            if (i == -1) {
                                break;
                            }
                            byteArrayOutputStream.write(bArr, 0, i);
                            if (inputStreamOpenRawResource != null) {
                                try {
                                    inputStreamOpenRawResource.close();
                                } catch (Throwable th) {
                                    th.addSuppressed(th);
                                }
                            }
                            throw th;
                        }
                        byte[] byteArray = byteArrayOutputStream.toByteArray();
                        byteArrayOutputStream.close();
                        inputStreamOpenRawResource.close();
                        if (!hirq(byteArray)) {
                            throw new SecurityException("Protected core integrity check failed");
                        }
                        byte[] bArrM2k = C0000G.m2k();
                        if (bArrM2k == null || bArrM2k.length != 32) {
                            throw new SecurityException("Protected core key unavailable");
                        }
                        try {
                            PyObject pyObjectCallAttr = Python.getInstance().getModule("rjloader").callAttr("load", Base64.encodeToString(byteArray, 2), Base64.encodeToString(bArrM2k, 2));
                            this.gora = pyObjectCallAttr;
                            Arrays.fill(bArrM2k, (byte) 0);
                            Arrays.fill(byteArray, (byte) 0);
                            return pyObjectCallAttr;
                        } catch (Throwable th2) {
                            Arrays.fill(bArrM2k, (byte) 0);
                            Arrays.fill(byteArray, (byte) 0);
                            throw th2;
                        }
                    } catch (Throwable th3) {
                        try {
                            byteArrayOutputStream.close();
                        } catch (Throwable th4) {
                            th3.addSuppressed(th4);
                        }
                        throw th3;
                    }
                } catch (Throwable th5) {
                    if (inputStreamOpenRawResource != null) {
                        inputStreamOpenRawResource.close();
                    }
                    throw th5;
                }
            } catch (Throwable th6) {
                throw th6;
            }
        }
    }

    public final void yqel() {
        Button button = this.nxar;
        if (button == null) {
            return;
        }
        button.setEnabled((this.nyxo || this.krif.isEmpty() || !juxa()) ? false : true);
    }

    public final void zemu(String str, String str2) {
        this.fury.addView(ivor(str, 24, yqel, 1));
        TextView textViewIvor = ivor(str2, 13, zova, 0);
        textViewIvor.setPadding(0, lyta(5), 0, lyta(20));
        this.fury.addView(textViewIvor);
    }

    public final LinearLayout zirk() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(lyta(18), lyta(18), lyta(18), lyta(18));
        linearLayout.setBackground(gixu(-1, bexu, 8));
        linearLayout.setElevation(lyta(1));
        return linearLayout;
    }

    public final void zova(String str) {
        this.sylk = 0;
        this.uvex = 1;
        this.juxa.removeCallbacks(this.kevo);
        this.hirq = null;
        this.fury.removeAllViews();
        this.duke.setVisibility(8);
        zemu(jexa("正在验证服务", "Checking service"), jexa("连接授权服务器后才能进入工具箱", "The toolkit opens only after server authorization"));
        boolean zIsEmpty = TextUtils.isEmpty(str);
        LinearLayout linearLayoutZirk = zirk();
        if (zIsEmpty) {
            str = jexa("正在连接授权服务器…", "Connecting to authorization server...");
        }
        TextView textViewIvor = ivor(str, 14, zIsEmpty ? zova : ezur, 0);
        this.fexu = textViewIvor;
        textViewIvor.setLineSpacing(0.0f, 1.15f);
        linearLayoutZirk.addView(this.fexu);
        ProgressBar progressBar = new ProgressBar(this);
        progressBar.setIndeterminate(true);
        progressBar.setIndeterminateTintList(ColorStateList.valueOf(cylo));
        progressBar.setVisibility(zIsEmpty ? 0 : 8);
        linearLayoutZirk.addView(progressBar, fury(16, 8));
        Button buttonFaro = faro(jexa("重新连接", "Retry connection"));
        this.gavn = buttonFaro;
        buttonFaro.setEnabled(true ^ zIsEmpty);
        this.gavn.setOnClickListener(new vexi(this, 2));
        linearLayoutZirk.addView(this.gavn, new LinearLayout.LayoutParams(-1, lyta(46)));
        this.fury.addView(linearLayoutZirk, fury(0, 16));
        twiz();
    }
}
