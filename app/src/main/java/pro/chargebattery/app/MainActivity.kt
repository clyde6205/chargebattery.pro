package pro.chargebattery.app

import android.app.Activity
import android.Manifest
import android.content.pm.PackageManager
import android.app.AlertDialog
import android.content.*
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.WindowManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.BatteryManager
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import com.android.billingclient.api.*
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import org.json.JSONObject
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

class MainActivity : Activity() {
 private val worker = Executors.newSingleThreadExecutor()
 private lateinit var page: LinearLayout
 private lateinit var batteryPercent: TextView
 private lateinit var batteryDetails: TextView
 private lateinit var clockView: TextView
 private var clockTicker: Runnable? = null
 private lateinit var billing: BillingClient
 private var pro = false
 private var torch = false
 private var flashCamera: String? = null
 private var product: ProductDetails? = null
 private var batteryReceiver: BroadcastReceiver? = null
 private val sku = "chargebattery_pro_lifetime_299"

 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  window.statusBarColor = Color.rgb(8,13,23)
  window.navigationBarColor = Color.rgb(8,13,23)
  val shell = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(18),dp(16),dp(18),dp(12)); setBackgroundColor(BG) }
  val header = LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL }
  header.addView(label("CHARGE\nBATTERY.PRO",19f,WHITE,true),LinearLayout.LayoutParams(0,-2,1f))
  header.addView(button("PRO · $2.99") { paywall() })
  shell.addView(header)
  shell.addView(label("SMART PHONE UTILITIES  /  VERSION 1.0",10f,MUTED).apply { setPadding(0,dp(15),0,dp(8)) })
  val nav = LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
  listOf("Battery","Tools","Clock","FX").forEach { name -> nav.addView(button(name) { when(name) { "Battery"->dashboard(); "Tools"->tools(); "Clock"->clock(); else->currency() } },LinearLayout.LayoutParams(0,dp(44),1f).apply { marginEnd=dp(3) }) }
  shell.addView(nav)
  val scroll=ScrollView(this)
  page=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(0,dp(15),0,dp(10)) }
  scroll.addView(page); shell.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
  setContentView(shell)
  findFlash()
  initBilling()
  dashboard()
  registerBatteryUpdates()
 }

 private fun dashboard() {
  stopClockTicker()
  window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
  page.removeAllViews()
  page.addView(label("LIVE BATTERY INTELLIGENCE",11f,ACCENT))
  batteryPercent=label("--%",66f,WHITE,true).apply { gravity=Gravity.CENTER }
  page.addView(batteryPercent,LinearLayout.LayoutParams(-1,dp(160)))
  page.addView(label("DEVICE TELEMETRY",11f,MUTED))
  batteryDetails=label("Reading Android battery sensors…",15f,WHITE)
  page.addView(batteryDetails)
  page.addView(button("Refresh sensor readings") { refreshBattery() })
  page.addView(label("Measurements depend on the sensors exposed by your phone. Unsupported readings are not fabricated.",12f,MUTED))
  refreshBattery()
 }

 private fun refreshBattery() {
  val i=registerReceiver(null,IntentFilter(Intent.ACTION_BATTERY_CHANGED))
  val level=i?.getIntExtra(BatteryManager.EXTRA_LEVEL,-1) ?: -1
  val scale=i?.getIntExtra(BatteryManager.EXTRA_SCALE,100) ?: 100
  val pct=if(level>=0 && scale>0) level*100/scale else -1
  val mv=i?.getIntExtra(BatteryManager.EXTRA_VOLTAGE,Int.MIN_VALUE) ?: Int.MIN_VALUE
  val temp=i?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,Int.MIN_VALUE) ?: Int.MIN_VALUE
  val plug=i?.getIntExtra(BatteryManager.EXTRA_PLUGGED,0) ?: 0
  val health=i?.getIntExtra(BatteryManager.EXTRA_HEALTH,0) ?: 0
  val bm=getSystemService(BATTERY_SERVICE) as BatteryManager
  val microAmps=bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
  val currentMa=BatteryMath.currentMilliamps(microAmps)
  val voltageText=if(mv>0) BatteryMath.voltage(mv) else "Unavailable"
  val temperatureText=if(temp!=Int.MIN_VALUE) String.format(Locale.US,"%.1f °C",BatteryMath.temperatureC(temp)) else "Unavailable"
  val currentText=currentMa?.let { "$it mA" } ?: "Unavailable (not exposed by this phone)"
  val powerText=BatteryMath.powerWatts(mv,microAmps)?.let { String.format(Locale.US,"%.2f W",it) } ?: "Unavailable"
  batteryPercent.text=if(pct in 0..100) "$pct%" else "N/A"
  batteryDetails.text=if(pro) "Voltage       "+voltageText+"\nTemperature   "+temperatureText+"\nCurrent       "+currentText+"\nPower         "+powerText+"\nPower source  "+(if(plug==0) "Battery" else "External power")+"\nHealth        "+healthName(health) else "Power source  "+(if(plug==0) "Battery" else "External power")+"\nUpgrade to Pro for voltage, temperature, current, power and battery-health diagnostics."
 }

 private fun registerBatteryUpdates() {
  batteryReceiver=object:BroadcastReceiver() { override fun onReceive(context:Context?,intent:Intent?) { if(::batteryPercent.isInitialized) refreshBattery() } }
  registerReceiver(batteryReceiver,IntentFilter(Intent.ACTION_BATTERY_CHANGED))
 }

 private fun findFlash() {
  try {
   val cm=getSystemService(CAMERA_SERVICE) as CameraManager
   flashCamera=cm.cameraIdList.firstOrNull { cm.getCameraCharacteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE)==true }
  } catch (_:Exception) { flashCamera=null }
 }

 private fun tools() {
  stopClockTicker()
  window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
  page.removeAllViews()
  page.addView(label("QUICK ACCESS",11f,ACCENT))
  page.addView(label("Torch & sharing",27f,WHITE,true))
  page.addView(label("Use the phone's built-in LED flash or share the official product link.",14f,MUTED))
  page.addView(button(if(torch) "Turn flashlight OFF" else "Turn flashlight ON") { toggleTorch() })
  page.addView(button("Share ChargeBattery.pro") {
   val intent=Intent(Intent.ACTION_SEND).apply { type="text/plain"; putExtra(Intent.EXTRA_TEXT,"ChargeBattery.pro — useful phone tools in one lightweight app. https://chargebattery.pro") }
   startActivity(Intent.createChooser(intent,"Share ChargeBattery.pro"))
  })
  page.addView(button("Show product QR code · Pro") { showQr() })
  page.addView(button("Restore Pro purchase") { restoreProPurchases() })
  page.addView(label("Torch operation is controlled by Android. Another camera app may temporarily prevent access.",12f,MUTED))
 }

 private fun toggleTorch() {
  if(checkSelfPermission(Manifest.permission.CAMERA)!=PackageManager.PERMISSION_GRANTED) { requestPermissions(arrayOf(Manifest.permission.CAMERA),42); return }
  val id=flashCamera ?: run { toast("This device has no supported camera flash"); return }
  try { torch=!torch; (getSystemService(CAMERA_SERVICE) as CameraManager).setTorchMode(id,torch); tools() }
  catch (_:Exception) { torch=false; toast("Flashlight unavailable. Close camera apps and retry.") }
 }

 private fun clock() {
  stopClockTicker()
  window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
  page.removeAllViews()
  page.addView(label("NIGHT DISPLAY",11f,ACCENT))
  val prefs=getSharedPreferences("night_clock",MODE_PRIVATE)
  var is24=prefs.getBoolean("format24",false)
  var locked=prefs.getBoolean("locked",false)
  var size=prefs.getInt("size",42)
  var position=prefs.getInt("position",1).coerceIn(0,2)
  var customPosition=prefs.getBoolean("customPosition",false)
  val stage=FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
  val clockBox=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER }
  clockView=label("",size.toFloat(),Color.WHITE,true).apply { gravity=Gravity.CENTER; setPadding(dp(12),dp(8),dp(12),dp(8)) }
  val date=label("",16f,0xFFB8C5D8.toInt()).apply { gravity=Gravity.CENTER }
  clockBox.addView(clockView)
  clockBox.addView(date)
  val stageParams=FrameLayout.LayoutParams(-2,-2).apply {
   gravity=if(customPosition) Gravity.TOP or Gravity.START else when(position) { 0->Gravity.TOP or Gravity.CENTER_HORIZONTAL; 2->Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL; else->Gravity.CENTER }
   topMargin=if(customPosition) prefs.getInt("clockY",dp(18)) else dp(18)
   leftMargin=if(customPosition) prefs.getInt("clockX",0) else 0
   bottomMargin=dp(18)
  }
  stage.addView(clockBox,stageParams)
  page.addView(stage,LinearLayout.LayoutParams(-1,dp(300)))
  fun redrawPosition() {
   val p=clockBox.layoutParams as FrameLayout.LayoutParams
   p.gravity=if(customPosition) Gravity.TOP or Gravity.START else when(position) { 0->Gravity.TOP or Gravity.CENTER_HORIZONTAL; 2->Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL; else->Gravity.CENTER }
   p.leftMargin=if(customPosition) prefs.getInt("clockX",0) else 0
   p.topMargin=if(customPosition) prefs.getInt("clockY",dp(18)) else dp(18)
   clockBox.layoutParams=p
  }
  var dragX=0f
  var dragY=0f
  var initialX=0
  var initialY=0
  clockBox.setOnTouchListener { view,event ->
   if(locked) {
    if(event.action==android.view.MotionEvent.ACTION_DOWN) toast("Unlock clock position to move it")
    true
   } else when(event.action) {
    android.view.MotionEvent.ACTION_DOWN -> {
     dragX=event.rawX; dragY=event.rawY
     initialX=view.x.toInt(); initialY=view.y.toInt()
     true
    }
    android.view.MotionEvent.ACTION_MOVE -> {
     val lp=view.layoutParams as FrameLayout.LayoutParams
     lp.gravity=Gravity.TOP or Gravity.START
     lp.leftMargin=(initialX+(event.rawX-dragX).toInt()).coerceIn(0,(stage.width-view.width).coerceAtLeast(0))
     lp.topMargin=(initialY+(event.rawY-dragY).toInt()).coerceIn(0,(stage.height-view.height).coerceAtLeast(0))
     view.layoutParams=lp
     true
    }
    android.view.MotionEvent.ACTION_UP -> {
     val lp=view.layoutParams as FrameLayout.LayoutParams
     customPosition=true
     prefs.edit().putBoolean("customPosition",true).putInt("clockX",lp.leftMargin).putInt("clockY",lp.topMargin).apply()
     true
    }
    else -> true
   }
  }
  val tick=object:Runnable { override fun run() {
   if(!::clockView.isInitialized || clockView.parent==null) return
   val now=Date()
   clockView.text=SimpleDateFormat(if(is24) "HH:mm:ss" else "h:mm:ss a",Locale.getDefault()).format(now)
   date.text=SimpleDateFormat("EEEE, d MMMM yyyy",Locale.getDefault()).format(now)
   clockView.postDelayed(this,1000)
  } }
  clockTicker=tick
  clockView.post(tick)
  page.addView(button(if(is24) "Use 12-hour time" else "Use 24-hour time") {
   is24=!is24; prefs.edit().putBoolean("format24",is24).apply()
  })
  page.addView(label("Clock size",13f,MUTED))
  val sizeControl=SeekBar(this).apply { max=88; progress=(size-24).coerceIn(0,88) }
  page.addView(sizeControl)
  sizeControl.setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener {
   override fun onProgressChanged(seek:SeekBar?,progress:Int,fromUser:Boolean) {
    size=24+progress; clockView.textSize=size.toFloat()
    prefs.edit().putInt("size",size).apply()
   }
   override fun onStartTrackingTouch(seek:SeekBar?) {}
   override fun onStopTrackingTouch(seek:SeekBar?) {}
  })
  val positionRow=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER }
  listOf("Top","Center","Bottom").forEachIndexed { index,name ->
   positionRow.addView(button(name) {
    if(!locked) { customPosition=false; position=index; prefs.edit().putBoolean("customPosition",false).putInt("position",position).apply(); redrawPosition() }
    else toast("Unlock clock position to move it")
   },LinearLayout.LayoutParams(0,-2,1f).apply { marginEnd=dp(4) })
  }
  page.addView(positionRow)
  page.addView(label("Or drag the clock anywhere inside the night display.",12f,MUTED))
  page.addView(button("Reset clock position") {
   if(!locked) { customPosition=false; position=1; prefs.edit().putBoolean("customPosition",false).putInt("position",1).remove("clockX").remove("clockY").apply(); redrawPosition() }
   else toast("Unlock clock position to reset it")
  })
  page.addView(button(if(locked) "Unlock clock position" else "Lock clock position") {
   locked=!locked; prefs.edit().putBoolean("locked",locked).apply()
   toast(if(locked) "Clock position locked" else "Clock position unlocked")
  })
  page.addView(button("Toggle immersive clock · Pro") {
   if(!pro) { paywall(); return@button }
   val decor=window.decorView
   decor.systemUiVisibility=if(decor.systemUiVisibility==0) View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY else 0
  })
  page.addView(label("Your local device time and date are displayed. Size, vertical position, lock and 12/24-hour format are saved on this device.",12f,MUTED))
 }

 private fun currency() {
  stopClockTicker()
  window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
  page.removeAllViews()
  page.addView(label("WORLD CURRENCY CONVERTER",11f,ACCENT))
  page.addView(label("Reference exchange rates",25f,WHITE,true))
  val amount=field("Amount","100",false)
  val currencies=listOf("USD","EUR","GBP","JPY","CAD","AUD","CHF","CNY","INR","PHP","BRL","MXN","ZAR","NGN","KES","SGD","NZD","SEK","NOK","DKK","PLN","THB","IDR","MYR","KRW","TRY","AED","SAR","HKD","TWD")
  fun spinner(selected:String)=Spinner(this).apply {
   adapter=ArrayAdapter(this@MainActivity,android.R.layout.simple_spinner_dropdown_item,currencies)
   setSelection(currencies.indexOf(selected).coerceAtLeast(0))
  }
  val from=spinner("USD")
  val to=spinner("EUR")
  page.addView(label("Amount",12f,MUTED)); page.addView(amount)
  page.addView(label("From",12f,MUTED)); page.addView(from)
  page.addView(button("Swap currencies ⇄") {
   val a=from.selectedItemPosition; val b=to.selectedItemPosition
   from.setSelection(b); to.setSelection(a)
  })
  page.addView(label("To",12f,MUTED)); page.addView(to)
  val output=label("Choose currencies and tap Convert.",15f,ACCENT)
  page.addView(button("Convert currency") {
   val n=amount.text.toString().toDoubleOrNull()
   val a=from.selectedItem?.toString() ?: "USD"
   val b=to.selectedItem?.toString() ?: "EUR"
   if(n==null || !n.isFinite() || n<=0) { toast("Enter a valid positive amount"); return@button }
   output.text="Loading latest available reference rate…"
   worker.execute {
    var connection: java.net.HttpURLConnection?=null
    try {
     val url=URL("https://api.frankfurter.app/latest?amount=${n}&from=${a}&to=${b}")
     connection=(url.openConnection() as java.net.HttpURLConnection).apply { connectTimeout=8000; readTimeout=8000; requestMethod="GET" }
     if(connection.responseCode !in 200..299) throw IllegalStateException("HTTP ${connection.responseCode}")
     val data=JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
     val converted=data.getJSONObject("rates").getDouble(b)
     runOnUiThread { output.text=String.format(Locale.getDefault(),"%,.2f %s = %,.2f %s\nReference date: %s",n,a,converted,b,data.optString("date","unknown")) }
    } catch (_:Exception) { runOnUiThread { output.text="Rate unavailable for this currency pair. Check connection and retry." } }
    finally { connection?.disconnect() }
   }
  })
  page.addView(output)
  page.addView(label("Reference rates are not trading quotes. Rates are dated and may not update on weekends or public holidays. If a pair is unsupported, the app reports an error rather than showing a made-up result.",12f,MUTED))
 }

 private fun field(hintText:String,value:String,code:Boolean):EditText = EditText(this).apply {
  hint=hintText; setText(value); setTextColor(WHITE); setHintTextColor(MUTED)
  inputType=if(code) android.text.InputType.TYPE_CLASS_TEXT else android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
  if(code) filters=arrayOf(android.text.InputFilter.LengthFilter(3))
 }

 override fun onRequestPermissionsResult(requestCode:Int,permissions:Array<out String>,grantResults:IntArray) {
  super.onRequestPermissionsResult(requestCode,permissions,grantResults)
  if(requestCode==42 && grantResults.firstOrNull()==PackageManager.PERMISSION_GRANTED) toggleTorch()
  else if(requestCode==42) toast("Camera permission is needed to control the flashlight")
 }

 private fun showQr() {
  if(!pro) { paywall(); return }
  try {
   val matrix=QRCodeWriter().encode("https://chargebattery.pro",BarcodeFormat.QR_CODE,640,640)
   val bmp=Bitmap.createBitmap(640,640,Bitmap.Config.ARGB_8888)
   for(x in 0 until 640) for(y in 0 until 640) bmp.setPixel(x,y,if(matrix[x,y]) Color.BLACK else Color.WHITE)
   val image=ImageView(this).apply { setImageBitmap(bmp); adjustViewBounds=true; setPadding(dp(12),dp(12),dp(12),dp(12)) }
   AlertDialog.Builder(this).setTitle("ChargeBattery.pro QR").setView(image).setPositiveButton("Share link") { _,_ ->
    startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type="text/plain"; putExtra(Intent.EXTRA_TEXT,"https://chargebattery.pro") },"Share product link"))
   }.setNegativeButton("Close",null).show()
  } catch (_:Exception) { toast("QR creation failed") }
 }

 private fun initBilling() {
  billing=BillingClient.newBuilder(this)
   .setListener { result,purchases ->
    if(result.responseCode==BillingClient.BillingResponseCode.OK && purchases!=null) {
     purchases.filter { it.products.contains(sku) && it.purchaseState==Purchase.PurchaseState.PURCHASED }.forEach { purchase ->
      if(!purchase.isAcknowledged) billing.acknowledgePurchase(AcknowledgePurchaseParams.newBuilder().setPurchaseToken(purchase.purchaseToken).build()) { ack ->
       if(ack.responseCode==BillingClient.BillingResponseCode.OK) runOnUiThread { pro=true; refreshBattery(); toast("Lifetime Pro unlocked") }
      } else { pro=true; refreshBattery(); toast("Lifetime Pro unlocked") }
     }
    } else if(result.responseCode!=BillingClient.BillingResponseCode.USER_CANCELED) toast("Purchase not completed")
   }
   .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
   .build()
  billing.startConnection(object:BillingClientStateListener {
   override fun onBillingSetupFinished(result:BillingResult) {
    if(result.responseCode==BillingClient.BillingResponseCode.OK) {
     val query=QueryProductDetailsParams.newBuilder().setProductList(listOf(QueryProductDetailsParams.Product.newBuilder().setProductId(sku).setProductType(BillingClient.ProductType.INAPP).build())).build()
     billing.queryProductDetailsAsync(query) { _,details -> product=details.firstOrNull() }
     billing.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()) { r,items ->
      if(r.responseCode==BillingClient.BillingResponseCode.OK && items.any { it.products.contains(sku) && it.purchaseState==Purchase.PurchaseState.PURCHASED }) pro=true
     }
    }
   }
   override fun onBillingServiceDisconnected() {}
  })
 }

 private fun restoreProPurchases() {
  if(!::billing.isInitialized || !billing.isReady) { toast("Google Play Billing is not ready yet"); return }
  billing.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()) { result,items ->
   runOnUiThread {
    if(result.responseCode==BillingClient.BillingResponseCode.OK && items.any { it.products.contains(sku) && it.purchaseState==Purchase.PurchaseState.PURCHASED }) { pro=true; refreshBattery(); toast("Lifetime Pro restored") }
    else if(result.responseCode==BillingClient.BillingResponseCode.OK) toast("No previous Pro purchase found on this Play account")
    else toast("Could not check purchases. Try again later.")
   }
  }
 }

 private fun paywall() {
  if(pro) { toast("Lifetime Pro is active for this Play account"); return }
  val details=product
  if(details==null) {
   AlertDialog.Builder(this).setTitle("ChargeBattery Pro · $2.99 once")
    .setMessage("Lifetime Pro unlocks advanced battery diagnostics, product QR sharing and immersive night-clock controls. Google Play checkout requires the non-consumable product chargebattery_pro_lifetime_299 to be configured in Play Console.")
    .setPositiveButton("Restore purchases") { _,_ -> restoreProPurchases() }
    .setNegativeButton("Close",null).show()
   return
  }
  val line=BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(details).build()
  billing.launchBillingFlow(this,BillingFlowParams.newBuilder().setProductDetailsParamsList(listOf(line)).build())
 }

 private fun button(textValue:String,action:()->Unit)=Button(this).apply {
  text=textValue; textSize=12f; isAllCaps=false; setTextColor(WHITE); setPadding(dp(14),dp(8),dp(14),dp(8))
  background=GradientDrawable().apply { shape=GradientDrawable.RECTANGLE; cornerRadius=dp(14).toFloat(); setColor(BLUE) }
  elevation=dp(2).toFloat(); setOnClickListener { action() }
 }
 private fun label(value:String,size:Float,color:Int,bold:Boolean=false)=TextView(this).apply {
  text=value; textSize=size; setTextColor(color); if(bold) typeface=android.graphics.Typeface.DEFAULT_BOLD; setPadding(0,dp(8),0,dp(8))
 }
 private fun stopClockTicker() {
  val ticker=clockTicker ?: return
  if(::clockView.isInitialized) clockView.removeCallbacks(ticker)
  clockTicker=null
 }
 private fun dp(n:Int)=(n*resources.displayMetrics.density).toInt()
 private fun toast(s:String)=Toast.makeText(this,s,Toast.LENGTH_SHORT).show()
 private fun healthName(v:Int)=when(v) {
  BatteryManager.BATTERY_HEALTH_GOOD->"Good"
  BatteryManager.BATTERY_HEALTH_OVERHEAT->"Overheating"
  BatteryManager.BATTERY_HEALTH_DEAD->"Dead"
  BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE->"Over-voltage"
  BatteryManager.BATTERY_HEALTH_COLD->"Cold"
  else->"Unknown / unavailable"
 }
 override fun onDestroy() {
  stopClockTicker()
  batteryReceiver?.let { try { unregisterReceiver(it) } catch (_:Exception) {} }
  window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
  if(::billing.isInitialized) billing.endConnection()
  worker.shutdownNow()
  super.onDestroy()
 }
 companion object {
  private const val BG=0xFF080D17.toInt()
  private const val WHITE=Color.WHITE
  private const val MUTED=0xFF9AA8BC.toInt()
  private const val ACCENT=0xFF69D5FF.toInt()
  private const val BLUE=0xFF1C5BA6.toInt()
 }
}
