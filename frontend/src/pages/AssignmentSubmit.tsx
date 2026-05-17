import { useState, useEffect } from 'react'
import { useParams, Link } from 'react-router-dom'
import MonacoEditor from '@monaco-editor/react'
import { CheckCircle2, XCircle, Wifi, WifiOff, ArrowLeft, Send } from 'lucide-react'
import { useApi } from '@/hooks/useApi'
import { useExecutionWebSocket } from '@/hooks/useWebSocket'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Progress } from '@/components/ui/progress'
import type { AssignmentDto } from '@/types'

interface SubmissionResult {
  status: string
  score: number
  feedback: string
  output: string
  errorOutput: string
}

export default function AssignmentSubmit() {
  const { id } = useParams<{ id: string }>()
  const [assignment, setAssignment] = useState<AssignmentDto | null>(null)
  const [code, setCode] = useState('')
  const [loadingAssignment, setLoadingAssignment] = useState(true)
  const [loadError, setLoadError] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [result, setResult] = useState<SubmissionResult | null>(null)
  const { request } = useApi()
  const { connect, disconnect, connected, progress, setProgress } = useExecutionWebSocket()

  useEffect(() => {
    if (!id) return
    request(`/assignments/${id}`)
      .then((data: AssignmentDto) => {
        setAssignment(data)
        setCode(data.starterCode ?? 'public class Main {\n    public static void main(String[] args) {\n        \n    }\n}')
      })
      .catch((err: Error) => setLoadError(err.message))
      .finally(() => setLoadingAssignment(false))
  }, [id])

  useEffect(() => {
    connect()
    return () => disconnect()
  }, [connect, disconnect])

  const handleSubmit = async () => {
    if (!assignment) return
    setSubmitting(true)
    setResult(null)
    setProgress(null)

    try {
      const data = await request('/submissions', {
        method: 'POST',
        body: JSON.stringify({ assignmentId: assignment.id, code }),
      })
      setResult(data)
    } catch (err: unknown) {
      setResult({
        status: 'ERROR',
        score: 0,
        feedback: err instanceof Error ? err.message : 'Submission failed',
        output: '',
        errorOutput: '',
      })
    } finally {
      setSubmitting(false)
    }
  }

  if (loadingAssignment) {
    return (
      <div className="max-w-7xl mx-auto px-4 py-10">
        <div className="animate-pulse space-y-4">
          <div className="h-8 bg-slate-200 rounded w-1/3" />
          <div className="h-96 bg-slate-200 rounded-lg" />
        </div>
      </div>
    )
  }

  if (loadError || !assignment) {
    return (
      <div className="max-w-7xl mx-auto px-4 py-20 text-center">
        <p className="text-red-600 mb-4">{loadError || 'Assignment not found'}</p>
        <Button asChild variant="outline"><Link to="/courses">Back to Courses</Link></Button>
      </div>
    )
  }

  const attemptsLeft = assignment.maxAttempts - assignment.attemptsUsed
  const progressPct = progress?.totalTests
    ? Math.round((progress.testNumber / progress.totalTests) * 100)
    : 0

  return (
    <div className="max-w-7xl mx-auto px-4 py-6">
      <Link to="/courses" className="inline-flex items-center gap-1 text-sm text-slate-500 hover:text-slate-800 mb-4">
        <ArrowLeft className="h-4 w-4" /> Back
      </Link>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Left panel: assignment info + result */}
        <div className="space-y-4">
          <Card>
            <CardHeader>
              <CardTitle className="text-base">{assignment.title}</CardTitle>
              <div className="flex flex-wrap gap-2 mt-1">
                {assignment.lastStatus && (
                  <Badge variant={assignment.lastStatus === 'PASSED' ? 'success' : assignment.lastStatus === 'FAILED' ? 'destructive' : 'secondary'}>
                    {assignment.lastStatus}
                  </Badge>
                )}
                <Badge variant="outline" className="text-xs">
                  {attemptsLeft} attempt{attemptsLeft !== 1 ? 's' : ''} left
                </Badge>
              </div>
            </CardHeader>
            <CardContent className="space-y-3 text-sm">
              <p className="text-slate-600">{assignment.description}</p>
              {assignment.instructions && (
                <div className="bg-slate-50 rounded-md p-3 text-slate-700 whitespace-pre-wrap text-xs border">
                  {assignment.instructions}
                </div>
              )}
              <div className="flex items-center gap-2 text-xs text-slate-500">
                {connected ? (
                  <><Wifi className="h-3.5 w-3.5 text-green-500" /> Live results enabled</>
                ) : (
                  <><WifiOff className="h-3.5 w-3.5 text-slate-400" /> Connecting...</>
                )}
              </div>
            </CardContent>
          </Card>

          {/* Progress during execution */}
          {progress && (
            <Card className="border-blue-200 bg-blue-50">
              <CardContent className="pt-4 space-y-3">
                {progress.type === 'STARTED' && (
                  <p className="text-sm font-medium text-blue-800">
                    Running {progress.totalTests} test{progress.totalTests !== 1 ? 's' : ''}...
                  </p>
                )}
                {progress.type === 'TEST_COMPLETED' && (
                  <>
                    <div className="flex items-center justify-between text-sm">
                      <span className="text-slate-700">Test {progress.testNumber}/{progress.totalTests}</span>
                      <span className={progress.passed ? 'text-green-600 font-medium' : 'text-red-600 font-medium'}>
                        {progress.passed ? '✓ Pass' : '✗ Fail'}
                      </span>
                    </div>
                    <Progress value={progressPct} className="h-2" />
                    {progress.executionTimeMs > 0 && (
                      <p className="text-xs text-slate-500">{progress.executionTimeMs}ms</p>
                    )}
                  </>
                )}
                {progress.type === 'FINISHED' && progress.feedback && (
                  <p className="text-sm text-slate-700 whitespace-pre-wrap">{progress.feedback}</p>
                )}
              </CardContent>
            </Card>
          )}

          {/* Final result */}
          {result && (
            <Card className={result.status === 'PASSED' ? 'border-green-200 bg-green-50' : 'border-red-200 bg-red-50'}>
              <CardContent className="pt-4 space-y-2">
                <div className="flex items-center gap-2">
                  {result.status === 'PASSED'
                    ? <CheckCircle2 className="h-5 w-5 text-green-600" />
                    : <XCircle className="h-5 w-5 text-red-600" />
                  }
                  <span className={`font-semibold ${result.status === 'PASSED' ? 'text-green-800' : 'text-red-800'}`}>
                    {result.status} — {result.score}%
                  </span>
                </div>
                {result.feedback && (
                  <p className="text-sm text-slate-700 whitespace-pre-wrap">{result.feedback}</p>
                )}
                {result.output && (
                  <pre className="text-xs bg-slate-900 text-green-400 rounded p-2 overflow-auto max-h-32">{result.output}</pre>
                )}
                {result.errorOutput && (
                  <pre className="text-xs bg-slate-900 text-red-400 rounded p-2 overflow-auto max-h-32">{result.errorOutput}</pre>
                )}
              </CardContent>
            </Card>
          )}
        </div>

        {/* Right panel: editor */}
        <div className="lg:col-span-2 space-y-3">
          <div className="flex items-center justify-between">
            <span className="text-sm font-medium text-slate-700">{assignment.courseTitle}</span>
            <Button
              onClick={handleSubmit}
              disabled={submitting || attemptsLeft <= 0}
              className="gap-2 bg-green-600 hover:bg-green-700"
            >
              <Send className="h-4 w-4" />
              {submitting ? 'Submitting...' : 'Submit Solution'}
            </Button>
          </div>

          <div className="rounded-xl overflow-hidden border border-slate-200 h-[calc(100vh-220px)] min-h-[400px]">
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
        </div>
      </div>
    </div>
  )
}
