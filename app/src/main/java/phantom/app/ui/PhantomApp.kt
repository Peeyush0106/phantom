
package phantom.app.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import phantom.app.data.DetectorReport

private val Ink = Color(0xFF08070D)
private val Panel = Color(0xFF15111E)
private val Purple = Color(0xFFB99AFF)
private val Muted = Color(0xFF9690A4)
private val White = Color(0xFFF7F3FF)

@Composable
fun PhantomApp(vm: PhantomViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Ink,
            surface = Panel,
            primary = Purple,
            onBackground = White,
            onSurface = White,
            onPrimary = Ink
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Ink
        ) {
            when (state.screen) {
                "auth" -> AuthScreen(state, vm)
                "profile-details" -> ProfileDetails(state, vm)
                "walkthrough" -> Walkthrough(state, vm)
                "permissions" -> PermissionScreen(state, vm)
                "profile-picture" -> ProfilePicture(state, vm)
                "home" -> HomeScreen(state, vm)
                "protect-picker" -> GalleryScreen(state, vm, "protect")
                "detect-picker" -> GalleryScreen(state, vm, "detect")
                "protected-result" -> ProtectedResult(state, vm)
                "report" -> ReportScreen(state.report, vm)
                else -> AuthScreen(state, vm)
            }
        }
    }
}

@Composable
private fun AuthScreen(s: PhantomState, vm: PhantomViewModel) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp),
        verticalArrangement = Arrangement.Center
    ) {
        BrandMark()

        Spacer(Modifier.height(30.dp))

        Text(
            if (s.authMode == "signup") "Create your account." else "Welcome back.",
            color = White,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Your images. Your boundaries.",
            color = Muted,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
        )

        Field(email, { email = it }, "Email address")

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            colors = fieldColors()
        )

        s.error?.let { ErrorText(it) }

        Button(
            onClick = { vm.authenticate(email, password) },
            enabled = !s.loading && email.isNotBlank() && password.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Purple),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                if (s.loading) "Please wait…"
                else if (s.authMode == "signup") "Create account"
                else "Sign in",
                color = Ink,
                modifier = Modifier.padding(7.dp),
                fontWeight = FontWeight.Bold
            )
        }

        TextButton(
            onClick = {
                vm.setMode(
                    if (s.authMode == "signup") "signin" else "signup"
                )
            },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(
                if (s.authMode == "signup")
                    "Already have an account? Sign in"
                else
                    "New here? Create an account!",
                color = Purple
            )
        }
    }
}

@Composable
private fun ProfileDetails(s: PhantomState, vm: PhantomViewModel) {
    var username by remember { mutableStateOf(s.profile?.username.orEmpty()) }
    var phone by remember { mutableStateOf(s.profile?.phone.orEmpty()) }
    var bio by remember { mutableStateOf(s.profile?.bio.orEmpty()) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(26.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Kicker("STEP 1")
        Title("Tell us about you.")

        Text(
            "This helps people recognize you on PHANTOM.",
            color = Muted,
            modifier = Modifier.padding(bottom = 22.dp)
        )

        Field(username, { username = it }, "Username")

        Spacer(Modifier.height(10.dp))

        Field(phone, { phone = it }, "Phone number")

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = bio,
            onValueChange = { bio = it },
            label = { Text("Short bio") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors()
        )

        s.error?.let { ErrorText(it) }

        PrimaryButton(
            "Continue →",
            s.loading || username.isBlank() || phone.isBlank()
        ) {
            vm.saveDetails(username, phone, bio)
        }

        TextButton(onClick = vm::signOut) {
            Text("Sign out", color = Muted)
        }
    }
}

@Composable
private fun Walkthrough(s: PhantomState, vm: PhantomViewModel) {
    val slides = listOf(
        "Protect your images" to
                "Apply experimental pixel perturbations designed to make your photos harder to repurpose without permission.",
        "Private gallery sync" to
                "PHANTOM keeps a private, account-bound backup of your gallery synced quietly in the background.",
        "You're in control" to
                "Let's finish setting up your account with photo access and a profile picture."
    )

    var index by remember { mutableIntStateOf(0) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(28.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Kicker("STEP 2")
        Title(slides[index].first)

        Text(
            slides[index].second,
            color = Muted,
            modifier = Modifier.padding(top = 12.dp, bottom = 30.dp)
        )

        Text(
            "◈",
            color = Purple,
            style = MaterialTheme.typography.displayLarge,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(24.dp)
        )

        PrimaryButton(
            if (index == 2) "Get started →" else "Next →"
        ) {
            if (index < 2) {
                index++
            } else {
                vm.advance("permissions", "permissions")
            }
        }

        if (index > 0) {
            TextButton(
                onClick = { index-- },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Back", color = Muted)
            }
        }
    }
}

@Composable
private fun PermissionScreen(s: PhantomState, vm: PhantomViewModel) {
    val permissions = remember {
        if (Build.VERSION.SDK_INT >= 34) {
            arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
            )
        } else if (Build.VERSION.SDK_INT >= 33) {
            arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO
            )
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val full =
            result[Manifest.permission.READ_MEDIA_IMAGES] == true &&
                    (
                            Build.VERSION.SDK_INT < 33 ||
                                    result[Manifest.permission.READ_MEDIA_VIDEO] == true
                            )

        if (full) {
            vm.advance("picture", "profile-picture")
            vm.loadGallery()
        } else {
            vm.setError(
                "Full photo and video access is required. Enable it in Settings, then try again."
            )
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(28.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Kicker("STEP 3")
        Title("Allow photo & video access")

        Text(
            "PHANTOM needs access to your media library to set your profile picture and unlock image tools. Without full access, features remain disabled.",
            color = Muted,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        s.error?.let { ErrorText(it) }

        PrimaryButton("Grant access / Try again") {
            launcher.launch(permissions)
        }

        TextButton(onClick = vm::signOut) {
            Text("Sign out", color = Muted)
        }
    }
}

@Composable
private fun ProfilePicture(s: PhantomState, vm: PhantomViewModel) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        Kicker("FINAL ONBOARDING STEP")
        Title("Choose your profile picture")

        Text(
            "Pick a photo. This step can't be skipped.",
            color = Muted
        )

        Spacer(Modifier.height(12.dp))

        GalleryGrid(s, vm, Modifier.weight(1f))

        s.error?.let { ErrorText(it) }

        PrimaryButton(
            "Use selected photo →",
            s.selected == null || s.loading
        ) {
            vm.finishProfilePicture()
        }
    }
}

@Composable
private fun HomeScreen(s: PhantomState, vm: PhantomViewModel) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        BrandMark()

        Text(
            s.profile?.username?.let { "@$it" } ?: "",
            color = Muted,
            modifier = Modifier.padding(top = 12.dp)
        )

        Kicker("IMAGE INTELLIGENCE")
        Title("Your images.\nYour boundaries.")

        Text(
            "A private workspace for image protection and provenance inspection.",
            color = Muted
        )

        Spacer(Modifier.height(26.dp))

        HomeAction(
            "◈",
            "Protect Images",
            "Apply experimental pixel perturbations"
        ) {
            vm.loadGallery("protect-picker")
        }

        HomeAction(
            "⌕",
            "AI Image Detector",
            "Inspect metadata and provenance indicators"
        ) {
            vm.loadGallery("detect-picker")
        }

        HomeAction(
            "⇧",
            "File Sharing",
            "Coming soon",
            enabled = false
        ) {}

        TextButton(onClick = vm::signOut) {
            Text("Sign out", color = Muted)
        }
    }
}

@Composable
private fun GalleryScreen(
    s: PhantomState,
    vm: PhantomViewModel,
    mode: String
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = vm::backHome) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Purple
                )
            }

            Title("Choose an image")
        }

        Text(
            if (mode == "protect")
                "Select one photograph to process."
            else
                "Select one photograph to inspect.",
            color = Muted
        )

        Spacer(Modifier.height(12.dp))

        GalleryGrid(s, vm, Modifier.weight(1f))

        s.error?.let { ErrorText(it) }

        PrimaryButton(
            if (mode == "protect") "Protect image →" else "Inspect image →",
            s.selected == null || s.loading
        ) {
            if (mode == "protect") vm.protect() else vm.inspect()
        }
    }
}

@Composable
private fun GalleryGrid(
    s: PhantomState,
    vm: PhantomViewModel,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = modifier
    ) {
        items(s.media) { item ->
            Box(
                Modifier
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Panel)
                    .clickable { vm.select(item) }
            ) {
                AsyncImage(
                    model = item.uri,
                    contentDescription = item.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                if (s.selected?.uri == item.uri) {
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Purple),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("✓", color = Ink)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProtectedResult(s: PhantomState, vm: PhantomViewModel) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(26.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Kicker("PROCESS COMPLETE")
        Title("Protected copy created.")

        Text(
            "Experimental perturbation only. Not guaranteed to prevent AI editing.",
            color = Muted
        )

        Spacer(Modifier.height(20.dp))

        s.error?.let { ErrorText(it) }

        PrimaryButton("Save protected copy") {
            vm.saveProtectedCopy()
        }

        TextButton(onClick = vm::backHome) {
            Text("Back to home", color = Purple)
        }
    }
}

@Composable
private fun ReportScreen(report: DetectorReport?, vm: PhantomViewModel) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(22.dp)
    ) {
        Title("Inspection report")

        report?.let {
            Text(
                it.verdict,
                color = Purple,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 14.dp)
            )

            Text(
                it.summary,
                color = Muted,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            it.markers.forEach { marker ->
                Text(
                    marker.name,
                    color = White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 16.dp)
                )

                Text(marker.status, color = Purple)
                Text(marker.detail, color = Muted)
            }

            Text(
                "IMAGE METADATA",
                color = Purple,
                modifier = Modifier.padding(top = 18.dp)
            )

            it.metadata.forEach { metadata ->
                Text(
                    "${metadata.key}: ${metadata.value}",
                    color = Muted,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            Text(
                "This prototype scans metadata markers only. It does not cryptographically validate C2PA signatures or run a visual AI classifier. Missing markers do not prove an image is authentic.",
                color = Muted,
                modifier = Modifier.padding(vertical = 18.dp)
            )
        }

        Spacer(Modifier.weight(1f))

        PrimaryButton("Done") {
            vm.backHome()
        }
    }
}

@Composable
private fun BrandMark() {
    Box(
        Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(Panel),
        contentAlignment = Alignment.Center
    ) {
        Text(
            "◈",
            color = Purple,
            style = MaterialTheme.typography.displaySmall
        )
    }
}

@Composable
private fun Kicker(text: String) {
    Text(
        text.uppercase(),
        color = Purple,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 10.dp)
    )
}

@Composable
private fun Title(text: String) {
    Text(
        text,
        color = White,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.ExtraBold
    )
}

@Composable
private fun Field(
    value: String,
    onValue: (String) -> Unit,
    label: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValue,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        colors = fieldColors()
    )
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Purple,
    unfocusedBorderColor = Color(0xFF342A43),
    focusedLabelColor = Purple,
    unfocusedLabelColor = Muted,
    focusedTextColor = White,
    unfocusedTextColor = White,
    cursorColor = Purple
)

@Composable
private fun ErrorText(text: String) {
    Text(
        text,
        color = Color(0xFFFF8B9B),
        modifier = Modifier.padding(top = 10.dp)
    )
}

@Composable
private fun PrimaryButton(
    text: String,
    disabled: Boolean = false,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = !disabled,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Purple)
    ) {
        Text(
            text,
            color = Ink,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(7.dp)
        )
    }
}

@Composable
private fun HomeAction(
    icon: String,
    title: String,
    subtitle: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Panel)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            icon,
            color = if (enabled) Purple else Muted,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(end = 14.dp)
        )

        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = if (enabled) White else Muted,
                fontWeight = FontWeight.Bold
            )

            Text(
                subtitle,
                color = Muted,
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (!enabled) {
            Text(
                "DISABLED",
                color = Muted,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
