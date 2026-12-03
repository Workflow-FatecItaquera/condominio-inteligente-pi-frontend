package org.example.condominio.presentation.imagem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState

/*
 * Implementacao Web do seletor de imagens.
 *
 * Fica em `webMain`, o source set compartilhado entre os targets `js` e `wasmJs`, por isso
 * so usa o que existe nos dois: `kotlin.js.JsAny` e `js("...")` em funcoes de nivel superior
 * (unico formato aceito pelo Kotlin/Wasm). Nenhuma API exclusiva de Kotlin/JS (`dynamic`,
 * `asDynamic`, `unsafeCast`) e nenhuma biblioteca extra.
 *
 * Toda a parte do navegador (criar o <input type="file">, ler o arquivo) fica em um unico
 * trecho de JavaScript. Para o Kotlin ele devolve um objeto simples, lido por funcoes
 * auxiliares que retornam apenas String ou Int. Os bytes atravessam a fronteira como uma
 * "binary string" (um caractere por byte), convertida de volta para ByteArray no Kotlin.
 */

private const val ATRIBUTO_ACCEPT = "image/jpeg,image/png"

/**
 * Seletor de imagens do navegador.
 *
 * Cada chamada a [SeletorImagem.abrir] abre o seletor de arquivos do navegador e, ao final,
 * invoca [aoConcluir] exatamente uma vez com [ResultadoSelecao.Selecionada],
 * [ResultadoSelecao.Cancelada] ou [ResultadoSelecao.Falha]. O callback e executado na thread
 * principal do navegador, podendo atualizar estados do Compose diretamente.
 *
 * Chame `abrir()` somente a partir de um clique ou toque do usuario; navegadores bloqueiam
 * o seletor quando nao ha interacao do usuario.
 *
 * @param limiteBytes tamanho maximo aceito (padrao: [LIMITE_IMAGEM_PADRAO_BYTES], 1 MB).
 * @param aoConcluir recebe o resultado de cada selecao.
 */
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

/** Le `objeto[campo]` como texto; vazio se ausente. */
private fun campoTexto(objeto: JsAny, campo: String): String =
    js("(objeto[campo] === undefined || objeto[campo] === null) ? '' : String(objeto[campo])")

/**
 * Cria um <input type="file"> novo a cada chamada (assim escolher de novo o mesmo arquivo
 * sempre dispara a selecao), abre o seletor e chama [retorno] uma unica vez com um objeto
 * `{ status, nome, tipo, tamanho, dados }`.
 *
 * status: "ok" | "cancelado" | "tipo" | "tamanho" | "erro" | "indisponivel".
 * O tipo e o tamanho sao conferidos antes da leitura, para nao carregar arquivos grandes.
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
