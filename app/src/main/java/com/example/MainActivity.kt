package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.room.withTransaction
import com.example.data.SlabWageRepository
import com.example.data.TonWageRepository
import com.example.data.WageDatabase
import com.example.data.WageRepository
import com.example.ui.LoadWageScreen
import com.example.ui.LoadWageViewModel
import com.example.ui.SlabWageViewModel
import com.example.ui.TonWageViewModel
import com.example.ui.theme.LoadWageTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = WageDatabase.getInstance(applicationContext)
        val sqFtRepository = WageRepository(database.wageEntryDao())
        val tonRepository = TonWageRepository(database.tonWageEntryDao())
        val slabRepository = SlabWageRepository(database.slabWageEntryDao())

        val sqFtViewModel = ViewModelProvider(
            this,
            LoadWageViewModel.Factory(sqFtRepository),
        )[LoadWageViewModel::class.java]

        val tonViewModel = ViewModelProvider(
            this,
            TonWageViewModel.Factory(tonRepository),
        )[TonWageViewModel::class.java]

        val slabViewModel = ViewModelProvider(
            this,
            SlabWageViewModel.Factory(slabRepository),
        )[SlabWageViewModel::class.java]

        setContent {
            LoadWageTheme {
                LoadWageScreen(
                    viewModel = sqFtViewModel,
                    tonViewModel = tonViewModel,
                    slabViewModel = slabViewModel,
                    onRestoreBackup = { backup, replaceAll ->
                        withContext(Dispatchers.IO) {
                            database.withTransaction {
                                if (replaceAll) {
                                    sqFtRepository.clearAll()
                                    tonRepository.clearAll()
                                    slabRepository.clearAll()
                                }
                                if (backup.sqFtEntries.isNotEmpty()) {
                                    sqFtRepository.insertAll(backup.sqFtEntries)
                                }
                                if (backup.tonEntries.isNotEmpty()) {
                                    tonRepository.insertAll(backup.tonEntries)
                                }
                                if (backup.slabEntries.isNotEmpty()) {
                                    slabRepository.insertAll(backup.slabEntries)
                                }
                            }
                        }
                    },
                )
            }
        }
    }
}
