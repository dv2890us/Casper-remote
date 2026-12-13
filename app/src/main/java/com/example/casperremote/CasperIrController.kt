package com.example.casperremote

import android.content.Context
import android.hardware.ConsumerIrManager

class CasperIrController(context: Context) {
    private val irManager = context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
    private val carrierFrequency = 38000 // 38kHz

    fun hasIrEmitter(): Boolean {
        return irManager?.hasIrEmitter() == true
    }

    /**
     * Gửi lệnh điều khiển máy lạnh Casper (giao thức 14-byte TCL112AC)
     */
    fun sendCommand(
        power: Boolean,
        temp: Int,
        mode: Int,
        fan: Int,
        swing: Boolean = false,
        turbo: Boolean = false
    ) {
        if (!hasIrEmitter()) return

        val data = ByteArray(14)
        // Header đặc trưng
        data[0] = 0x23
        data[1] = 0xCB.toByte()
        data[2] = 0x26
        data[3] = 0x01
        data[4] = 0x00

        // Trạng thái nguồn
        data[5] = if (power) 0x24 else 0x20

        // Chế độ hoạt động (Cool, Dry, Fan, Heat, Auto)
        data[6] = mode.toByte()

        // Nhiệt độ (16 - 31 độ C)
        val safeTemp = temp.coerceIn(16, 31)
        data[7] = (31 - safeTemp).toByte()

        // Tốc độ quạt & đảo gió
        var fanSwingByte = fan and 0x07
        if (swing) {
            fanSwingByte = fanSwingByte or 0x38
        }
        data[8] = fanSwingByte.toByte()

        // Turbo & các cờ phụ
        data[9] = if (turbo) 0x40 else 0x00
        data[10] = 0x00
        data[11] = 0x00
        data[12] = 0x00

        // Byte 13: Checksum
        var sum = 0
        for (i in 0..12) {
            sum += (data[i].toInt() and 0xFF)
        }
        data[13] = (sum and 0xFF).toByte()

        val pattern = encodeToPulses(data)
        irManager?.transmit(carrierFrequency, pattern)
    }

    private fun encodeToPulses(bytes: ByteArray): IntArray {
        val pulses = mutableListOf<Int>()
        // Header pulse
        pulses.add(3000)
        pulses.add(1750)

        for (b in bytes) {
            for (bit in 0..7) {
                pulses.add(500)
                val isOne = ((b.toInt() shr bit) and 1) == 1
                pulses.add(if (isOne) 1200 else 400)
            }
        }
        // Footer pulse
        pulses.add(500)
        return pulses.toIntArray()
    }
}
