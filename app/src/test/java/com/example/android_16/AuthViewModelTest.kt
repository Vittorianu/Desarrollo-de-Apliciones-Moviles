package com.example.android_16

import android.app.Application
import com.example.android_16.data.LocalDatabaseRepository
import com.example.android_16.model.RolUsuario
import com.example.android_16.viewmodel.AuthViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class AuthViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun validaCredencialesYAutenticaUsuarioDemo() = runTest {
        val application = RuntimeEnvironment.getApplication()
        val viewModel = AuthViewModel(application)
        runCurrent()

        viewModel.onEmailChanged("")
        viewModel.onClaveChanged("1")
        assertTrue(!viewModel.iniciarSesion())
        assertNotNull(viewModel.uiState.value.emailError)
        assertNotNull(viewModel.uiState.value.claveError)

        viewModel.onEmailChanged("correo-invalido")
        viewModel.onClaveChanged("1234")
        assertTrue(!viewModel.iniciarSesion())
        assertNotNull(viewModel.uiState.value.emailError)

        viewModel.onEmailChanged("otro@example.com")
        viewModel.onClaveChanged("1234")
        assertTrue(!viewModel.iniciarSesion())
        assertNotNull(viewModel.uiState.value.errorGeneral)

        viewModel.onEmailChanged("juan@prismatec.cl")
        assertTrue(viewModel.iniciarSesion())
        runCurrent()
        assertEquals("USR-03", viewModel.uiState.value.usuarioLogueado?.id)
        assertNotNull(viewModel.uiState.value.empresa)
    }

    @Test
    fun cambiaPerfilModoOfflineYFinalizaSesion() = runTest {
        val application = RuntimeEnvironment.getApplication()
        val viewModel = AuthViewModel(application)
        runCurrent()
        if (viewModel.uiState.value.modoOfflineActivo) {
            viewModel.alternarModoOffline()
            runCurrent()
        }

        viewModel.cambiarPerfilPrototipo(LocalDatabaseRepository.usuarios.value.first { it.rol == RolUsuario.ADMINISTRADOR })
        runCurrent()
        assertEquals(RolUsuario.ADMINISTRADOR, viewModel.uiState.value.usuarioLogueado?.rol)

        viewModel.alternarModoOffline()
        runCurrent()

        viewModel.cerrarSesion()
        runCurrent()
        assertEquals(null, viewModel.uiState.value.usuarioLogueado)
    }
}
