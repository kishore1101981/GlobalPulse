package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.settlement.SettlementCalculator

/**
 * Offline Canvas-drawn QR code rendering a ZXing BitMatrix.
 * Always draws dark modules on pure white for reliable camera scanning under any theme.
 */
@Composable
fun QrCodeCanvas(
    payload: String,
    modifier: Modifier = Modifier
) {
    val matrix = remember(payload) {
        SettlementCalculator.encodeQrMatrix(payload, size = 48)
    }
    val description = stringResource(R.string.settlement_qr_desc)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .padding(14.dp)
            .semantics { contentDescription = description }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val qr = matrix ?: return@Canvas
            val cols = qr.width
            val rows = qr.height
            val cellWidth = size.width / cols.toFloat()
            val cellHeight = size.height / rows.toFloat()

            for (y in 0 until rows) {
                for (x in 0 until cols) {
                    if (qr.get(x, y)) {
                        drawRect(
                            color = Color(0xFF0A1617),
                            topLeft = Offset(x * cellWidth, y * cellHeight),
                            size = Size(cellWidth + 0.6f, cellHeight + 0.6f)
                        )
                    }
                }
            }
        }
    }
}
