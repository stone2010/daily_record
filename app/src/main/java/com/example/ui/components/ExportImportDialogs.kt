package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Environment
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ExportDialog(
    type: String, // "JSON" or "Markdown"
    exportContent: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val ext = if (type.lowercase().contains("json")) "json" else "md"
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val fileName = "心记日记导出_$timeStamp.$ext"

    var savedFilePath by remember { mutableStateOf<String?>(null) }

    fun createExportFile(): File {
        val docsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
        if (!docsDir.exists()) docsDir.mkdirs()
        val file = File(docsDir, fileName)
        file.writeText(exportContent, Charsets.UTF_8)
        savedFilePath = file.absolutePath
        return file
    }

    fun shareDocumentFile() {
        try {
            val file = createExportFile()
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val mimeType = if (ext == "json") "application/json" else "text/markdown"

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                setType(mimeType)
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "心记日记 $type 数据导出文档")
                putExtra(Intent.EXTRA_TEXT, "这是从心记 APP 导出的 $type 格式日记文档文件：${file.name}")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(Intent.createChooser(shareIntent, "发送或保存导出文档文件"))
            Toast.makeText(context, "已成功生成文档文件并调起分享", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "生成导出文档失败: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    fun saveDocumentToLocal() {
        try {
            val file = createExportFile()
            Toast.makeText(context, "📄 已成功生成文档！\n保存在: Android/data/../Documents/${file.name}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "保存文档失败: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = "Document",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "直接生成 $type 文档",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "文件名: $fileName",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "💡 系统将直接为您生成完整的 .$ext 格式文本文档，您可以直接导出保存至手机文件管理器或发送至其他应用。",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                if (savedFilePath != null) {
                    Text(
                        text = "✅ 已生成本地文件: $savedFilePath",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = "文档预览 (共 ${exportContent.length} 字):",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 180.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = exportContent,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { shareDocumentFile() },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("export_share_document_button")
            ) {
                Icon(Icons.Default.Share, contentDescription = "Share", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("导出并发送文档", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { saveDocumentToLocal() },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("save_local_document_button")
                ) {
                    Text("保存至文件", fontSize = 12.sp)
                }

                IconButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Diary Export", exportContent)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "已复制内容到剪贴板", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.testTag("copy_export_button")
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy Text", tint = MaterialTheme.colorScheme.primary)
                }

                TextButton(onClick = onDismiss) {
                    Text("关闭", fontSize = 13.sp)
                }
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun ImportDialog(
    inputText: String,
    message: String?,
    onTextChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "导入 JSON 格式日记数据",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (message != null) {
                    Text(
                        text = message,
                        color = if (message.contains("成功")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Text(
                    text = "请在下方粘贴导出的 JSON 文本数据：",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = inputText,
                    onValueChange = onTextChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .testTag("import_json_input"),
                    placeholder = { Text("例如：[{\"title\":\"日记标题\",\"content\":\"正文...\"}]") }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onSubmit,
                modifier = Modifier.testTag("submit_import_button")
            ) {
                Text("开始导入")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        },
        shape = RoundedCornerShape(20.dp)
    )
}
