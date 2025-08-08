package com.example.exerciciocep

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.app.AlertDialog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnBuscarCep).setOnClickListener {
            val cep = findViewById<EditText>(R.id.edtCep).text.toString()

            // Professor , modifiquei o inputType no XML do edtCEP para Number para evitar letras
            if (cep.length != 8) {
                mostrarInformacoes("O CEP deve ter 8 dígitos para ser válido")
            } else {
                buscarCep(cep)
            }
        }

        findViewById<Button>(R.id.btnSalvar).setOnClickListener {
            val nome = findViewById<EditText>(R.id.edtNome).text.toString()
            val telefone = findViewById<EditText>(R.id.edtTelefone).text.toString()
            val email = findViewById<EditText>(R.id.edtEmail).text.toString()
            val cep = findViewById<EditText>(R.id.edtCep).text.toString()
            val logradouro = findViewById<EditText>(R.id.edtLogradouro).text.toString()
            val bairro = findViewById<EditText>(R.id.edtBairro).text.toString()
            val cidade = findViewById<EditText>(R.id.edtCidade).text.toString()
            val estado = findViewById<EditText>(R.id.edtEstado).text.toString()

            // Coloquei como campos obrigatórios , para evitar de o usuario não preencher
            if (nome.isEmpty() || telefone.isEmpty() || email.isEmpty() || cep.isEmpty()) {
                mostrarInformacoes("Preencha todos os campos obrigatórios.")

                // Professor, os EditText (logradouro, bairro, cidade, estado)
                // estão como somente leitura no XML para impedir que o usuário altere os dados
                // Também não permiti deixar os campos em branco para forçar o usuário a buscar o CEP antes de salvar.
            } else if (logradouro.isEmpty() || bairro.isEmpty() || cidade.isEmpty() || estado.isEmpty()) {
                mostrarInformacoes("Os campos de endereço não podem ficar em branco , busque seu endereço pelo CEP.")

                // Coloquei para evitar o usuario de digitar caracteres invalidos ou número maior que o permitido
            } else if (nome.any { it.isDigit() }) {
                mostrarInformacoes("Preencha somente com letras no nome.")
            } else if (telefone.any { it.isLetter() } || telefone.length != 11) {
                mostrarInformacoes("Preencha somente com números no telefone e deve conter 11 dígitos.")
            } else if (!email.contains("@") || !email.contains(".")) {
                mostrarInformacoes("Preencha com um e-mail válido.")
            } else {
                salvarContato(nome, telefone, email, cep, logradouro, bairro, cidade, estado)
            }

        }

    }

    fun salvarContato(
        nome: String,
        telefone: String,
        email: String,
        cep: String,
        logradouro: String,
        bairro: String,
        cidade: String,
        estado: String
    ) {
        val sharedPreferences = getSharedPreferences("dados_usuario", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()

        editor.putString("nome", nome)
        editor.putString("telefone", telefone)
        editor.putString("email", email)
        editor.putString("cep", cep)
        editor.putString("logradouro", logradouro)
        editor.putString("bairro", bairro)
        editor.putString("cidade", cidade)
        editor.putString("estado", estado)

        editor.apply()

        mostrarInformacoes("Os dados foram salvos com sucesso!")
        exibirContato()
    }

    fun mostrarInformacoes(mensagem: String) {
        // Criação do AlertDialog
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Informações")
            .setMessage(mensagem)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .setCancelable(true)
            .show()
    }

    fun exibirContato() {
        val sharedPreferences = getSharedPreferences("dados_usuario", Context.MODE_PRIVATE)
        val nome = sharedPreferences.getString("nome", "N/D")
        val telefone = sharedPreferences.getString("telefone", "N/D")
        val email = sharedPreferences.getString("email", "N/D")
        val cep = sharedPreferences.getString("cep", "N/D")
        val logradouro = sharedPreferences.getString("logradouro", "N/D")
        val bairro = sharedPreferences.getString("bairro", "N/D")
        val cidade = sharedPreferences.getString("cidade", "N/D")
        val estado = sharedPreferences.getString("estado", "N/D")

        val dados = """
            Nome: $nome
            Telefone: $telefone
            E-mail: $email
            CEP: $cep
            Logradouro: $logradouro
            Bairro: $bairro
            Cidade: $cidade
            Estado: $estado
        """.trimIndent()

        val builder = AlertDialog.Builder(this)
        builder.setTitle("Informações")
            .setMessage(dados)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .setCancelable(true)
            .show()
    }

    fun buscarCep(cep: String) {
        val url = "https://viacep.com.br/ws/$cep/json/"

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val resposta = URL(url).readText()
                withContext(Dispatchers.Main) {
                    respostaCep(resposta)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        applicationContext,
                        "Ocorreu um erro ao buscar o CEP digitado",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun respostaCep(resposta: String) {
        if (resposta.contains("erro")) {
            Toast.makeText(this, "O CEP digitado não foi encontrado", Toast.LENGTH_SHORT).show()
        } else {
            val jsonObject = JSONObject(resposta)

            findViewById<EditText>(R.id.edtLogradouro).setText(jsonObject.getString("logradouro"))
            findViewById<EditText>(R.id.edtBairro).setText(jsonObject.getString("bairro"))
            findViewById<EditText>(R.id.edtCidade).setText(jsonObject.getString("localidade"))
            findViewById<EditText>(R.id.edtEstado).setText(jsonObject.getString("estado"))
            findViewById<EditText>(R.id.edtUF).setText(jsonObject.getString("uf"))
        }
    }
}
