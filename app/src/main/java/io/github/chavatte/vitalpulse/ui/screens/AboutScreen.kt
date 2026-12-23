package io.github.chavatte.vitalpulse.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

@Composable
fun AboutScreen(
    versionName: String,
    modifier: Modifier = Modifier,
) {
    val neon = Color(0xFF00FF41)
    val cyan = Color(0xFF00F2FF)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
    ) {
        Text(
            text = "root@vitalpulse:~$ ./sobre",
            color = neon,
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodySmall,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Vital Pulse",
            color = cyan,
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = "versão $versionName",
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodySmall,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Registro e acompanhamento de aferições de pressão arterial: " +
                "dashboard, gráficos de tendência, faixas de referência e alertas configuráveis.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Aviso: este aplicativo não é um dispositivo médico, não diagnostica " +
                "e não substitui orientação de profissionais de saúde. Em caso de " +
                "sintomas ou valores extremos, procure atendimento médico.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Privacidade: seus dados ficam na sua conta Firebase, isolados por usuário (regras do Firestore); veja PRIVACY.md no repositório.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(24.dp))
        Text(
            text = "João Carlos Chavatte — Chavatte Security",
            color = neon,
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text = "https://home.chavatte.dpdns.org/",
            color = cyan,
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text = "Código-fonte: https://github.com/chavatte/vital-pulse",
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
