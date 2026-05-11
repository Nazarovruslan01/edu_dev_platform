import { useState } from 'react'
import Editor from '@monaco-editor/react'
import { useApi } from '../hooks/useApi'

const DEFAULT_CODE = `public class Main {
    public static void main(String[] args) {
        System.out.println("Hello, Java!");
    }
}`

export default function CodeEditor() {
  const [code, setCode] = useState(DEFAULT_CODE)
  const [output, setOutput] = useState('')
  const [loading, setLoading] = useState(false)
  const [stdin, setStdin] = useState('')
  const { request } = useApi()

  const runCode = async () => {
    setLoading(true)
    setOutput('Running...')

    try {
      const result = await request('/execute/java', {
        method: 'POST',
        body: JSON.stringify({ code, stdin }),
      })

      let display = ''
      if (result.compilationError) {
        display += `Compilation Error:\n${result.compilationError}\n\n`
      }
      if (result.output) {
        display += `Output:\n${result.output}\n\n`
      }
      if (result.errorOutput) {
        display += `Error:\n${result.errorOutput}\n\n`
      }
      display += `Status: ${result.status} | Time: ${result.executionTimeMs}ms`
      setOutput(display)
    } catch (err: any) {
      setOutput(`Error: ${err.message}`)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div>
      <div style={{ padding: '0 1rem', marginBottom: '0.5rem', display: 'flex', gap: '1rem', alignItems: 'center' }}>
        <button onClick={runCode} className="btn btn-success" disabled={loading}>
          {loading ? 'Running...' : 'Run Code'}
        </button>
        <input
          type="text"
          placeholder="Stdin input..."
          value={stdin}
          onChange={(e) => setStdin(e.target.value)}
          style={{ padding: '0.5rem', borderRadius: '4px', border: '1px solid #ddd', flex: 1, maxWidth: '300px' }}
        />
      </div>

      <div className="editor-container">
        <div className="editor-pane">
          <Editor
            height="100%"
            language="java"
            theme="vs-dark"
            value={code}
            onChange={(value) => setCode(value || '')}
            options={{
              minimap: { enabled: false },
              fontSize: 14,
              automaticLayout: true,
            }}
          />
        </div>
        <div className="output-pane">
          {output || 'Click "Run Code" to see output...'}
        </div>
      </div>
    </div>
  )
}
