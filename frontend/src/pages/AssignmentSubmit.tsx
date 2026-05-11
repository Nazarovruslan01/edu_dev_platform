import { useState, useEffect } from 'react'
import Editor from '@monaco-editor/react'
import { useApi } from '../hooks/useApi'
import { useExecutionWebSocket } from '../hooks/useWebSocket'

interface Assignment {
  id: string
  title: string
  description: string
  starterCode: string
  maxAttempts: number
  timeLimitMinutes: number
}

interface SubmissionResult {
  status: string
  score: number
  feedback: string
  output: string
  errorOutput: string
}

export default function AssignmentSubmit() {
  const [assignment, setAssignment] = useState<Assignment | null>(null)
  const [code, setCode] = useState('')
  const [loading, setLoading] = useState(false)
  const [result, setResult] = useState<SubmissionResult | null>(null)
  const { request } = useApi()
  const { connect, disconnect, connected, progress } = useExecutionWebSocket()

  useEffect(() => {
    // Load assignment demo
    setAssignment({
      id: 'demo',
      title: 'Hello World',
      description: 'Write a program that prints "Hello, World!"',
      starterCode: 'public class Main {\n    public static void main(String[] args) {\n        \n    }\n}',
      maxAttempts: 10,
      timeLimitMinutes: 60,
    })
    setCode('public class Main {\n    public static void main(String[] args) {\n        \n    }\n}')
  }, [])

  useEffect(() => {
    connect()
    return () => disconnect()
  }, [connect, disconnect])

  const handleSubmit = async () => {
    if (!assignment) return
    setLoading(true)
    setResult(null)

    try {
      const data = await request('/submissions', {
        method: 'POST',
        body: JSON.stringify({ assignmentId: assignment.id, code }),
      })
      setResult(data)
    } catch (err: any) {
      setResult({ status: 'ERROR', score: 0, feedback: err.message, output: '', errorOutput: '' })
    } finally {
      setLoading(false)
    }
  }

  const renderProgress = () => {
    if (!progress) return null

    return (
      <div style={{ marginTop: '1rem', padding: '1rem', background: '#1e1e1e', borderRadius: '4px', color: '#d4d4d4' }}>
        <div style={{ fontWeight: 'bold', marginBottom: '0.5rem' }}>
          {progress.type === 'STARTED' && `Running ${progress.totalTests} test(s)...`}
          {progress.type === 'TEST_COMPLETED' && `Test ${progress.testNumber}/${progress.totalTests}: ${progress.testName}`}
          {progress.type === 'FINISHED' && 'Finished'}
        </div>
        {progress.type === 'TEST_COMPLETED' && (
          <div style={{ color: progress.passed ? '#4ade80' : '#f87171' }}>
            {progress.passed ? '✓ PASS' : '✗ FAIL'}
            {progress.executionTimeMs > 0 && ` (${progress.executionTimeMs}ms)`}
          </div>
        )}
        {progress.type === 'FINISHED' && progress.feedback && (
          <pre style={{ whiteSpace: 'pre-wrap', marginTop: '0.5rem' }}>{progress.feedback}</pre>
        )}
      </div>
    )
  }

  if (!assignment) return <div>Loading...</div>

  return (
    <div>
      <h2>{assignment.title}</h2>
      <p>{assignment.description}</p>
      <div style={{ marginBottom: '0.5rem', display: 'flex', gap: '1rem', alignItems: 'center' }}>
        <button onClick={handleSubmit} className="btn btn-success" disabled={loading}>
          {loading ? 'Submitting...' : 'Submit Solution'}
        </button>
        <span style={{ color: connected ? '#4ade80' : '#f87171', fontSize: '0.875rem' }}>
          {connected ? 'WebSocket connected' : 'WebSocket disconnected'}
        </span>
      </div>

      <div className="editor-container">
        <div className="editor-pane" style={{ height: '400px' }}>
          <Editor
            height="100%"
            language="java"
            theme="vs-dark"
            value={code}
            onChange={(value) => setCode(value || '')}
            options={{ minimap: { enabled: false }, fontSize: 14, automaticLayout: true }}
          />
        </div>
      </div>

      {renderProgress()}

      {result && (
        <div style={{ marginTop: '1rem', padding: '1rem', background: '#1e1e1e', borderRadius: '4px' }}>
          <div style={{ fontWeight: 'bold', marginBottom: '0.5rem', color: result.status === 'PASSED' ? '#4ade80' : '#f87171' }}>
            Status: {result.status} | Score: {result.score}%
          </div>
          <pre style={{ whiteSpace: 'pre-wrap', color: '#d4d4d4' }}>{result.feedback}</pre>
          {result.output && (
            <div style={{ marginTop: '0.5rem' }}>
              <div style={{ fontWeight: 'bold', color: '#d4d4d4' }}>Output:</div>
              <pre style={{ whiteSpace: 'pre-wrap', color: '#d4d4d4' }}>{result.output}</pre>
            </div>
          )}
          {result.errorOutput && (
            <div style={{ marginTop: '0.5rem' }}>
              <div style={{ fontWeight: 'bold', color: '#f87171' }}>Errors:</div>
              <pre style={{ whiteSpace: 'pre-wrap', color: '#f87171' }}>{result.errorOutput}</pre>
            </div>
          )}
        </div>
      )}
    </div>
  )
}
