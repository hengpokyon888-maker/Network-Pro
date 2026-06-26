package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.security.MessageDigest

@Composable
fun BarcodeRenderer(
    content: String,
    format: String, // "QR" or "BARCODE"
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(Color.White)
            .border(2.dp, Color(0xFF30363D))
            .padding(24.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            if (format == "QR") {
                // Generate a deterministic 21x21 QR-like matrix from the content hash
                val digest = MessageDigest.getInstance("SHA-256").digest(content.toByteArray())
                val matrixSize = 21
                val matrix = Array(matrixSize) { BooleanArray(matrixSize) }

                // Standard QR alignment patterns at corners (Top-Left, Top-Right, Bottom-Left)
                val finderPattern = arrayOf(
                    booleanArrayOf(true, true, true, true, true, true, true),
                    booleanArrayOf(true, false, false, false, false, false, true),
                    booleanArrayOf(true, false, true, true, true, false, true),
                    booleanArrayOf(true, false, true, true, true, false, true),
                    booleanArrayOf(true, false, true, true, true, false, true),
                    booleanArrayOf(true, false, false, false, false, false, true),
                    booleanArrayOf(true, true, true, true, true, true, true)
                )

                // Fill corners with finder patterns
                for (r in 0..6) {
                    for (c in 0..6) {
                        matrix[r][c] = finderPattern[r][c] // Top-Left
                        matrix[r][matrixSize - 7 + c] = finderPattern[r][c] // Top-Right
                        matrix[matrixSize - 7 + r][c] = finderPattern[r][c] // Bottom-Left
                    }
                }

                // Deterministically fill the remaining modules from content hash bytes
                var byteIndex = 0
                var bitIndex = 0
                for (r in 0 until matrixSize) {
                    for (c in 0 until matrixSize) {
                        // Skip corner regions where finders are placed
                        if ((r < 8 && c < 8) || (r < 8 && c >= matrixSize - 8) || (r >= matrixSize - 8 && c < 8)) {
                            continue
                        }
                        
                        // Pseudo-random timing patterns
                        if (r == 6 || c == 6) {
                            matrix[r][c] = (r + c) % 2 == 0
                            continue
                        }

                        val byteVal = digest[byteIndex % digest.size].toInt()
                        val bitVal = (byteVal ushr bitIndex) and 1
                        matrix[r][c] = bitVal == 1

                        bitIndex++
                        if (bitIndex >= 8) {
                            bitIndex = 0
                            byteIndex++
                        }
                    }
                }

                // Draw QR Modules
                val cellSize = width.coerceAtMost(height) / matrixSize
                val offsetX = (width - (cellSize * matrixSize)) / 2
                val offsetY = (height - (cellSize * matrixSize)) / 2

                for (r in 0 until matrixSize) {
                    for (c in 0 until matrixSize) {
                        if (matrix[r][c]) {
                            drawRect(
                                color = Color.Black,
                                topLeft = Offset(offsetX + c * cellSize, offsetY + r * cellSize),
                                size = Size(cellSize + 0.5f, cellSize + 0.5f) // overlapping prevents hairline grid lines
                            )
                        }
                    }
                }
            } else {
                // Generate a deterministic 1D Barcode (Code 128 style)
                val digest = MessageDigest.getInstance("SHA-256").digest(content.toByteArray())
                val barCount = 64
                val bars = BooleanArray(barCount)

                // Finder start and stop bars
                bars[0] = true; bars[1] = false; bars[2] = true; bars[3] = true
                bars[barCount - 4] = true; bars[barCount - 3] = true; bars[barCount - 2] = false; bars[barCount - 1] = true

                // Populate dynamic bars from checksum bits
                var byteIndex = 0
                var bitIndex = 0
                for (i in 4 until barCount - 4) {
                    val byteVal = digest[byteIndex % digest.size].toInt()
                    bars[i] = ((byteVal ushr bitIndex) and 1) == 1
                    bitIndex++
                    if (bitIndex >= 8) {
                        bitIndex = 0
                        byteIndex++
                    }
                }

                // Draw the vertical black lines
                val barWidth = width / barCount
                for (i in 0 until barCount) {
                    if (bars[i]) {
                        drawRect(
                            color = Color.Black,
                            topLeft = Offset(i * barWidth, 0f),
                            size = Size(barWidth + 0.5f, height)
                        )
                    }
                }
            }
        }
    }
}
