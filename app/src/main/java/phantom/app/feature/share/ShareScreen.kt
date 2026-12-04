package phantom.app.feature.share

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import phantom.app.core.designsystem.component.PhantomScreen
import phantom.app.core.designsystem.theme.PhantomColors

@Composable
fun ShareRoute() {
    PhantomScreen {
        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Filled.Share,
                contentDescription = null,
                tint = PhantomColors.Muted,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Text(
                "File Sharing",
                color = PhantomColors.White,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                "Coming soon — secure, account-bound sharing of protected photos.",
                color = PhantomColors.Muted,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
