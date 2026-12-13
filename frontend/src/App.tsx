import { useState } from 'react'
import type { FormEvent } from 'react'

interface Produto {
  id: string
  sku: string
  nome: string
  preco: number
}

async function requisicao(
    url: string,
    opcoes?: RequestInit,
): Promise<Produto> {
  const resposta = await fetch(url, opcoes)

  if (!resposta.ok) {
    const dados = await resposta.json().catch(() => null)

    throw new Error(
        dados?.erro ??
        `Erro na requisição: HTTP ${resposta.status}`,
    )
  }

  return resposta.json()
}

function App() {
  const [sku, setSku] = useState('')
  const [nome, setNome] = useState('')
  const [preco, setPreco] = useState('')
  const [id, setId] = useState('')
  const [produto, setProduto] = useState<Produto | null>(null)
  const [carregando, setCarregando] = useState(false)
  const [erro, setErro] = useState('')
  const [mensagem, setMensagem] = useState('')

  async function cadastrar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()

    setCarregando(true)
    setErro('')
    setMensagem('')
    setProduto(null)

    try {
      const dados = await requisicao('/api/produtos', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          sku,
          nome,
          preco: Number(preco),
        }),
      })

      setProduto(dados)
      setId(dados.id)
      setMensagem('Produto cadastrado com sucesso!')
      setSku('')
      setNome('')
      setPreco('')
    } catch (falha) {
      setErro(
          falha instanceof Error
              ? falha.message
              : 'Erro ao cadastrar produto',
      )
    } finally {
      setCarregando(false)
    }
  }

  async function consultar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()

    setCarregando(true)
    setErro('')
    setMensagem('')
    setProduto(null)

    try {
      const dados = await requisicao(
          `/api/produtos/${encodeURIComponent(id.trim())}`,
      )

      setProduto(dados)
      setMensagem('Produto localizado com sucesso!')
    } catch (falha) {
      setErro(
          falha instanceof Error
              ? falha.message
              : 'Erro ao consultar produto',
      )
    } finally {
      setCarregando(false)
    }
  }

  return (
      <main style={{ maxWidth: 800, margin: '40px auto', padding: 24 }}>
        <h1>Nexus Commerce</h1>
        <p>Gerenciamento de catálogo de produtos</p>

        <hr />

        <h2>Cadastrar produto</h2>

        <form onSubmit={cadastrar}>
          <div>
            <label htmlFor="sku">SKU</label>
            <br />
            <input
                id="sku"
                value={sku}
                onChange={(e) => setSku(e.target.value)}
                required
            />
          </div>

          <div>
            <label htmlFor="nome">Nome</label>
            <br />
            <input
                id="nome"
                value={nome}
                onChange={(e) => setNome(e.target.value)}
                required
            />
          </div>

          <div>
            <label htmlFor="preco">Preço</label>
            <br />
            <input
                id="preco"
                type="number"
                min="0"
                step="0.01"
                value={preco}
                onChange={(e) => setPreco(e.target.value)}
                required
            />
          </div>

          <br />

          <button type="submit" disabled={carregando}>
            Cadastrar produto
          </button>
        </form>

        <hr />

        <h2>Consultar produto</h2>

        <form onSubmit={consultar}>
          <label htmlFor="id">Identificador do produto</label>
          <br />

          <input
              id="id"
              value={id}
              onChange={(e) => setId(e.target.value)}
              required
              style={{ width: '100%', maxWidth: 400 }}
          />

          <br />
          <br />

          <button type="submit" disabled={carregando}>
            Consultar produto
          </button>
        </form>

        {carregando && <p role="status">Processando...</p>}

        {mensagem && (
            <p role="status" style={{ color: 'green' }}>
              {mensagem}
            </p>
        )}

        {erro && (
            <p role="alert" style={{ color: 'red' }}>
              {erro}
            </p>
        )}

        {produto && (
            <section>
              <h2>Dados do produto</h2>
              <p><strong>ID:</strong> {produto.id}</p>
              <p><strong>SKU:</strong> {produto.sku}</p>
              <p><strong>Nome:</strong> {produto.nome}</p>
              <p>
                <strong>Preço:</strong>{' '}
                {produto.preco.toLocaleString('pt-BR', {
                  style: 'currency',
                  currency: 'BRL',
                })}
              </p>
            </section>
        )}
      </main>
  )
}

export default App
