package com.personal.dialerredirect

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject

private val GoogleBlue = Color(0xFF1A73E8)
private val AppBg = Color(0xFFF8F9FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DialerApp() }
    }
}

data class CallLogItem(val entered: String, val destination: String, val time: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialerApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("dialer_prefs", 0) }
    var destination by rememberSaveable { mutableStateOf(prefs.getString("destination", "0388496505") ?: "0388496505") }
    var entered by rememberSaveable { mutableStateOf("") }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var confirmCall by remember { mutableStateOf(false) }
    var permissionPending by remember { mutableStateOf(false) }
    var logs by remember { mutableStateOf(loadLogs(prefs.getString("history", "[]") ?: "[]")) }

    fun saveLog(item: CallLogItem) {
        logs = listOf(item) + logs
        val arr = JSONArray()
        logs.take(100).forEach {
            arr.put(JSONObject().put("entered", it.entered).put("destination", it.destination).put("time", it.time))
        }
        prefs.edit().putString("history", arr.toString()).apply()
    }

    fun placeRealCall() {
        val target = destination.filter { it.isDigit() || it == '+' }
        if (target.isBlank()) return
        val callIntent = Intent(Intent.ACTION_CALL, Uri.fromParts("tel", target, null))
        try {
            context.startActivity(callIntent)
            saveLog(CallLogItem(entered.ifBlank { "(không nhập số)" }, target, java.text.DateFormat.getDateTimeInstance().format(java.util.Date())))
            entered = ""
        } catch (_: SecurityException) {
            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", target, null))
            context.startActivity(dialIntent)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionPending = false
        if (granted) placeRealCall()
        else {
            val target = destination.filter { it.isDigit() || it == '+' }
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", target, null)))
        }
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = GoogleBlue, background = AppBg)) {
        Scaffold(
            containerColor = AppBg,
            topBar = {
                TopAppBar(
                    title = { Text("Điện thoại", fontWeight = FontWeight.SemiBold) },
                    actions = { Text("Chuyển hướng minh bạch", modifier = Modifier.padding(end = 16.dp), color = GoogleBlue, fontSize = 11.sp) }
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Icon(Icons.Default.Keyboard, null) }, label = { Text("Bàn phím") })
                    NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Icon(Icons.Default.History, null) }, label = { Text("Gần đây") })
                    NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Cài đặt") })
                }
            }
        ) { padding ->
            when (tab) {
                0 -> Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(26.dp))
                    Text(if (entered.isBlank()) "Nhập số điện thoại" else entered, fontSize = 30.sp, color = Color(0xFF202124), textAlign = TextAlign.Center, maxLines = 2)
                    Text("Số thực tế sẽ gọi: $destination", color = GoogleBlue, fontSize = 13.sp, modifier = Modifier.padding(top = 10.dp))
                    Spacer(Modifier.height(24.dp))
                    val keys = listOf("1" to "", "2" to "ABC", "3" to "DEF", "4" to "GHI", "5" to "JKL", "6" to "MNO", "7" to "PQRS", "8" to "TUV", "9" to "WXYZ", "*" to "", "0" to "+", "#" to "")
                    keys.chunked(3).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            row.forEach { (digit, letters) ->
                                Column(Modifier.weight(1f).padding(vertical = 5.dp).clickable { entered += digit }, horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(Modifier.size(72.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) { Text(digit, fontSize = 28.sp, color = Color(0xFF202124)) }
                                    Text(letters, fontSize = 9.sp, color = Color.Gray, modifier = Modifier.padding(top = 2.dp))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Spacer(Modifier.width(64.dp))
                        FilledIconButton(onClick = { confirmCall = true }, modifier = Modifier.size(66.dp), colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFF34A853))) {
                            Icon(Icons.Default.Call, contentDescription = "Gọi", tint = Color.White, modifier = Modifier.size(30.dp))
                        }
                        Box(Modifier.width(64.dp).height(56.dp), contentAlignment = Alignment.Center) {
                            IconButton(onClick = { if (entered.isNotEmpty()) entered = entered.dropLast(1) }) { Icon(Icons.Default.Backspace, contentDescription = "Xóa") }
                        }
                    }
                    Text("Cuộc gọi sẽ được thực hiện tới số đích đã lưu sau khi bạn xác nhận.", fontSize = 11.sp, color = Color.Gray, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 14.dp))
                }
                1 -> Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
                    Text("Cuộc gọi gần đây", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(12.dp))
                    if (logs.isEmpty()) Text("Chưa có lịch sử cuộc gọi", color = Color.Gray)
                    LazyColumn {
                        items(logs) { item ->
                            Card(Modifier.fillMaxWidth().padding(vertical = 5.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                Column(Modifier.padding(14.dp)) {
                                    Text("Bạn nhập: ${item.entered}", fontWeight = FontWeight.Medium)
                                    Text("Số đích đã gọi: ${item.destination}", color = GoogleBlue)
                                    Text(item.time, color = Color.Gray, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
                else -> Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
                    Text("Cài đặt chuyển hướng", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(18.dp))
                    Text("Số điện thoại đích", fontWeight = FontWeight.Medium)
                    OutlinedTextField(value = destination, onValueChange = { destination = it.filter { c -> c.isDigit() || c == '+' }.take(16) }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Ví dụ: 0388496505") })
                    Spacer(Modifier.height(8.dp))
                    Text("Mọi cuộc gọi bắt đầu từ ứng dụng này sẽ được gọi tới số đích trên. Màn hình xác nhận luôn hiển thị cả số bạn nhập và số thực tế.", color = Color.Gray, fontSize = 13.sp)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { prefs.edit().putString("destination", destination).apply() }, modifier = Modifier.fillMaxWidth(), enabled = destination.filter { it.isDigit() }.length >= 8) { Text("Lưu số đích") }
                }
            }
        }

        if (confirmCall) {
            AlertDialog(
                onDismissRequest = { confirmCall = false },
                title = { Text("Xác nhận cuộc gọi") },
                text = {
                    Column {
                        Text("Số bạn đã nhập: ${entered.ifBlank { "(chưa nhập)" }}")
                        Spacer(Modifier.height(6.dp))
                        Text("Số sẽ được gọi thực tế: $destination", color = GoogleBlue, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("Nhấn Gọi để thực hiện cuộc gọi thật qua SIM.", fontSize = 13.sp)
                    }
                },
                confirmButton = { TextButton(onClick = {
                    confirmCall = false
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) placeRealCall()
                    else permissionLauncher.launch(Manifest.permission.CALL_PHONE)
                }) { Text("Gọi") } },
                dismissButton = { TextButton(onClick = { confirmCall = false }) { Text("Hủy") } }
            )
        }
    }
}

private fun loadLogs(raw: String): List<CallLogItem> = try {
    val arr = JSONArray(raw)
    (0 until arr.length()).map { i ->
        val obj = arr.getJSONObject(i)
        CallLogItem(obj.optString("entered"), obj.optString("destination"), obj.optString("time"))
    }
} catch (_: Exception) { emptyList() }
