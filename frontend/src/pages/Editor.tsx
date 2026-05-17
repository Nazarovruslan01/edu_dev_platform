import { useState } from 'react'
import MonacoEditor from '@monaco-editor/react'
import { Play } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { useApi } from '@/hooks/useApi'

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
    } catch (err: unknown) {
      setOutput(`Error: ${err instanceof Error ? err.message : 'Unknown error'}`)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="flex flex-col h-[calc(100vh-64px)]">
      <div className="bg-slate-800 border-b border-slate-700 px-4 py-2 flex items-center gap-3">
        <Button
          onClick={runCode}
          disabled={loading}
          size="sm"
          className="bg-green-600 hover:bg-green-700 text-white gap-2"
        >
          <Play className="h-4 w-4" />
          {loading ? 'Running...' : 'Run Code'}
        </Button>
        <Input
          placeholder="Stdin input..."
          value={stdin}
          onChange={(e) => setStdin(e.target.value)}
          className="max-w-xs h-8 bg-slate-700 border-slate-600 text-white placeholder:text-slate-400 text-sm"
        />
        <span className="text-slate-400 text-xs ml-auto">Java 21 • Sandboxed</span>
      </div>

      <div className="flex flex-1 overflow-hidden">
        <div className="flex-1">
          <MonacoEditor
            height="100%"
            language="java"
            theme="vs-dark"
            value={code}
            onChange={(value) => setCode(value || '')}
            options={{
              minimap: { enabled: false },
              fontSize: 14,
              automaticLayout: true,
              scrollBeyondLastLine: false,
            }}
          />
        </div>

        <div className="w-80 bg-slate-900 border-l border-slate-700 flex flex-col">
          <div className="px-4 py-2 bg-slate-800 border-b border-slate-700">
            <span className="text-slate-400 text-xs font-medium uppercase tracking-wide">Output</span>
          </div>
          <div className="flex-1 p-4 font-mono text-sm text-slate-300 overflow-y-auto whitespace-pre-wrap">
            {output || <span className="text-slate-500">Click "Run Code" to see output...</span>}
          </div>
        </div>
      </div>
    </div>
  )
}
