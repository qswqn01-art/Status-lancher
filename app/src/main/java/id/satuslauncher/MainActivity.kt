package id.satuslauncher

import android.app.*
import android.content.*
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.*
import android.provider.OpenableColumns
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONObject
import id.satuslauncher.engine.MinecraftManifestRepository
import id.satuslauncher.engine.SatusInstaller
import id.satuslauncher.engine.SatusAssetInstaller
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private lateinit var content: LinearLayout
    private var page = "Home"
    private var status: TextView? = null
    private val worker = Executors.newSingleThreadExecutor()
    private val prefs by lazy { getSharedPreferences("satus", MODE_PRIVATE) }
    private val pickMap = mapOf(11 to "mods", 12 to "shaderpacks", 13 to "resourcepacks")
    private val pages = listOf("Home","Versions","Mods","Shaders","Packs","Settings")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(9,13,24)
        window.navigationBarColor = Color.rgb(9,13,24)
        show("Home")
    }
    private fun dp(v:Int) = (v * resources.displayMetrics.density).toInt()
    private fun glass(c:Int = 0x24FFFFFF): GradientDrawable = GradientDrawable().apply {
        cornerRadius = dp(19).toFloat(); setColor(c); setStroke(dp(1),0x55FFFFFF)
    }
    private fun txt(s:String, z:Float=14f, c:Int=Color.WHITE, bold:Boolean=false) = TextView(this).apply {
        text=s; textSize=z; setTextColor(c); if(bold) setTypeface(typeface,Typeface.BOLD)
    }
    private fun btn(s:String, f:()->Unit) = Button(this).apply {
        text=s; isAllCaps=false; textSize=13f; setTextColor(Color.WHITE)
        background=glass(0xFF176B9A.toInt())
        setPadding(dp(14),dp(5),dp(14),dp(5))
        setOnClickListener{f()}
    }
    private fun add(v:View) { content.addView(v,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=dp(8)}) }
    private fun say(s:String) { runOnUiThread { status?.text=s } }
    private fun http(u:String):String {
        val c=URL(u).openConnection() as HttpURLConnection
        c.connectTimeout=15000; c.readTimeout=20000; c.setRequestProperty("User-Agent","SatusLauncher/0.2")
        return try { c.inputStream.bufferedReader().use{it.readText()} } finally { c.disconnect() }
    }
    private fun show(p:String) {
        page=p
        window.statusBarColor=Color.rgb(8,15,29)
        window.navigationBarColor=Color.rgb(8,15,29)
        val root=LinearLayout(this).apply {
            orientation=LinearLayout.VERTICAL
            setPadding(dp(16),dp(12),dp(16),dp(10))
            background=GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF101E38.toInt(),0xFF080F1D.toInt(),0xFF101A31.toInt()))
        }
        val top=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL}
        val brand=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}
        brand.addView(txt("SATUS / JAVA EDITION",10f,0xFF83DFFF.toInt(),true))
        brand.addView(txt("Launcher",25f,Color.WHITE,true))
        top.addView(brand,LinearLayout.LayoutParams(0,-2,1f))
        top.addView(TextView(this).apply {
            text="ALPHA";textSize=10f;gravity=Gravity.CENTER;setTextColor(0xFFBDEEFF.toInt())
            setPadding(dp(12),dp(7),dp(12),dp(7));background=glass(0x332C9FD0)
        })
        root.addView(top)
        root.addView(txt("Your Minecraft library, in one place.",12f,0xFF9EAFCC.toInt()).apply{
            setPadding(0,dp(3),0,dp(12))
        })
        val nav=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
        pages.forEach { item ->
            nav.addView(TextView(this).apply {
                text=item; textSize=11f; gravity=Gravity.CENTER
                setTextColor(if(item==p) 0xFF071525.toInt() else 0xFFD8E6F8.toInt())
                setPadding(dp(13),dp(11),dp(13),dp(11))
                background=glass(if(item==p) 0xFF8BDFFF.toInt() else 0x22FFFFFF)
                setOnClickListener{show(item)}
            },LinearLayout.LayoutParams(-2,dp(42)).apply{marginEnd=dp(6)})
        }
        root.addView(HorizontalScrollView(this).apply{
            isHorizontalScrollBarEnabled=false;addView(nav)
        },LinearLayout.LayoutParams(-1,dp(48)))
        content=LinearLayout(this).apply{
            orientation=LinearLayout.VERTICAL
            setPadding(0,dp(8),0,dp(8))
        }
        root.addView(ScrollView(this).apply{
            addView(content);isFillViewport=true;clipToPadding=false
        },LinearLayout.LayoutParams(-1,0,1f))
        status=txt("●  READY",10f,0xFF82DFFF.toInt(),true).apply{
            setPadding(dp(3),dp(8),0,0)
        }
        root.addView(status)
        setContentView(root)
        when(p) {
            "Home" -> home()
            "Versions" -> versions()
            "Mods" -> catalog("mod")
            "Shaders" -> catalog("shader")
            "Packs" -> catalog("resourcepack")
            "Settings" -> settings()
        }
    }
    private fun card(t:String,b:String) {
        val box=LinearLayout(this).apply{
            orientation=LinearLayout.VERTICAL
            setPadding(dp(16),dp(15),dp(16),dp(15))
            background=glass(0x24FFFFFF)
            elevation=dp(2).toFloat()
        }
        box.addView(txt(t,11f,0xFF86DFFF.toInt(),true))
        box.addView(txt(b,14f,0xFFE4ECFA.toInt()).apply{
            setPadding(0,dp(7),0,0);setLineSpacing(dp(2).toFloat(),1f)
        })
        add(box)
    }
    private fun home() {
        val hero=LinearLayout(this).apply{
            orientation=LinearLayout.VERTICAL
            setPadding(dp(19),dp(20),dp(19),dp(18))
            background=GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF176B9A.toInt(),0xFF243D70.toInt(),0xFF182541.toInt())).apply{
                cornerRadius=dp(25).toFloat()
                setStroke(dp(1),0x668DE5FF)
            }
        }
        hero.addView(txt("MINECRAFT JAVA",11f,0xFFC8F2FF.toInt(),true))
        hero.addView(txt("Build your\nnext world.",29f,Color.WHITE,true).apply{
            setPadding(0,dp(9),0,dp(7))
        })
        hero.addView(txt("A cleaner home for versions, mods and packs.",12f,0xFFE0F5FF.toInt()))
        hero.addView(btn("BROWSE VERSIONS  →"){show("Versions")}.apply{
            setTextColor(0xFF10243A.toInt())
            background=glass(0xFFE3F8FF.toInt())
        })
        add(hero)
        card("QUICK ACCESS","Choose Versions to install official Minecraft files, or open Mods, Shaders and Packs to browse your setup.")
        card("DEVICE PROFILE","Android 15 • ARM64 • 4 GB RAM")
        card("ENGINE PROGRESS","The installer downloads Minecraft client files, libraries and assets. The Android Java runtime, native graphics bridge, account sign-in and internal Play engine are not ready yet.")
        card("STORAGE","Downloaded game data is stored in the app's private external files directory.")
    }
    private fun versions() {
        card("OFFICIAL MINECRAFT VERSIONS","Pilih versi lalu tekan INSTALL FILES. Satus mengunduh client, library artifact, asset index, dan seluruh asset object; ini belum berarti game sudah bisa di-Play.")
        val bar=ProgressBar(this); add(bar)
        worker.execute {
            try {
                val repository = MinecraftManifestRepository()
                val versions = repository.fetchVersions()
                runOnUiThread {
                    content.removeView(bar)
                    for (version in versions.take(40)) {
                        val row=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(12),dp(10),dp(12),dp(10));background=glass(0x20FFFFFF)}
                        row.addView(txt(version.id,16f,Color.WHITE,true))
                        row.addView(txt(version.type.uppercase()+" • "+version.releaseTime.take(10),11f,0xFFB8C8E8.toInt()))
                        row.addView(btn("INSTALL FILES") { installVersion(version.id) })
                        add(row)
                    }
                    say("Loaded "+versions.size+" official versions")
                }
            } catch(e:Exception) { runOnUiThread{content.removeView(bar);card("ERROR",e.message ?: "Mojang request failed")} }
        }
    }

    private fun installVersion(versionId: String) {
        val gameDir = File(getExternalFilesDir(null), "minecraft")
        say("Preparing $versionId ...")
        worker.execute {
            try {
                val repository = MinecraftManifestRepository()
                val version = repository.fetchVersions().firstOrNull { it.id == versionId }
                    ?: throw IllegalStateException("Version not found in Mojang manifest.")
                val plan = repository.resolveInstallPlan(version)
                val installer = SatusInstaller(gameDir) { progress ->
                    say("Core ${progress.completed}/${progress.total}: ${progress.currentFile}")
                }
                installer.installCore(plan)
                val index = plan.assetIndex?.let { File(gameDir, it.path) }
                    ?: throw IllegalStateException("Mojang did not provide an asset index for $versionId.")
                if (!index.isFile) {
                    throw IllegalStateException("Asset index file is missing: ${index.path}")
                }
                SatusAssetInstaller(gameDir) { progress ->
                    say("Assets ${progress.completed}/${progress.total}: ${progress.currentFile}")
                }.install(index)
                say("Files downloaded for $versionId. Java runtime, native libraries, login, and in-app Play are still pending.")
                runOnUiThread {
                    AlertDialog.Builder(this)
                        .setTitle("Download stage complete")
                        .setMessage("Core files and asset objects for $versionId are installed. This version is NOT playable yet: Android Java runtime, native extraction, launch arguments, and account authentication are not integrated.")
                        .setPositiveButton("OK", null).show()
                }
            } catch (e: Exception) {
                say("Install failed: ${e.message}")
                runOnUiThread { AlertDialog.Builder(this).setTitle("Install failed").setMessage(e.message ?: "Unknown error").setPositiveButton("OK", null).show() }
            }
        }
    }
    private fun catalog(kind:String) {
        val name=if(kind=="mod") "MODS" else if(kind=="shader") "SHADERS" else "RESOURCE PACKS"
        card("MODRINTH "+name,"Cari proyek dan unduh file rilis terbaru. Pastikan cocok dengan versi Minecraft dan loader kamu.")
        val input=EditText(this).apply{hint="Search "+name;setSingleLine();setTextColor(Color.WHITE);setHintTextColor(0xFF9EACC5.toInt());background=glass(0x22FFFFFF)}
        add(input)
        add(btn("Search") { search(kind,input.text.toString().trim()) })
        add(btn("Show popular") { search(kind,"") })
        search(kind,"")
    }
    private fun search(kind:String,q:String) {
        val bar=ProgressBar(this); add(bar)
        val facet=URLEncoder.encode("[[\"project_type:"+kind+"\"]]","UTF-8")
        val query=URLEncoder.encode(q,"UTF-8")
        worker.execute {
            try {
                val hits=JSONObject(http("https://api.modrinth.com/v2/search?query="+query+"&facets="+facet+"&limit=20")).getJSONArray("hits")
                runOnUiThread {
                    content.removeView(bar)
                    for(i in 0 until hits.length()) {
                        val h=hits.getJSONObject(i); val id=h.getString("project_id"); val title=h.optString("title")
                        val row=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(12),dp(10),dp(12),dp(10));background=glass(0x20FFFFFF)}
                        row.addView(txt(title,15f,Color.WHITE,true)); row.addView(txt(h.optString("description"),11f,0xFFB8C8E8.toInt()))
                        row.addView(txt("Downloads: "+h.optLong("downloads"),10f,0xFF9DDCFF.toInt()))
                        row.addView(btn("Get latest file") { getFile(id,title) }); add(row)
                    }
                    say(hits.length().toString()+" Modrinth results")
                }
            } catch(e:Exception){runOnUiThread{content.removeView(bar);card("CATALOG ERROR",e.message ?: "Request failed")}}
        }
    }
    private fun getFile(id:String,title:String) {
        say("Loading "+title)
        worker.execute {
            try {
                val a=org.json.JSONArray(http("https://api.modrinth.com/v2/project/"+id+"/version"))
                if(a.length()==0) throw Exception("No releases found")
                val v=a.getJSONObject(0); val fs=v.getJSONArray("files"); var f=fs.getJSONObject(0)
                for(i in 0 until fs.length()) if(fs.getJSONObject(i).optBoolean("primary")) {f=fs.getJSONObject(i);break}
                val url=f.getString("url"); val file=f.getString("filename")
                runOnUiThread {
                    AlertDialog.Builder(this).setTitle("Download "+title)
                        .setMessage("Release: "+v.optString("version_number")+"\nFile: "+file+"\nCheck game version compatibility before installing.")
                        .setNegativeButton("Cancel",null).setPositiveButton("Download"){_,_->download(url,file)}.show()
                }
            } catch(e:Exception){say("Unable to load release: "+e.message)}
        }
    }
    private fun download(url:String,name:String) {
        try {
            val req=DownloadManager.Request(Uri.parse(url)).setTitle(name).setDescription("Satus Launcher")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,"Satus/"+name)
                .setAllowedOverMetered(true).setAllowedOverRoaming(false)
            val id=(getSystemService(DOWNLOAD_SERVICE) as DownloadManager).enqueue(req)
            say("Download queued: "+name+" (#"+id+")")
        } catch(e:Exception){say("Download error: "+e.message)}
    }
    private fun settings() {
        card("MEMORY","Preferensi tersimpan; belum diterapkan ke Minecraft sampai runtime diintegrasikan.")
        val mb=prefs.getInt("ram",1280); val title=txt("RAM allocation: "+mb+" MB",14f,Color.WHITE,true); add(title)
        val seek=SeekBar(this).apply{max=2560;progress=(mb-512).coerceIn(0,2560)}; add(seek)
        seek.setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{
            override fun onProgressChanged(s:SeekBar?,v:Int,u:Boolean){title.text="RAM allocation: "+(512+v)+" MB"}
            override fun onStartTrackingTouch(s:SeekBar?){}
            override fun onStopTrackingTouch(s:SeekBar?){prefs.edit().putInt("ram",512+(s?.progress ?: 768)).apply();say("RAM preference saved")}
        })
        card("RESOLUTION","Preferred game resolution")
        val resolutions=listOf("960 × 540","1280 × 720","1600 × 900","1920 × 1080")
        val sp=Spinner(this).apply{adapter=ArrayAdapter(this@MainActivity,android.R.layout.simple_spinner_dropdown_item,resolutions);setSelection(resolutions.indexOf(prefs.getString("resolution",resolutions[1])).coerceAtLeast(0))}
        sp.onItemSelectedListener=object:AdapterView.OnItemSelectedListener{
            override fun onNothingSelected(p:android.widget.AdapterView<*>?){}
            override fun onItemSelected(p:android.widget.AdapterView<*>?,v:View?,pos:Int,id:Long){prefs.edit().putString("resolution",resolutions[pos]).apply()}
        }; add(sp)
        card("RENDERER","Pilihan disimpan untuk integrasi runtime berikutnya.")
        val renderers=listOf("Auto","GL4ES","Zink","VirGL")
        val rs=Spinner(this).apply{adapter=ArrayAdapter(this@MainActivity,android.R.layout.simple_spinner_dropdown_item,renderers);setSelection(renderers.indexOf(prefs.getString("renderer","Auto")).coerceAtLeast(0))}
        rs.onItemSelectedListener=object:android.widget.AdapterView.OnItemSelectedListener{
            override fun onNothingSelected(p:android.widget.AdapterView<*>?){}
            override fun onItemSelected(p:android.widget.AdapterView<*>?,v:View?,pos:Int,id:Long){prefs.edit().putString("renderer",renderers[pos]).apply()}
        }; add(rs)
        card("IMPORT FILES","Pilih file dari penyimpanan. File disalin ke folder privat aplikasi.")
        add(btn("Import mod .jar"){pick(11)})
        add(btn("Import shader .zip"){pick(12)})
        add(btn("Import resource pack .zip"){pick(13)})
        listOf("mods","shaderpacks","resourcepacks").forEach{kind->card(kind.uppercase(),"Files: "+(folder(kind).listFiles()?.size ?: 0))}
    }
    private fun folder(k:String)=File(getExternalFilesDir(null),k).apply{mkdirs()}
    private fun pick(code:Int){startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply{addCategory(Intent.CATEGORY_OPENABLE);type="*/*"},code)}
    @Deprecated("Deprecated")
    override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){
        super.onActivityResult(requestCode,resultCode,data)
        if(resultCode!=RESULT_OK)return
        val kind=pickMap[requestCode] ?: return; val uri=data?.data ?: return
        try{
            var name="import_"+System.currentTimeMillis()
            contentResolver.query(uri,null,null,null,null)?.use{c->val ix=c.getColumnIndex(OpenableColumns.DISPLAY_NAME);if(ix>=0&&c.moveToFirst())name=c.getString(ix)}
            val out=File(folder(kind),name)
            contentResolver.openInputStream(uri)?.use{input->out.outputStream().use{output->input.copyTo(output)}}
            Toast.makeText(this,"Imported "+name,Toast.LENGTH_LONG).show()
            if(page=="Settings")show("Settings")
        }catch(e:Exception){say("Import failed: "+e.message)}
    }
}
