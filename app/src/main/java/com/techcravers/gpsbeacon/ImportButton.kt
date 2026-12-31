package com.techcravers.gpsbeacon

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import java.io.File

@Composable
fun ImportButton(context: Context, onImported: (List<LocationItem>) -> Unit) {
    Card(modifier = Modifier
//        .fillMaxWidth()
        .padding(8.dp)
        .clickable {
            val importedHistory = importLocationHistory(context)
            // Keep the current list when there is nothing to import
            if (importedHistory.isNotEmpty()) onImported(importedHistory)
        }
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Image(
                painter = painterResource(id = R.drawable.import_icon), // Your import icon drawable
                contentDescription = "Import Icon"
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Import")
        }
    }
}

fun importLocationHistory(context: Context): List<LocationItem> {
    val file = File(context.getExternalFilesDir(null), "location_history.csv")
    return if (file.exists()) parseLocations(file.readText()) else emptyList()
}
