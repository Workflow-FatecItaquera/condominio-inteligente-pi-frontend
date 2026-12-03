package org.example.condominio.presentation.imagem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState

/*
 * Fica em `webMain`, compartilhado por `js` e `wasmJs`: usa apenas `JsAny` e `js("...")` em funções de nível
 * superior, o formato aceito pelo Kotlin/Wasm. Os bytes chegam do navegador como texto binário.
 */

private const val ATRIBUTO_ACCEPT = "image/jpeg,image/png"

/** Chame `abrir()` somente a partir de um clique: o navegador bloqueia o seletor sem interação do usuário. */
@Composable
actual fun rememberSeletorImagem(
    limiteBytes: Int,
    aoConcluir: (ResultadoSelecao) -> Unit,
): SeletorImagem {
    val callbackAtual = rememberUpdatedState(aoConcluir)
    return remember(limiteBytes) { SeletorImagemWeb(limiteBytes, callbackAtual) }
}

private class SeletorImagemWeb(
    private val limiteBytes: Int,
    private val callback: State<(ResultadoSelecao) -> Unit>,
) : SeletorImagem {

    override fun abrir() {
        try {
            abrirSeletorJs(
                ATRIBUTO_ACCEPT,
                TIPOS_IMAGEM_ACEITOS.joinToString(","),
                limiteBytes,
            ) { objeto -> entregar(converter(objeto, limiteBytes)) }
        } catch (e: Throwable) {
            entregar(falhaDaSelecao(MotivoFalhaSelecao.SELETOR_INDISPONIVEL, limiteBytes))
        }
    }

    private fun entregar(resultado: ResultadoSelecao) {
        callback.value(resultado)
    }
}

private fun converter(objeto: JsAny?, limiteBytes: Int): ResultadoSelecao {
    if (objeto == null) return falhaDaSelecao(MotivoFalhaSelecao.ERRO_LEITURA, limiteBytes)
    return try {
        when (campoTexto(objeto, "status")) {
            "cancelado" -> ResultadoSelecao.Cancelada
            "tipo" -> falhaDaSelecao(MotivoFalhaSelecao.TIPO_NAO_SUPORTADO, limiteBytes)
            "tamanho" -> falhaDaSelecao(MotivoFalhaSelecao.ARQUIVO_MUITO_GRANDE, limiteBytes)
            "indisponivel" -> falhaDaSelecao(MotivoFalhaSelecao.SELETOR_INDISPONIVEL, limiteBytes)
            "ok" -> {
                val dados = campoTexto(objeto, "dados")
                val bytes = ByteArray(dados.length) { indice -> dados[indice].code.toByte() }
                // O tipo informado pelo navegador vem da extensao: vale o conteudo.
                resultadoDaLeitura(campoTexto(objeto, "nome"), bytes, limiteBytes)
            }
            else -> falhaDaSelecao(MotivoFalhaSelecao.ERRO_LEITURA, limiteBytes)
        }
    } catch (e: Throwable) {
        falhaDaSelecao(MotivoFalhaSelecao.ERRO_LEITURA, limiteBytes)
    }
}

private fun campoTexto(objeto: JsAny, campo: String): String =
    js("(objeto[campo] === undefined || objeto[campo] === null) ? '' : String(objeto[campo])")

/**
 * Cria um `<input type="file">` novo a cada chamada, para que escolher o mesmo arquivo dispare de novo.
 * Tipo e tamanho são conferidos antes da leitura.
 */
private fun abrirSeletorJs(
    aceitar: String,
    tiposPermitidos: String,
    limite: Int,
    retorno: (JsAny?) -> Unit,
): Unit = js(
    """(function () {
  var finalizado = false;
  var entrada = null;
  function concluir(resultado) {
    if (finalizado) return;
    finalizado = true;
    try { if (entrada && entrada.parentNode) entrada.parentNode.removeChild(entrada); } catch (e) {}
    retorno(resultado);
  }
  try {
    entrada = document.createElement('input');
    entrada.type = 'file';
    entrada.accept = aceitar;
    entrada.style.display = 'none';
    entrada.addEventListener('cancel', function () { concluir({ status: 'cancelado' }); });
    entrada.addEventListener('change', function () {
      var arquivo = (entrada.files && entrada.files.length > 0) ? entrada.files[0] : null;
      if (!arquivo) { concluir({ status: 'cancelado' }); return; }
      var tipo = String(arquivo.type || '').toLowerCase();
      if (tiposPermitidos.split(',').indexOf(tipo) < 0) {
        concluir({ status: 'tipo', nome: arquivo.name, tipo: tipo });
        return;
      }
      if (arquivo.size > limite) {
        concluir({ status: 'tamanho', nome: arquivo.name, tipo: tipo, tamanho: arquivo.size });
        return;
      }
      var leitor = new FileReader();
      leitor.onload = function () {
        try {
          var octetos = new Uint8Array(leitor.result);
          var partes = [];
          for (var i = 0; i < octetos.length; i += 32768) {
            partes.push(String.fromCharCode.apply(null, octetos.subarray(i, i + 32768)));
          }
          concluir({ status: 'ok', nome: arquivo.name, tipo: tipo, tamanho: octetos.length, dados: partes.join('') });
        } catch (e) {
          concluir({ status: 'erro', mensagem: String(e) });
        }
      };
      leitor.onerror = function () { concluir({ status: 'erro', mensagem: String(leitor.error || '') }); };
      leitor.onabort = function () { concluir({ status: 'erro', mensagem: 'leitura abortada' }); };
      leitor.readAsArrayBuffer(arquivo);
    });
    document.body.appendChild(entrada);
    entrada.click();
  } catch (e) {
    concluir({ status: 'indisponivel', mensagem: String(e) });
  }
})()"""
)
