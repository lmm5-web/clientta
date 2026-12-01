// Fronteira (Parte 3 - Ana Clara): Tela administrativa para gestão de usuários, ativação de contas e perfis.
// Motivo: Permite ao administrador gerenciar o acesso de contas no sistema Clientta.
// Se sumir: Administradores não conseguem gerenciar usuários pela interface.

package com.example.clientta.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clientta.data.entity.UsuarioEntity
import com.example.clientta.ui.components.HeaderGlobal
import com.example.clientta.ui.theme.ClienttaBackground
import com.example.clientta.ui.theme.ClienttaPrimary
import com.example.clientta.ui.theme.ClienttaTextPrimary
import com.example.clientta.ui.theme.ClienttaTextSecondary
import com.example.clientta.ui.theme.ClienttaWhite
import com.example.clientta.viewmodel.AdminUsuariosViewModel

@Composable
fun AdminUsuariosScreen(
    viewModel: AdminUsuariosViewModel,
    onNavigateBack: () -> Unit
) {
    val usuarios by viewModel.usuarios.collectAsState()

    Scaffold(
        topBar = {
            HeaderGlobal(
                title = "Gerenciamento de Usuários",
                onBackClick = onNavigateBack
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(ClienttaBackground)
                .padding(16.dp)
        ) {
            if (usuarios.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Nenhum usuário cadastrado.", color = ClienttaTextSecondary)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(usuarios) { usuario ->
                        UsuarioAdminCard(
                            usuario = usuario,
                            onToggleAtivo = { viewModel.alternarStatusUsuario(usuario) },
                            onChangeTipo = { novoTipo -> viewModel.alterarTipoUsuario(usuario, novoTipo) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UsuarioAdminCard(
    usuario: UsuarioEntity,
    onToggleAtivo: () -> Unit,
    onChangeTipo: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = ClienttaWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = usuario.nome,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = ClienttaTextPrimary
            )

            Text(
                text = usuario.email,
                fontSize = 13.sp,
                color = ClienttaTextSecondary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Perfil: ${usuario.tipoUsuario} • ${if (usuario.ativo) "Ativo" else "Inativo"}",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (usuario.ativo) ClienttaPrimary else MaterialTheme.colorScheme.error
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onToggleAtivo,
                    modifier = Modifier.weight(1f).height(40.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (usuario.ativo) MaterialTheme.colorScheme.error else ClienttaPrimary
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(if (usuario.ativo) "Desativar" else "Ativar", fontSize = 12.sp, color = ClienttaWhite)
                }

                if (usuario.tipoUsuario != UsuarioEntity.TIPO_ADMIN) {
                    Button(
                        onClick = {
                            val proximo = if (usuario.tipoUsuario == UsuarioEntity.TIPO_CLIENTE) {
                                UsuarioEntity.TIPO_PROFISSIONAL
                            } else {
                                UsuarioEntity.TIPO_CLIENTE
                            }
                            onChangeTipo(proximo)
                        },
                        modifier = Modifier.weight(1f).height(40.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ClienttaPrimary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (usuario.tipoUsuario == UsuarioEntity.TIPO_CLIENTE) "Tornar Prof." else "Tornar Cliente",
                            fontSize = 11.sp,
                            color = ClienttaWhite
                        )
                    }
                }
            }
        }
    }
}
