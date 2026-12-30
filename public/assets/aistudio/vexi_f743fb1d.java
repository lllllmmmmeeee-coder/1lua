package p000r;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.text.TextUtils;
import android.view.View;
import android.widget.ProgressBar;
import cn.rjtool.mobile.MainActivity;
import com.chaquo.python.PyObject;
import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import org.json.JSONObject;
import unluac.decompile.expression.Expression;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class vexi implements View.OnClickListener {
    public final /* synthetic */ int qvax;
    public final /* synthetic */ MainActivity zemu;

    public /* synthetic */ vexi(MainActivity mainActivity, int i) {
        this.qvax = i;
        this.zemu = mainActivity;
    }

    @Override // android.view.View.OnClickListener
    public final void onClick(View view) {
        int i = 0;
        switch (this.qvax) {
            case Expression.ASSOCIATIVITY_NONE /* 0 */:
                MainActivity mainActivity = this.zemu;
                MainActivity mainActivity2 = MainActivity.vorn;
                mainActivity.cylo();
                return;
            case 1:
                MainActivity mainActivity3 = this.zemu;
                MainActivity mainActivity4 = MainActivity.vorn;
                mainActivity3.ezur(0);
                return;
            case 2:
                MainActivity mainActivity5 = this.zemu;
                MainActivity mainActivity6 = MainActivity.vorn;
                mainActivity5.brum(true);
                return;
            case Expression.PRECEDENCE_COMPARE /* 3 */:
                MainActivity mainActivity7 = this.zemu;
                MainActivity mainActivity8 = MainActivity.vorn;
                mainActivity7.aqir();
                return;
            case 4:
                MainActivity mainActivity9 = this.zemu;
                if (mainActivity9.nyxo) {
                    return;
                }
                mainActivity9.aqir();
                return;
            case Expression.PRECEDENCE_BXOR /* 5 */:
                final MainActivity mainActivity10 = this.zemu;
                int i2 = mainActivity10.sylk;
                if (i2 == 0) {
                    return;
                }
                File fileMyvo = MainActivity.myvo(revo.qvax(i2));
                final File[] fileArrListFiles = fileMyvo.listFiles(new FileFilter() { // from class: r.duke
                    @Override // java.io.FileFilter
                    public final boolean accept(File file) {
                        MainActivity mainActivity11 = mainActivity10;
                        MainActivity mainActivity12 = MainActivity.vorn;
                        if (!file.isFile()) {
                            return false;
                        }
                        String lowerCase = file.getName().toLowerCase(Locale.ROOT);
                        int i3 = mainActivity11.sylk;
                        return lowerCase.endsWith((i3 == 1 || i3 == 2) ? ".pak" : ".lua");
                    }
                });
                if (fileArrListFiles == null || fileArrListFiles.length == 0) {
                    StringBuilder sb = new StringBuilder("目录中没有 ");
                    int i3 = mainActivity10.sylk;
                    sb.append((i3 == 1 || i3 == 2) ? ".pak" : ".lua");
                    sb.append(" 文件\n");
                    sb.append(fileMyvo.getAbsolutePath());
                    mainActivity10.hylq(sb.toString(), MainActivity.ezur);
                    return;
                }
                int i4 = mainActivity10.sylk;
                if (i4 == 0) {
                    throw null;
                }
                if (i4 == 3 || i4 == 4) {
                    final String strPyxe = mainActivity10.pyxe();
                    Arrays.sort(fileArrListFiles, new Comparator() { // from class: r.fexu
                        @Override // java.util.Comparator
                        public final int compare(Object obj, Object obj2) {
                            String str = strPyxe;
                            File file = (File) obj;
                            File file2 = (File) obj2;
                            MainActivity mainActivity11 = MainActivity.vorn;
                            if ("name_asc".equals(str)) {
                                return file.getName().compareToIgnoreCase(file2.getName());
                            }
                            int iCompare = Long.compare(file.lastModified(), file2.lastModified());
                            if ("modified_desc".equals(str)) {
                                iCompare = -iCompare;
                            }
                            return iCompare != 0 ? iCompare : file.getName().compareToIgnoreCase(file2.getName());
                        }
                    });
                } else {
                    Arrays.sort(fileArrListFiles, new gavn());
                }
                String[] strArr = new String[fileArrListFiles.length];
                for (int i5 = 0; i5 < fileArrListFiles.length; i5++) {
                    strArr[i5] = fileArrListFiles[i5].getName();
                }
                boolean[] zArr = new boolean[fileArrListFiles.length];
                final ArrayList arrayList = new ArrayList();
                while (i < fileArrListFiles.length) {
                    boolean zContains = mainActivity10.krif.contains(fileArrListFiles[i]);
                    zArr[i] = zContains;
                    if (zContains) {
                        arrayList.add(fileArrListFiles[i]);
                    }
                    i++;
                }
                new AlertDialog.Builder(mainActivity10).setTitle(mainActivity10.qazu(mainActivity10.sylk)).setMultiChoiceItems(strArr, zArr, new DialogInterface.OnMultiChoiceClickListener() { // from class: r.hirq
                    @Override // android.content.DialogInterface.OnMultiChoiceClickListener
                    public final void onClick(DialogInterface dialogInterface, int i6, boolean z) {
                        ArrayList arrayList2 = arrayList;
                        File[] fileArr = fileArrListFiles;
                        MainActivity mainActivity11 = MainActivity.vorn;
                        if (z && !arrayList2.contains(fileArr[i6])) {
                            arrayList2.add(fileArr[i6]);
                        }
                        if (z) {
                            return;
                        }
                        arrayList2.remove(fileArr[i6]);
                    }
                }).setPositiveButton("确定", new DialogInterface.OnClickListener() { // from class: r.juxa
                    @Override // android.content.DialogInterface.OnClickListener
                    public final void onClick(DialogInterface dialogInterface, int i6) {
                        MainActivity mainActivity11 = mainActivity10;
                        ArrayList arrayList2 = mainActivity11.krif;
                        arrayList2.clear();
                        for (File file : fileArrListFiles) {
                            if (arrayList.contains(file)) {
                                arrayList2.add(file);
                            }
                        }
                        mainActivity11.brum.setText(mainActivity11.kevo());
                        mainActivity11.yqel();
                    }
                }).setNegativeButton("取消", (DialogInterface.OnClickListener) null).show();
                return;
            default:
                final MainActivity mainActivity11 = this.zemu;
                if (!mainActivity11.pluq || mainActivity11.nyxo || mainActivity11.sylk == 0) {
                    return;
                }
                if (!mainActivity11.lexa()) {
                    mainActivity11.pluq = false;
                    mainActivity11.zova(mainActivity11.jexa("安装包完整性校验失败", "Package integrity check failed"));
                    return;
                }
                mainActivity11.nyxo = true;
                mainActivity11.mxel = System.nanoTime();
                mainActivity11.myra = 0L;
                mainActivity11.noqi = 0L;
                mainActivity11.orpv = 1;
                mainActivity11.pyxe = 1;
                mainActivity11.yqel();
                mainActivity11.qafo.setIndeterminate(true);
                mainActivity11.qafo.setVisibility(0);
                mainActivity11.hylq(mainActivity11.jexa("正在启动处理任务…", "Starting task..."), MainActivity.zova);
                final int i6 = mainActivity11.sylk;
                final ArrayList arrayList2 = new ArrayList(mainActivity11.krif);
                final int i7 = mainActivity11.getSharedPreferences("rjtool_preferences", 0).getInt("lua_obfuscation_strength", 60);
                boolean z = i6 == 3;
                final boolean z2 = mainActivity11.getSharedPreferences("rjtool_preferences", 0).getBoolean("lua_decompile_tolerant", true);
                String string = "{}";
                if (i6 == 4) {
                    JSONObject jSONObject = new JSONObject();
                    try {
                        jSONObject.put("first_layer", mainActivity11.orpv("lua_first_layer_strength", 60));
                        jSONObject.put("strings", mainActivity11.orpv("lua_string_strength", 60));
                        jSONObject.put("payload", mainActivity11.noqi("lua_payload_protection", false));
                        jSONObject.put("traps", mainActivity11.noqi("lua_control_flow_traps", true));
                        jSONObject.put("padding", mainActivity11.orpv("lua_decoy_padding", 0));
                        jSONObject.put("protected_jumps", mainActivity11.noqi("lua_protected_jumps", false));
                        string = jSONObject.toString();
                    } catch (Exception unused) {
                    }
                }
                final String str = string;
                final boolean z3 = i6 == 1 && mainActivity11.getSharedPreferences("rjtool_preferences", 0).getBoolean("pak_lua_only", false);
                final boolean z4 = i6 == 1 && mainActivity11.getSharedPreferences("rjtool_preferences", 0).getBoolean("pak_decompile_lua", false);
                SharedPreferences sharedPreferences = mainActivity11.getSharedPreferences("rjtool_preferences", 0);
                if (i6 == 2 && sharedPreferences.getBoolean("pak_custom_index", false)) {
                    i = 1;
                }
                String string2 = i != 0 ? sharedPreferences.getString("pak_custom_mode", "index") : "";
                final String str2 = ("index".equals(string2) || "edited".equals(string2)) ? string2 : i != 0 ? "index" : "";
                final boolean z5 = z;
                mainActivity11.qvax.execute(new Runnable() { // from class: r.brum
                    /* JADX WARN: Multi-variable type inference failed */
                    /* JADX WARN: Type inference failed for: r17v1 */
                    /* JADX WARN: Type inference failed for: r17v16, types: [boolean] */
                    /* JADX WARN: Type inference failed for: r17v2 */
                    /* JADX WARN: Type inference failed for: r17v3 */
                    /* JADX WARN: Type inference failed for: r17v4 */
                    /* JADX WARN: Type inference failed for: r17v6 */
                    /* JADX WARN: Type inference failed for: r18v0 */
                    /* JADX WARN: Type inference failed for: r18v1 */
                    /* JADX WARN: Type inference failed for: r18v17 */
                    /* JADX WARN: Type inference failed for: r18v18 */
                    /* JADX WARN: Type inference failed for: r18v3, types: [java.io.File] */
                    /* JADX WARN: Type inference failed for: r18v4, types: [java.io.File] */
                    /* JADX WARN: Type inference failed for: r18v6 */
                    /* JADX WARN: Type inference failed for: r18v7 */
                    @Override // java.lang.Runnable
                    public final void run() throws Throwable {
                        ?? r18;
                        ?? r19;
                        ?? Equals;
                        int iOptInt;
                        String absolutePath;
                        File file;
                        String str3;
                        int i8;
                        ArrayList arrayList3;
                        String str4;
                        String str5;
                        File file2;
                        JSONObject jSONObjectQafo;
                        final MainActivity mainActivity12 = mainActivity11;
                        int i9 = i6;
                        ArrayList arrayList4 = arrayList2;
                        int i10 = i7;
                        boolean z6 = z5;
                        boolean z7 = z2;
                        String str6 = str;
                        boolean z8 = z3;
                        boolean z9 = z4;
                        String str7 = str2;
                        MainActivity mainActivity13 = MainActivity.vorn;
                        File file3 = new File(mainActivity12.getCacheDir(), "jobs/job_" + System.currentTimeMillis());
                        file3.mkdirs();
                        final StringBuilder sb2 = new StringBuilder();
                        try {
                            try {
                                MainActivity.duke();
                                if (i9 == 2 && (Equals = "index".equals(str7)) != 0) {
                                    final String strJexa = mainActivity12.jexa("正在准备自定义包装…", "Preparing custom packaging...");
                                    mainActivity12.runOnUiThread(new Runnable() { // from class: r.noqi
                                        @Override // java.lang.Runnable
                                        public final void run() {
                                            MainActivity mainActivity14 = mainActivity12;
                                            if (mainActivity14.nyxo) {
                                                mainActivity14.qafo.setIndeterminate(true);
                                                mainActivity14.hylq(strJexa + "\n已用时: " + mainActivity14.cevo() + " 秒", MainActivity.zova);
                                            }
                                        }
                                    });
                                    mainActivity12.nxar();
                                }
                                final String strJexa2 = mainActivity12.jexa("正在初始化处理引擎…", "Initializing engine...");
                                mainActivity12.runOnUiThread(new Runnable() { // from class: r.noqi
                                    @Override // java.lang.Runnable
                                    public final void run() {
                                        MainActivity mainActivity14 = mainActivity12;
                                        if (mainActivity14.nyxo) {
                                            mainActivity14.qafo.setIndeterminate(true);
                                            mainActivity14.hylq(strJexa2 + "\n已用时: " + mainActivity14.cevo() + " 秒", MainActivity.zova);
                                        }
                                    }
                                });
                                PyObject pyObjectVorn = mainActivity12.vorn();
                                File file4 = new File(file3, "temp");
                                file4.mkdirs();
                                String str8 = "\n";
                                try {
                                    try {
                                        if (i9 == 1) {
                                            try {
                                                try {
                                                    File fileMyvo2 = MainActivity.myvo("PAK_UNPACK");
                                                    mainActivity12.pyxe = arrayList4.size();
                                                    int size = arrayList4.size();
                                                    iOptInt = 0;
                                                    int i11 = 0;
                                                    int i12 = 0;
                                                    while (i12 < size) {
                                                        Object obj = arrayList4.get(i12);
                                                        i12++;
                                                        File file5 = (File) obj;
                                                        i11++;
                                                        try {
                                                            mainActivity12.orpv = i11;
                                                            File file6 = file3;
                                                            String name = file5.getName();
                                                            int i13 = size;
                                                            int iLastIndexOf = name.lastIndexOf(46);
                                                            if (iLastIndexOf > 0) {
                                                                name = name.substring(0, iLastIndexOf);
                                                            }
                                                            File file7 = new File(fileMyvo2, name);
                                                            if (!file7.isDirectory() && !file7.mkdirs()) {
                                                                throw new IOException("无法创建输出目录: " + file7.getAbsolutePath());
                                                            }
                                                            final String str9 = mainActivity12.jexa("正在解包 ", "Unpacking ") + i11 + "/" + arrayList4.size() + "  " + file5.getName();
                                                            mainActivity12.runOnUiThread(new Runnable() { // from class: r.noqi
                                                                @Override // java.lang.Runnable
                                                                public final void run() {
                                                                    MainActivity mainActivity14 = mainActivity12;
                                                                    if (mainActivity14.nyxo) {
                                                                        mainActivity14.qafo.setIndeterminate(true);
                                                                        mainActivity14.hylq(str9 + "\n已用时: " + mainActivity14.cevo() + " 秒", MainActivity.zova);
                                                                    }
                                                                }
                                                            });
                                                            JSONObject jSONObjectQafo2 = MainActivity.qafo(pyObjectVorn, "android_unpack_pak", sb2, file5.getAbsolutePath(), file7.getAbsolutePath(), Boolean.valueOf(z8), Boolean.valueOf(z9), file4.getAbsolutePath(), Boolean.valueOf(z7));
                                                            iOptInt += jSONObjectQafo2.optInt("count", 0);
                                                            String strOptString = jSONObjectQafo2.optString("message");
                                                            if (!TextUtils.isEmpty(strOptString)) {
                                                                if (sb2.length() > 0) {
                                                                    sb2.append("\n");
                                                                }
                                                                sb2.append(strOptString);
                                                            }
                                                            file3 = file6;
                                                            size = i13;
                                                            file4 = file4;
                                                        } catch (Exception e) {
                                                            e = e;
                                                            Equals = file3;
                                                            r19 = Equals;
                                                            final String strXaru = MainActivity.xaru(e);
                                                            final int i14 = 1;
                                                            mainActivity12.runOnUiThread(new Runnable() { // from class: r.lumz
                                                                @Override // java.lang.Runnable
                                                                public final void run() {
                                                                    switch (i14) {
                                                                        case Expression.ASSOCIATIVITY_NONE /* 0 */:
                                                                            MainActivity mainActivity14 = mainActivity12;
                                                                            String str10 = strXaru;
                                                                            StringBuilder sb3 = sb2;
                                                                            MainActivity mainActivity15 = MainActivity.vorn;
                                                                            mainActivity14.getClass();
                                                                            mainActivity14.fexu(true, str10, sb3.toString());
                                                                            break;
                                                                        default:
                                                                            MainActivity mainActivity16 = mainActivity12;
                                                                            String str11 = strXaru;
                                                                            StringBuilder sb4 = sb2;
                                                                            MainActivity mainActivity17 = MainActivity.vorn;
                                                                            mainActivity16.getClass();
                                                                            mainActivity16.fexu(false, str11, sb4.toString());
                                                                            break;
                                                                    }
                                                                }
                                                            });
                                                            tyqa.qvax(r19);
                                                        }
                                                    }
                                                    absolutePath = fileMyvo2.getAbsolutePath();
                                                    file = file3;
                                                } catch (Exception e2) {
                                                    e = e2;
                                                    Equals = file3;
                                                }
                                            } catch (Throwable th) {
                                                th = th;
                                                Equals = file3;
                                                r18 = Equals;
                                                tyqa.qvax(r18);
                                                throw th;
                                            }
                                        } else {
                                            File file8 = file3;
                                            File file9 = file4;
                                            if (i9 == 2) {
                                                File fileMyvo3 = MainActivity.myvo("EDITTED");
                                                File fileMyvo4 = MainActivity.myvo("RESULT_PAK");
                                                String absolutePath2 = "index".equals(str7) ? MainActivity.myvo("index.csv").getAbsolutePath() : "";
                                                int size2 = arrayList4.size();
                                                int i15 = 0;
                                                final int i16 = 0;
                                                while (i15 < size2) {
                                                    int i17 = i15 + 1;
                                                    File file10 = (File) arrayList4.get(i15);
                                                    int i18 = i16 + 1;
                                                    final String strJexa3 = mainActivity12.jexa("正在打包", "Repacking");
                                                    final int size3 = arrayList4.size();
                                                    final String name2 = file10.getName();
                                                    PyObject pyObject = pyObjectVorn;
                                                    File file11 = file8;
                                                    int i19 = size2;
                                                    mainActivity12.runOnUiThread(new Runnable() { // from class: r.myra
                                                        @Override // java.lang.Runnable
                                                        public final void run() {
                                                            MainActivity mainActivity14 = mainActivity12;
                                                            if (mainActivity14.nyxo) {
                                                                ProgressBar progressBar = mainActivity14.qafo;
                                                                int i20 = size3;
                                                                progressBar.setIndeterminate(i20 <= 0);
                                                                int i21 = i16;
                                                                if (i20 > 0) {
                                                                    mainActivity14.qafo.setMax(i20);
                                                                    mainActivity14.qafo.setProgress(i21);
                                                                }
                                                                String str10 = strJexa3 + ": " + i21 + "/" + i20;
                                                                String str11 = name2;
                                                                if (!TextUtils.isEmpty(str11)) {
                                                                    str10 = str10 + "\n" + str11;
                                                                }
                                                                mainActivity14.hylq(str10 + "\n已用时: " + mainActivity14.cevo() + " 秒", MainActivity.zova);
                                                            }
                                                        }
                                                    });
                                                    MainActivity.qafo(pyObject, "android_repack_pak", sb2, file10.getAbsolutePath(), fileMyvo3.getAbsolutePath(), new File(fileMyvo4, file10.getName()).getAbsolutePath(), absolutePath2, str7);
                                                    final String strJexa4 = mainActivity12.jexa("正在打包", "Repacking");
                                                    final int size4 = arrayList4.size();
                                                    final String name3 = file10.getName();
                                                    i16 = i18;
                                                    mainActivity12.runOnUiThread(new Runnable() { // from class: r.myra
                                                        @Override // java.lang.Runnable
                                                        public final void run() {
                                                            MainActivity mainActivity14 = mainActivity12;
                                                            if (mainActivity14.nyxo) {
                                                                ProgressBar progressBar = mainActivity14.qafo;
                                                                int i20 = size4;
                                                                progressBar.setIndeterminate(i20 <= 0);
                                                                int i21 = i16;
                                                                if (i20 > 0) {
                                                                    mainActivity14.qafo.setMax(i20);
                                                                    mainActivity14.qafo.setProgress(i21);
                                                                }
                                                                String str10 = strJexa4 + ": " + i21 + "/" + i20;
                                                                String str11 = name3;
                                                                if (!TextUtils.isEmpty(str11)) {
                                                                    str10 = str10 + "\n" + str11;
                                                                }
                                                                mainActivity14.hylq(str10 + "\n已用时: " + mainActivity14.cevo() + " 秒", MainActivity.zova);
                                                            }
                                                        }
                                                    });
                                                    pyObjectVorn = pyObject;
                                                    i15 = i17;
                                                    size2 = i19;
                                                    file8 = file11;
                                                }
                                                file = file8;
                                                iOptInt = arrayList4.size();
                                                absolutePath = fileMyvo4.getAbsolutePath();
                                            } else {
                                                boolean z10 = z7;
                                                file = file8;
                                                File fileMyvo5 = MainActivity.myvo(revo.zemu(i9));
                                                int size5 = arrayList4.size();
                                                int i20 = 0;
                                                final int i21 = 0;
                                                while (i20 < size5) {
                                                    int i22 = i20 + 1;
                                                    File file12 = (File) arrayList4.get(i20);
                                                    int i23 = i21 + 1;
                                                    if (i9 == 3) {
                                                        final String strJexa5 = mainActivity12.jexa("正在反编译", "Decompiling");
                                                        String str10 = str8;
                                                        final int size6 = arrayList4.size();
                                                        final String name4 = file12.getName();
                                                        str3 = "正在反编译";
                                                        arrayList3 = arrayList4;
                                                        str4 = str10;
                                                        i8 = 3;
                                                        mainActivity12.runOnUiThread(new Runnable() { // from class: r.myra
                                                            @Override // java.lang.Runnable
                                                            public final void run() {
                                                                MainActivity mainActivity14 = mainActivity12;
                                                                if (mainActivity14.nyxo) {
                                                                    ProgressBar progressBar = mainActivity14.qafo;
                                                                    int i24 = size6;
                                                                    progressBar.setIndeterminate(i24 <= 0);
                                                                    int i25 = i21;
                                                                    if (i24 > 0) {
                                                                        mainActivity14.qafo.setMax(i24);
                                                                        mainActivity14.qafo.setProgress(i25);
                                                                    }
                                                                    String str11 = strJexa5 + ": " + i25 + "/" + i24;
                                                                    String str12 = name4;
                                                                    if (!TextUtils.isEmpty(str12)) {
                                                                        str11 = str11 + "\n" + str12;
                                                                    }
                                                                    mainActivity14.hylq(str11 + "\n已用时: " + mainActivity14.cevo() + " 秒", MainActivity.zova);
                                                                }
                                                            }
                                                        });
                                                    } else {
                                                        str3 = "正在反编译";
                                                        i8 = 3;
                                                        arrayList3 = arrayList4;
                                                        str4 = str8;
                                                        mainActivity12.qazu = i23;
                                                        mainActivity12.revo = arrayList3.size();
                                                        mainActivity12.uvex(file12.getName(), "queued", 0);
                                                    }
                                                    File file13 = new File(fileMyvo5, file12.getName());
                                                    if (i9 == i8) {
                                                        jSONObjectQafo = MainActivity.qafo(pyObjectVorn, "android_decompile_lua", sb2, file12.getAbsolutePath(), file13.getAbsolutePath(), file9.getAbsolutePath(), Boolean.valueOf(z6), Boolean.valueOf(z10));
                                                        str5 = str6;
                                                        file2 = file9;
                                                    } else {
                                                        str5 = str6;
                                                        file2 = file9;
                                                        jSONObjectQafo = MainActivity.qafo(pyObjectVorn, "android_compile_lua", sb2, file12.getAbsolutePath(), file13.getAbsolutePath(), new File(file2, String.valueOf(i23)).getAbsolutePath(), mainActivity12.getApplicationInfo().nativeLibraryDir + "/libluac.so", Integer.valueOf(i10), str5);
                                                    }
                                                    String strOptString2 = jSONObjectQafo.optString("message");
                                                    if (!TextUtils.isEmpty(strOptString2)) {
                                                        if (sb2.length() > 0) {
                                                            sb2.append(str4);
                                                        }
                                                        sb2.append(strOptString2);
                                                    }
                                                    if (i9 == 3) {
                                                        final String strJexa6 = mainActivity12.jexa(str3, "Decompiling");
                                                        final int size7 = arrayList3.size();
                                                        final String name5 = file12.getName();
                                                        i21 = i23;
                                                        mainActivity12.runOnUiThread(new Runnable() { // from class: r.myra
                                                            @Override // java.lang.Runnable
                                                            public final void run() {
                                                                MainActivity mainActivity14 = mainActivity12;
                                                                if (mainActivity14.nyxo) {
                                                                    ProgressBar progressBar = mainActivity14.qafo;
                                                                    int i24 = size7;
                                                                    progressBar.setIndeterminate(i24 <= 0);
                                                                    int i25 = i21;
                                                                    if (i24 > 0) {
                                                                        mainActivity14.qafo.setMax(i24);
                                                                        mainActivity14.qafo.setProgress(i25);
                                                                    }
                                                                    String str11 = strJexa6 + ": " + i25 + "/" + i24;
                                                                    String str12 = name5;
                                                                    if (!TextUtils.isEmpty(str12)) {
                                                                        str11 = str11 + "\n" + str12;
                                                                    }
                                                                    mainActivity14.hylq(str11 + "\n已用时: " + mainActivity14.cevo() + " 秒", MainActivity.zova);
                                                                }
                                                            }
                                                        });
                                                    } else {
                                                        i21 = i23;
                                                    }
                                                    str8 = str4;
                                                    str6 = str5;
                                                    i20 = i22;
                                                    arrayList4 = arrayList3;
                                                    fileMyvo5 = fileMyvo5;
                                                    size5 = size5;
                                                    file9 = file2;
                                                    z10 = z10;
                                                }
                                                absolutePath = fileMyvo5.getAbsolutePath();
                                                iOptInt = arrayList4.size();
                                            }
                                        }
                                        final String str11 = mainActivity12.jexa("处理完成，共输出 ", "Completed, ") + iOptInt + mainActivity12.jexa(" 个文件\n目录: ", " files\nDirectory: ") + absolutePath + mainActivity12.jexa("\n用时: ", "\nElapsed: ") + mainActivity12.cevo() + mainActivity12.jexa(" 秒", " s");
                                        final int i24 = 0;
                                        mainActivity12.runOnUiThread(new Runnable() { // from class: r.lumz
                                            @Override // java.lang.Runnable
                                            public final void run() {
                                                switch (i24) {
                                                    case Expression.ASSOCIATIVITY_NONE /* 0 */:
                                                        MainActivity mainActivity14 = mainActivity12;
                                                        String str12 = str11;
                                                        StringBuilder sb3 = sb2;
                                                        MainActivity mainActivity15 = MainActivity.vorn;
                                                        mainActivity14.getClass();
                                                        mainActivity14.fexu(true, str12, sb3.toString());
                                                        break;
                                                    default:
                                                        MainActivity mainActivity16 = mainActivity12;
                                                        String str13 = str11;
                                                        StringBuilder sb4 = sb2;
                                                        MainActivity mainActivity17 = MainActivity.vorn;
                                                        mainActivity16.getClass();
                                                        mainActivity16.fexu(false, str13, sb4.toString());
                                                        break;
                                                }
                                            }
                                        });
                                        tyqa.qvax(file);
                                    } catch (Exception e3) {
                                        e = e3;
                                        r19 = file;
                                        final String strXaru2 = MainActivity.xaru(e);
                                        final int i110 = 1;
                                        mainActivity12.runOnUiThread(new Runnable() { // from class: r.lumz
                                            @Override // java.lang.Runnable
                                            public final void run() {
                                                switch (i110) {
                                                    case Expression.ASSOCIATIVITY_NONE /* 0 */:
                                                        MainActivity mainActivity14 = mainActivity12;
                                                        String str12 = strXaru2;
                                                        StringBuilder sb3 = sb2;
                                                        MainActivity mainActivity15 = MainActivity.vorn;
                                                        mainActivity14.getClass();
                                                        mainActivity14.fexu(true, str12, sb3.toString());
                                                        break;
                                                    default:
                                                        MainActivity mainActivity16 = mainActivity12;
                                                        String str13 = strXaru2;
                                                        StringBuilder sb4 = sb2;
                                                        MainActivity mainActivity17 = MainActivity.vorn;
                                                        mainActivity16.getClass();
                                                        mainActivity16.fexu(false, str13, sb4.toString());
                                                        break;
                                                }
                                            }
                                        });
                                        tyqa.qvax(r19);
                                    }
                                } catch (Exception e4) {
                                    e = e4;
                                } catch (Throwable th2) {
                                    th = th2;
                                }
                            } catch (Throwable th3) {
                                th = th3;
                                r18 = r19;
                            }
                        } catch (Exception e5) {
                            e = e5;
                            r19 = file3;
                        } catch (Throwable th4) {
                            th = th4;
                            r18 = file3;
                        }
                    }
                });
                return;
        }
    }
}
