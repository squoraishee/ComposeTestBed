package com.mobilonix.composetestbed

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf



class Repo {
    fun a() = flowOf(1,2,3)
    fun b() = flowOf(10,20,30)
}

class SwitchVm(private val repo: Repo = Repo()): ViewModel() {
    private val mode = MutableStateFlow(true)
    private val factor = MutableStateFlow(1)

    // so i shouldnt use flatmap latest when im perfomring write operations
    @OptIn(ExperimentalCoroutinesApi::class)
    private val data = mode.flatMapLatest { if(it) repo.a() else repo.b() }

    val ui = combine(data, factor) { d, f -> d * f}

    fun toggle() { mode.value = !mode.value }
    fun setFactor(v: Int) { factor.value = v }
}

@Composable
fun SwitchScreen(vm: SwitchVm) {
    val value by vm.ui.collectAsState()

    Column {
        Text(value.toString())
        Button
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val viewModel : SwitchVm by viewModels()
        setContent {
            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                SwitchVm(viewModel)
            }
        }
    }
}