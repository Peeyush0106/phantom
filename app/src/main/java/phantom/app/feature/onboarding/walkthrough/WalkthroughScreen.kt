package phantom.app.feature.onboarding.walkthrough

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import phantom.app.core.designsystem.component.PhantomPrimaryButton
import phantom.app.core.designsystem.component.PhantomScreen
import phantom.app.core.designsystem.component.PhantomTextLink
import phantom.app.core.designsystem.component.ScreenTitle
import phantom.app.core.designsystem.component.SectionKicker
import phantom.app.core.designsystem.theme.PhantomColors

private val slides = listOf(
    "Protect your images" to
        "Apply experimental pixel perturbations designed to make your photos harder to repurpose without permission.",
    "Private gallery sync" to
        "PHANTOM keeps a private, account-bound backup of your gallery synced quietly in the background.",
    "You're in control" to
        "Let's finish setting up your account with photo access and a profile picture."
)

@Composable
fun WalkthroughRoute(
    onFinished: () -> Unit,
    viewModel: WalkthroughViewModel = hiltViewModel()
) {
    var index by rememberSaveable { mutableIntStateOf(0) }

    PhantomScreen {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
            SectionKicker("Step 2")
            ScreenTitle(slides[index].first)
            Text(
                slides[index].second,
                color = PhantomColors.Muted,
                modifier = Modifier.padding(top = 12.dp, bottom = 30.dp)
            )
            Text(
                "◈",
                color = PhantomColors.Purple,
                style = MaterialTheme.typography.displayLarge,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(24.dp)
            )

            PhantomPrimaryButton(if (index == slides.lastIndex) "Get started →" else "Next →") {
                if (index < slides.lastIndex) {
                    index++
                } else {
                    viewModel.markWalkthroughSeen()
                    onFinished()
                }
            }

            if (index > 0) {
                PhantomTextLink(
                    "Back",
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) { index-- }
            }
        }
    }
}
