package org.example.project.ui.screens.evaluation

import android.Manifest
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import kotlinx.coroutines.launch
import org.example.project.ui.viewmodel.EvaluationViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Objects

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
actual fun PlatformEvaluationScreenContent(
    viewModel: EvaluationViewModel,
    onNavigateToResult: () -> Unit,
    onBackClick: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var isCalculating by remember { mutableStateOf(false) }
    var localizacaoError by remember { mutableStateOf(false) }

    val layerEmptyErrors = remember {
        derivedStateOf {
            viewModel.camadasAtuais.take(viewModel.numeroDeCamadasAtual).map {
                it.length.isBlank() || it.score.isBlank()
            }
        }
    }

    val layerRangeErrors = remember {
        derivedStateOf {
            viewModel.camadasAtuais.take(viewModel.numeroDeCamadasAtual).map {
                val scoreVal = it.score.toFloatOrNull()
                scoreVal != null && (scoreVal < 1f || scoreVal > 5f)
            }
        }
    }

    val TAG = "PermissionDebug"

    val permissionsState = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.CAMERA
        )
    )

    val locationPermission =
        permissionsState.permissions.first { it.permission == Manifest.permission.ACCESS_FINE_LOCATION }
    val cameraPermission =
        permissionsState.permissions.first { it.permission == Manifest.permission.CAMERA }

    val context = LocalContext.current
    var tempImageUri by remember { mutableStateOf<Uri?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
        onResult = { success ->
            if (success) {
                tempImageUri?.let { viewModel.imagePath = it.toString() }
            } else {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Captura de foto cancelada.")
                }
            }
        }
    )

    LaunchedEffect(locationPermission.status) {
        if (locationPermission.status is PermissionStatus.Granted) {
            viewModel.fetchCurrentLocation()
        }
    }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
            MaterialTheme.colorScheme.surface.copy(alpha = 0.2f),
            MaterialTheme.colorScheme.surface
        )
    )

    Scaffold(
        topBar = {
            EvaluationHeader(onBackClick = onBackClick, title = "Nova Avaliação")
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            Surface(shadowElevation = 8.dp) {
                Button(
                    onClick = {
                        localizacaoError = viewModel.localizacaoParaTela.isBlank()
                        val hasEmptyErrors = layerEmptyErrors.value.any { it }
                        val hasRangeErrors = layerRangeErrors.value.any { it }
                        val hasErrors = localizacaoError || hasEmptyErrors || hasRangeErrors

                        if (hasErrors) {
                            coroutineScope.launch {
                                val message = when {
                                    localizacaoError -> "Preencha a localização."
                                    hasEmptyErrors -> "Preencha todos os campos obrigatórios."
                                    hasRangeErrors -> "A Nota VESS deve estar entre 1 e 5."
                                    else -> "Verifique os campos."
                                }
                                snackbarHostState.showSnackbar(message)
                            }
                        } else {
                            val success = viewModel.calculateAndAddSampleLocally()
                            if (success) {
                                onNavigateToResult()
                            } else {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Erro ao processar amostra.")
                                }
                            }
                        }
                    },
                    enabled = !isCalculating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .windowInsetsPadding(
                            WindowInsets.navigationBars.add(
                                WindowInsets(bottom = 12.dp)
                            )
                        )
                        .height(52.dp),
                    shape = MaterialTheme.shapes.large
                ) {
                    if (isCalculating) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Text("AVALIAR AMOSTRA", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                FormSection(title = "Dados Gerais da Avaliação") {
                    OutlinedTextField(
                        value = viewModel.config.nome ?: "Não definido",
                        onValueChange = {},
                        label = { Text("Avaliador") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = false,
                        shape = MaterialTheme.shapes.medium
                    )
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = viewModel.nomeDaAvaliacaoGeral,
                        onValueChange = { viewModel.nomeDaAvaliacaoGeral = it },
                        label = { Text("Nome da Avaliação") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium
                    )
                }
            }

            item {
                FormSection(title = "Dados da Amostra (${viewModel.nomeAmostraAtual})") {
                    OutlinedTextField(
                        value = viewModel.localizacaoParaTela,
                        onValueChange = { novoTexto ->
                            viewModel.updateLocalizacaoManualmente(novoTexto)
                            localizacaoError = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Localização (GPS ou Manual)") },
                        shape = MaterialTheme.shapes.medium,
                        isError = localizacaoError,
                        supportingText = if (localizacaoError) {
                            { Text("Campo obrigatório") }
                        } else null,
                        trailingIcon = {
                            if (viewModel.isFetchingLocation) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            } else {
                                IconButton(
                                    onClick = {
                                        if (locationPermission.status is PermissionStatus.Granted) {
                                            viewModel.fetchCurrentLocation()
                                        } else {
                                            locationPermission.launchPermissionRequest()
                                        }
                                    },
                                    enabled = !viewModel.isFetchingLocation
                                ) {
                                    Icon(
                                        Icons.Default.GpsFixed,
                                        contentDescription = "Buscar Localização GPS"
                                    )
                                }
                            }
                        }
                    )
                }
            }

            item {
                FormSection(title = "Seleção de Camadas") {
                    val layerOptions = (1..5).map { "$it" }
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        layerOptions.forEachIndexed { index, label ->
                            SegmentedButton(
                                shape = MaterialTheme.shapes.large,
                                onClick = { viewModel.numeroDeCamadasAtual = index + 1 },
                                selected = (index + 1) == viewModel.numeroDeCamadasAtual
                            ) { Text(label) }
                        }
                    }
                }
            }

            items(viewModel.numeroDeCamadasAtual) { layerIndex ->
                val layer = viewModel.camadasAtuais[layerIndex]

                val isEmptyError = layerEmptyErrors.value.getOrNull(layerIndex) == true
                val isRangeError = layerRangeErrors.value.getOrNull(layerIndex) == true

                val isLengthError = isEmptyError && layer.length.isBlank()
                val isScoreEmptyError = isEmptyError && layer.score.isBlank()
                val scoreFieldError = isScoreEmptyError || isRangeError

                FormSection(title = "Detalhes da Camada ${layerIndex + 1}") {
                    OutlinedTextField(
                        value = layer.length,
                        onValueChange = {
                            viewModel.camadasAtuais[layerIndex] = layer.copy(length = it)
                        },
                        label = { Text("Comprimento (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        isError = isLengthError,
                        supportingText = if (isLengthError) {
                            { Text("Obrigatório") }
                        } else null,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium
                    )
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = layer.score,
                        onValueChange = {
                            viewModel.camadasAtuais[layerIndex] = layer.copy(score = it)
                        },
                        label = { Text("Nota VESS (1.0 - 5.0)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        isError = scoreFieldError,
                        supportingText = {
                            if (isScoreEmptyError) {
                                Text("Obrigatório")
                            } else if (isRangeError) {
                                Text("A nota deve ser entre 1 e 5")
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium
                    )
                }
            }

            item {
                FormSection("Recursos Adicionais") {
                    OutlinedTextField(
                        value = viewModel.outrasInformacoes,
                        onValueChange = { viewModel.outrasInformacoes = it },
                        label = { Text("Outras informações importantes") },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium
                    )
                    Spacer(Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = {
                            Log.d(TAG, "Botão 'ADICIONAR FOTO' clicado.")
                            when (cameraPermission.status) {
                                is PermissionStatus.Granted -> {
                                    Log.d(TAG, "PERMISSÃO CONCEDIDA. Lançando câmera...")
                                    try {
                                        val newUri = createImageUri(context)
                                        tempImageUri = newUri
                                        cameraLauncher.launch(newUri)
                                    } catch (e: Exception) {
                                        Log.e(TAG, "ERRO AO CRIAR URI (FileProvider?):", e)
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Erro ao preparar câmera.")
                                        }
                                    }
                                }

                                is PermissionStatus.Denied -> {
                                    val status =
                                        cameraPermission.status as PermissionStatus.Denied
                                    if (status.shouldShowRationale) {
                                        cameraPermission.launchPermissionRequest()
                                    } else {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar(
                                                "Permissão negada. Habilite manualmente nas Configurações.",
                                                duration = SnackbarDuration.Long
                                            )
                                        }
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(
                            Icons.Default.CameraAlt,
                            contentDescription = "Câmera",
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text("ADICIONAR FOTO")
                    }

                    val imageUri = viewModel.imagePath?.let { Uri.parse(it) }
                    if (imageUri != null) {
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "Foto Adicionada:",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Box(contentAlignment = Alignment.TopEnd) {
                            AsyncImage(
                                model = imageUri,
                                contentDescription = "Foto da amostra",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(250.dp)
                                    .clip(MaterialTheme.shapes.medium),
                                contentScale = ContentScale.Crop
                            )
                            IconButton(
                                onClick = { viewModel.imagePath = null },
                                modifier = Modifier
                                    .padding(8.dp)
                                    .background(
                                        Color.Black.copy(alpha = 0.6f),
                                        CircleShape
                                    )
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Remover foto",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { /* future: abrir ajuda contextual */ }) {
                Icon(
                    Icons.Outlined.Info,
                    contentDescription = "Ajuda sobre a seção",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
            )
        ) {
            Column(modifier = Modifier.padding(16.dp), content = content)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EvaluationHeader(onBackClick: () -> Unit, title: String) {
    TopAppBar(
        title = { Text(title, fontWeight = FontWeight.Bold) },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Voltar"
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

private fun createImageUri(context: Context): Uri {
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val imageFile = File(context.externalCacheDir, "VESS_IMG_${timeStamp}.jpg")
    return FileProvider.getUriForFile(
        Objects.requireNonNull(context),
        "org.example.project.provider",
        imageFile
    )
}

