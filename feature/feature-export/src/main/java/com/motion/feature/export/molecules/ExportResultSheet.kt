package com.motion.feature.export.molecules

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.motion.ui.components.MotionButton
import com.motion.ui.components.Variant
import com.motion.ui.theme.TextHigh
import com.motion.ui.theme.TextMid

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportResultSheet(
    message: String,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color(0xFF13141C)) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp),
        ) {
            Text("Export", style = MaterialTheme.typography.titleLarge, color = TextHigh)
            Spacer(Modifier.height(8.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = TextMid)
            Spacer(Modifier.height(16.dp))
            MotionButton(text = "Done", variant = Variant.Primary, onClick = onDismiss)
        }
    }
}