package com.example.casperremote

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class AcMode(val label: String, val code: Int, val icon: ImageVector) {
    COOL("Làm lạnh", 3, Icons.Rounded.AcUnit),
    DRY("Hút ẩm", 2, Icons.Rounded.WaterDrop),
    FAN("Quạt gió", 7, Icons.Rounded.Air),
    HEAT("Sưởi ấm", 1, Icons.Rounded.WbSunny),
    AUTO("Tự động", 8, Icons.Rounded.Autorenew)
}

enum class FanSpeed(val label: String, val code: Int) {
    AUTO("Tự động", 0),
    LOW("Nhẹ", 2),
    MED("Vừa", 3),
    HIGH("Mạnh", 5)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CasperRemoteScreen(irController: CasperIrController) {
    val haptic = LocalHapticFeedback.current
    val hasIr = remember { irController.hasIrEmitter() }

    var isPowerOn by remember { mutableStateOf(false) }
    var temperature by remember { mutableIntStateOf(25) }
    var currentMode by remember { mutableStateOf(AcMode.COOL) }
    var fanSpeed by remember { mutableStateOf(FanSpeed.AUTO) }
    var isSwingOn by remember { mutableStateOf(false) }
    var isTurboOn by remember { mutableStateOf(false) }

    fun sendIrSignal() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        irController.sendCommand(
            power = isPowerOn,
            temp = temperature,
            mode = currentMode.code,
            fan = fanSpeed.code,
            swing = isSwingOn,
            turbo = isTurboOn
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "CASPER REMOTE",
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        fontSize = 18.sp
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF0F172A),
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = Color(0xFF0F172A)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!hasIr) {
                Surface(
                    color = Color(0xFF7F1D1D),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "⚠️ Thiết bị này không có mắt phát hồng ngoại (IR).",
                        color = Color(0xFFFECACA),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            LcdDisplayCard(
                isPowerOn = isPowerOn,
                temperature = temperature,
                mode = currentMode,
                fanSpeed = fanSpeed,
                isSwingOn = isSwingOn,
                isTurboOn = isTurboOn
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ControlCircleButton(
                    icon = Icons.Rounded.Remove,
                    label = "Giảm",
                    enabled = isPowerOn && currentMode != AcMode.FAN && currentMode != AcMode.AUTO,
                    onClick = {
                        if (temperature > 16) {
                            temperature--
                            sendIrSignal()
                        }
                    }
                )

                Button(
                    onClick = {
                        isPowerOn = !isPowerOn
                        sendIrSignal()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPowerOn) Color(0xFFEF4444) else Color(0xFF10B981)
                    ),
                    modifier = Modifier.size(84.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PowerSettingsNew,
                        contentDescription = "Nguồn",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                }

                ControlCircleButton(
                    icon = Icons.Rounded.Add,
                    label = "Tăng",
                    enabled = isPowerOn && currentMode != AcMode.FAN && currentMode != AcMode.AUTO,
                    onClick = {
                        if (temperature < 31) {
                            temperature++
                            sendIrSignal()
                        }
                    }
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FunctionTileButton(
                        title = "CHẾ ĐỘ",
                        subtitle = currentMode.label,
                        icon = currentMode.icon,
                        enabled = isPowerOn,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val nextIndex = (currentMode.ordinal + 1) % AcMode.entries.size
                            currentMode = AcMode.entries[nextIndex]
                            sendIrSignal()
                        }
                    )

                    FunctionTileButton(
                        title = "TỐC ĐỘ QUẠT",
                        subtitle = fanSpeed.label,
                        icon = Icons.Rounded.Toys,
                        enabled = isPowerOn,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val nextIndex = (fanSpeed.ordinal + 1) % FanSpeed.entries.size
                            fanSpeed = FanSpeed.entries[nextIndex]
                            sendIrSignal()
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FunctionTileButton(
                        title = "ĐẢO GIÓ",
                        subtitle = if (isSwingOn) "Đang bật" else "Tắt",
                        icon = Icons.Rounded.SwapVert,
                        isActive = isSwingOn && isPowerOn,
                        enabled = isPowerOn,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            isSwingOn = !isSwingOn
                            sendIrSignal()
                        }
                    )

                    FunctionTileButton(
                        title = "TURBO",
                        subtitle = if (isTurboOn) "Làm lạnh nhanh" else "Tiêu chuẩn",
                        icon = Icons.Rounded.Bolt,
                        isActive = isTurboOn && isPowerOn,
                        enabled = isPowerOn,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            isTurboOn = !isTurboOn
                            if (isTurboOn) {
                                currentMode = AcMode.COOL
                                fanSpeed = FanSpeed.HIGH
                            }
                            sendIrSignal()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun LcdDisplayCard(
    isPowerOn: Boolean,
    temperature: Int,
    mode: AcMode,
    fanSpeed: FanSpeed,
    isSwingOn: Boolean,
    isTurboOn: Boolean
) {
    val lcdBackground = if (isPowerOn) {
        Brush.verticalGradient(listOf(Color(0xFFBAE6FD), Color(0xFF7DD3FC)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFF334155), Color(0xFF1E293B)))
    }
    val contentColor = if (isPowerOn) Color(0xFF0F172A) else Color(0xFF64748B)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(lcdBackground)
            .border(2.dp, Color(0xFF475569), RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        if (!isPowerOn) {
            Text(
                text = "OFF",
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(mode.icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(mode.label.uppercase(), fontWeight = FontWeight.Bold, color = contentColor, fontSize = 14.sp)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (isSwingOn) {
                            Text("SWING", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = contentColor)
                        }
                        if (isTurboOn) {
                            Text("TURBO", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB91C1C))
                        }
                    }
                }

                Row(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = if (mode == AcMode.FAN || mode == AcMode.AUTO) "--" else "$temperature",
                        fontSize = 76.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = contentColor,
                        lineHeight = 76.sp
                    )
                    Text(
                        text = "°C",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = contentColor,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("QUẠT: ${fanSpeed.label.uppercase()}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = contentColor)
                    Text("CASPER INVERTER", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = contentColor.copy(alpha = 0.7f))
                }
            }
        }
    }
}

@Composable
fun ControlCircleButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = Color(0xFF1E293B),
            contentColor = Color.White,
            disabledContainerColor = Color(0xFF1E293B).copy(alpha = 0.4f),
            disabledContentColor = Color.Gray
        ),
        modifier = Modifier.size(68.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Icon(icon, contentDescription = label, modifier = Modifier.size(32.dp))
    }
}

@Composable
fun FunctionTileButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    enabled: Boolean,
    isActive: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bgColor = when {
        !enabled -> Color(0xFF1E293B).copy(alpha = 0.4f)
        isActive -> Color(0xFF0284C7)
        else -> Color(0xFF1E293B)
    }

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        modifier = modifier.height(76.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (enabled) Color(0xFF38BDF8) else Color.Gray,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (enabled) Color(0xFF94A3B8) else Color.Gray
                )
                Text(
                    text = subtitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (enabled) Color.White else Color.Gray
                )
            }
        }
    }
}
