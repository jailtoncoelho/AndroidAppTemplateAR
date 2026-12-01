package com.ifpr.androidapptemplatear

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.findViewTreeLifecycleOwner
import io.github.sceneview.SceneView
import io.github.sceneview.math.Position
import io.github.sceneview.node.ModelNode
import kotlinx.coroutines.CancellationException

@Composable
fun DoisModelosScreen() {
    val context = LocalContext.current
    val hostView = LocalView.current

    var mostrarModelos by remember { mutableStateOf(false) }
    var mensagem by remember { mutableStateOf<String?>("Carregando modelos…") }
    var processadorNode by remember { mutableStateOf<ModelNode?>(null) }
    var ramNode by remember { mutableStateOf<ModelNode?>(null) }

    val sceneView = remember {
        SceneView(context = context, isOpaque = true).apply {
            cameraNode.position = Position(0f, 0f, 4f)
            cameraNode.lookAt(Position(0f, 0f, 0f))
        }
    }

    // Liga a cena ao ciclo de vida da tela e limpa ao sair
    DisposableEffect(sceneView) {
        val owner = hostView.findViewTreeLifecycleOwner() ?: (context as? LifecycleOwner)
        sceneView.lifecycle = owner?.lifecycle

        onDispose {
            runCatching {
                sceneView.lifecycle = null
                sceneView.destroy()
            }
        }
    }

    // Carrega os dois modelos da pasta assets
    LaunchedEffect(sceneView) {
        try {
            val instanciaProcessador =
                sceneView.modelLoader.loadModelInstance("processador.glb")
            val instanciaRam =
                sceneView.modelLoader.loadModelInstance("ramfinalfile.glb")

            if (instanciaProcessador == null || instanciaRam == null) {
                mensagem = "Não foi possível abrir processador.glb ou ramfinalfile.glb"
                return@LaunchedEffect
            }

            val p = ModelNode(
                modelInstance = instanciaProcessador,
                scaleToUnits = 1f,
                centerOrigin = Position(0f, 0f, 0f)
            )
            p.position = Position(-0.8f, 0f, 0f)

            val r = ModelNode(
                modelInstance = instanciaRam,
                scaleToUnits = 1f,
                centerOrigin = Position(0f, 0f, 0f)
            )
            r.position = Position(0.8f, 0f, 0f)

            processadorNode = p
            ramNode = r
            mensagem = null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            mensagem = "Erro ao carregar os modelos: ${e.message ?: e.javaClass.simpleName}"
        }
    }

    // Mostra ou esconde os dois modelos ao mesmo tempo
    LaunchedEffect(mostrarModelos, processadorNode, ramNode) {
        val p = processadorNode ?: return@LaunchedEffect
        val r = ramNode ?: return@LaunchedEffect

        runCatching { sceneView.removeChildNode(p) }
        runCatching { sceneView.removeChildNode(r) }

        if (mostrarModelos) {
            runCatching { sceneView.addChildNode(p) }
            runCatching { sceneView.addChildNode(r) }
        }
    }

    Box(Modifier.fillMaxSize()) {
        AndroidView(
            factory = { sceneView },
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            mensagem?.let { Text(it) }

            Button(
                onClick = { mostrarModelos = !mostrarModelos },
                enabled = processadorNode != null && ramNode != null
            ) {
                Text(
                    if (mostrarModelos) "Esconder modelos"
                    else "Mostrar processador e RAM"
                )
            }
        }
    }
}