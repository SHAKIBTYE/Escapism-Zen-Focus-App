cat << 'INNER_EOF' >> app/src/main/java/com/example/viewmodel/EscapismViewModel.kt

    fun exportData(context: Context, uri: android.net.Uri, onSuccess: () -> Unit, onError: () -> Unit) {
        viewModelScope.launch {
            try {
                val tasks = db.taskDao().getAllTasksFlow().first()
                val sessions = db.sessionDao().getAllSessionsFlow().first()
                val journals = db.journalDao().getAllJournalsFlow().first()
                val currentSettings = settings.value
                
                val exportData = com.example.data.ExportData(
                    version = 1,
                    tasks = tasks,
                    sessions = sessions,
                    journals = journals,
                    settings = currentSettings
                )
                
                val success = com.example.util.DataExporter.exportData(context, uri, exportData)
                if (success) {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { onSuccess() }
                } else {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { onError() }
                }
            } catch (e: Exception) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { onError() }
            }
        }
    }
INNER_EOF
