package phantom.app.feature.detect

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import phantom.app.core.designsystem.component.PhantomPrimaryButton
import phantom.app.core.designsystem.component.PhantomScreen
import phantom.app.core.designsystem.component.ScreenTitle
import phantom.app.core.designsystem.theme.PhantomColors

@Composable
fun DetectReportRoute(
    viewModel: DetectViewModel,
    onDone: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val report = state.report

    PhantomScreen {
        ScreenTitle("Inspection report", modifier = Modifier.padding(top = 12.dp))
        if (report == null) {
            Text("No report available.", color = PhantomColors.Muted)
        } else {
            LazyColumn(Modifier.weight(1f)) {
                item {
                    Text(
                        report.verdict,
                        color = PhantomColors.Purple,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 14.dp)
                    )
                    Text(report.summary, color = PhantomColors.Muted, modifier = Modifier.padding(vertical = 8.dp))
                }
                items(report.markers) { marker ->
                    Column(Modifier.padding(top = 16.dp)) {
                        Text(marker.name, color = PhantomColors.White, fontWeight = FontWeight.Bold)
                        Text(marker.status, color = PhantomColors.Purple)
                        Text(marker.detail, color = PhantomColors.Muted)
                    }
                }
                item {
                    Text(
                        "IMAGE METADATA",
                        color = PhantomColors.Purple,
                        modifier = Modifier.padding(top = 18.dp)
                    )
                }
                items(report.metadata) { metadata ->
                    Text(
                        "${metadata.key}: ${metadata.value}",
                        color = PhantomColors.Muted,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                item {
                    Text(
                        "This prototype scans metadata markers only. It does not cryptographically validate C2PA signatures or run a visual AI classifier. Missing markers do not prove an image is authentic.",
                        color = PhantomColors.Muted,
                        modifier = Modifier.padding(vertical = 18.dp)
                    )
                }
            }
        }

        PhantomPrimaryButton("Done") {
            viewModel.reset()
            onDone()
        }
    }
}
