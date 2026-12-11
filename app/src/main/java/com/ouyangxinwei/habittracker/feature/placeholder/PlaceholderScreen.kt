package com.ouyangxinwei.habittracker.feature.placeholder
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ouyangxinwei.habittracker.R
@Composable
fun PlaceholderScreen(title: String) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement=Arrangement.Center, horizontalAlignment=Alignment.CenterHorizontally) {
        Text(title, style=MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.phase0_ready), style=MaterialTheme.typography.titleMedium, modifier=Modifier.padding(top=16.dp))
        Text(stringResource(R.string.phase0_description), style=MaterialTheme.typography.bodyMedium, modifier=Modifier.padding(top=8.dp))
    }
}
