package com.ouyangxinwei.habittracker
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.ouyangxinwei.habittracker.app.HabitTrackerApp
import com.ouyangxinwei.habittracker.ui.theme.HabitTrackerTheme
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HabitTrackerTheme { HabitTrackerApp() } }
    }
}
