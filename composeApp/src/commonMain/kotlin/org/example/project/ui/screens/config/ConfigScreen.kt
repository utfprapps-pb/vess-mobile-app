package org.example.project.ui.screens.config

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.example.project.data.EvaluationRepository
import org.example.project.data.model.Configuracao
import org.example.project.di.Dependencies
import org.example.project.ui.screens.info.TermsAndConditionsScreen

object ConfigScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val repository: EvaluationRepository = Dependencies.evaluationRepository

        ConfigScreenContent(
            repository = repository,
            onBackClick = { navigator.pop() },
            onNavigateToTerms = { navigator.push(TermsAndConditionsScreen) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigScreenContent(
    repository: EvaluationRepository,
    onBackClick: () -> Unit,
    onNavigateToTerms: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val configState by repository.getConfig().collectAsState(initial = null)
    var isLoading by remember { mutableStateOf(configState == null) }

    var nome by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var pais by remember { mutableStateOf("Brasil") }
    var cidade by remember { mutableStateOf("") }
    var idioma by remember { mutableStateOf("Português (Brasil)") }

    LaunchedEffect(configState) {
        if (configState != null) {
            val config = configState!!
            nome = config.nome ?: ""
            email = config.email ?: ""
            pais = config.pais ?: "Brasil"
            cidade = config.cidadeEestado ?: ""
            idioma = config.idioma ?: "Português (Brasil)"
            isLoading = false
        } else {
            isLoading = false
        }
    }

    var termsAccepted by remember { mutableStateOf(false) }
    var hasAttemptedSave by remember { mutableStateOf(false) }

    val emailRegex = remember { Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$") }

    val isNomeError = nome.isBlank() && hasAttemptedSave
    val isEmailError = (!email.matches(emailRegex) || email.isBlank()) && hasAttemptedSave
    val isPaisError = pais.isBlank() && hasAttemptedSave
    val isCidadeError = cidade.isBlank() && hasAttemptedSave
    val isTermsError = !termsAccepted && hasAttemptedSave

    val isFormValid by remember(nome, email, pais, cidade, termsAccepted) {
        derivedStateOf {
            nome.isNotBlank() && email.matches(emailRegex) && pais.isNotBlank() && cidade.isNotBlank() && termsAccepted
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configurações", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            Surface(
                shadowElevation = 8.dp,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(bottom = 8.dp)
                            .clip(MaterialTheme.shapes.small)
                            .clickable { termsAccepted = !termsAccepted }
                    ) {
                        Checkbox(
                            checked = termsAccepted,
                            onCheckedChange = { termsAccepted = it },
                            colors = CheckboxDefaults.colors(
                                uncheckedColor = if (isTermsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Aceito os termos e condições de uso",
                            modifier = Modifier.clickable(onClick = onNavigateToTerms),
                            textDecoration = TextDecoration.Underline,
                            color = if (isTermsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = " *",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Button(
                        onClick = {
                            hasAttemptedSave = true
                            if (isFormValid) {
                                coroutineScope.launch {
                                    val currentConfig = configState
                                    val configParaSalvar = Configuracao(
                                        id = currentConfig?.id,
                                        nome = nome,
                                        email = email,
                                        pais = pais,
                                        cidadeEestado = cidade,
                                        idioma = idioma,
                                        dataCriacao = currentConfig?.dataCriacao,
                                        dataAtualizacao = null
                                    )
                                    try {
                                        repository.saveConfig(configParaSalvar)
                                        snackbarHostState.showSnackbar("Configuração salva com sucesso!")
                                        delay(1000L)
                                        onBackClick()
                                    } catch (e: Exception) {
                                        snackbarHostState.showSnackbar("Falha ao salvar a configuração.")
                                    }
                                }
                            } else {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Preencha todos os campos obrigatórios.")
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Text("SALVAR ALTERAÇÕES", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    ) { innerPadding ->
        if (isLoading && configState == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.2f),
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    ),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                            ConfigTextField(
                                label = "Nome Completo",
                                value = nome,
                                onValueChange = { nome = it },
                                isError = isNomeError,
                                isRequired = true
                            )
                            ConfigTextField(
                                label = "E-mail",
                                value = email,
                                onValueChange = { email = it },
                                keyboardType = KeyboardType.Email,
                                isError = isEmailError,
                                isRequired = true
                            )
                            ConfigTextField(
                                label = "País",
                                value = pais,
                                onValueChange = { pais = it },
                                isError = isPaisError,
                                isRequired = true
                            )
                            ConfigTextField(
                                label = "Cidade - Estado",
                                value = cidade,
                                onValueChange = { cidade = it },
                                isError = isCidadeError,
                                isRequired = true
                            )
                            ConfigTextField(
                                label = "Idioma",
                                value = idioma,
                                onValueChange = { idioma = it },
                                readOnly = true
                            )
                        }
                    }
                }
                item {
                    OutlinedButton(
                        onClick = onNavigateToTerms,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Icon(Icons.Outlined.Article, contentDescription = "Termos", modifier = Modifier.padding(end = 8.dp))
                        Text("Ler os Termos e Condições")
                    }
                }
            }
        }
    }
}

@Composable
fun ConfigTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    isError: Boolean = false,
    readOnly: Boolean = false,
    isRequired: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = {
            Text(buildAnnotatedString {
                append(label)
                if (isRequired) {
                    withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.error)) {
                        append(" *")
                    }
                }
            })
        },
        readOnly = readOnly,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = MaterialTheme.shapes.medium,
        isError = isError,
        supportingText = {
            if (isError) {
                Text(
                    text = if (label == "E-mail") "Formato de e-mail inválido" else "Campo obrigatório",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    )
}