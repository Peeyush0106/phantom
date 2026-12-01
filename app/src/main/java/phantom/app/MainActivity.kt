package phantom.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import phantom.app.ui.PhantomApp
import phantom.app.ui.PhantomViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val vm: PhantomViewModel = viewModel()
            PhantomApp(vm)
        }
    }
}
