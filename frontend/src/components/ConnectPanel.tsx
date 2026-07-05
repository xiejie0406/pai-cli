import { FormEvent, useState } from 'react'
import type { RuntimeConfig } from '../types/runtime'

type ConnectPanelProps = {
  initialConfig: RuntimeConfig
  error: string | null
  connecting: boolean
  onConnect: (config: RuntimeConfig) => void
}

export function ConnectPanel({ initialConfig, error, connecting, onConnect }: ConnectPanelProps) {
  const [baseUrl, setBaseUrl] = useState(initialConfig.baseUrl)
  const [apiKey, setApiKey] = useState(initialConfig.apiKey)

  const submit = (event: FormEvent) => {
    event.preventDefault()
    onConnect({ baseUrl, apiKey })
  }

  return (
    <main className="connect-shell">
      <form className="connect-panel" onSubmit={submit}>
        <div>
          <p className="eyebrow">PaiCLI</p>
          <h1>Web Console</h1>
          <p className="muted">连接本机 Runtime API，开始一个图形化 Agent 会话。</p>
        </div>

        <label className="field">
          <span>Runtime API URL</span>
          <input
            value={baseUrl}
            onChange={(event) => setBaseUrl(event.target.value)}
            placeholder="留空使用本地代理，或填 http://localhost:8080"
          />
          <small>这里是 PaiCLI Runtime API 地址，不是 Minimax / OpenAI / Anthropic 等模型 API 地址。</small>
        </label>

        <label className="field">
          <span>API Key</span>
          <input
            value={apiKey}
            onChange={(event) => setApiKey(event.target.value)}
            type="password"
            placeholder="PAICLI_RUNTIME_API_KEY"
          />
        </label>

        {error && <div className="alert">{error}</div>}

        <button className="primary-action" disabled={connecting || !apiKey.trim()} type="submit">
          {connecting ? 'Connecting...' : 'Connect'}
        </button>
      </form>
    </main>
  )
}
