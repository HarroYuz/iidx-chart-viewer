package com.harroyuz.iidxchartviewer.ui.settings

import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.harroyuz.iidxchartviewer.data.remote.firenet.FireNetRepository

@Composable
internal fun FireNetSettings(repo: FireNetRepository) {
    var showLogin by remember { mutableStateOf(false) }
    val username = repo.username
    SettingsActionRow("Firenet 账号", subtitle = username ?: "未登录",
        actionLabel = if (username == null) "登录" else "登出", enabled = !repo.busy) {
        if (username == null) showLogin = true else repo.signOut()
    }
    if (showLogin) {
        var name by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var qqOnly by remember { mutableStateOf(false) }
        val numeric = name.isNotEmpty() && name.all(Char::isDigit)
        AlertDialog(onDismissRequest = { showLogin = false }, title = { Text("登录 Firenet") },
            text = {
                Column {
                    OutlinedTextField(name, { name = it }, singleLine = true, label = { Text("用户名或 QQ 号") })
                    OutlinedTextField(password, { password = it }, singleLine = true, label = { Text("密码") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        visualTransformation = PasswordVisualTransformation())
                    if (numeric) Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(qqOnly, { qqOnly = it })
                        Text("仅按 QQ 号登录")
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = name.isNotBlank() && password.isNotEmpty(), onClick = {
                    showLogin = false
                    repo.signIn(name.trim(), password, numeric && qqOnly)
                }) { Text("登录") }
            },
            dismissButton = { TextButton(onClick = { showLogin = false }) { Text("取消") } })
    }
}
