import { useEffect, useState, useRef, useCallback } from 'react'
import { useParams, Link } from 'react-router-dom'
import { Timer, CheckCircle2, XCircle, ArrowLeft, ArrowRight } from 'lucide-react'
import { useApi } from '@/hooks/useApi'
import { Card, CardContent, CardHeader, CardTitle, CardDescription } from '@/components/ui/card'
import { Button } from '@/components/ui/button'
import { Badge } from '@/components/ui/badge'
import { Progress } from '@/components/ui/progress'
import type { QuizDto } from '@/types'

type QuizState = 'loading' | 'error' | 'not-available' | 'ready' | 'in-progress' | 'completed'

interface QuizResult {
  score: number
  passed: boolean
  feedback?: string
}

function formatTime(seconds: number) {
  const m = Math.floor(seconds / 60)
  const s = seconds % 60
  return `${m}:${s.toString().padStart(2, '0')}`
}

export default function Quiz() {
  const { courseId, quizId } = useParams<{ courseId: string; quizId: string }>()
  const [quiz, setQuiz] = useState<QuizDto | null>(null)
  const [state, setState] = useState<QuizState>('loading')
  const [errorMsg, setErrorMsg] = useState('')
  const [currentIdx, setCurrentIdx] = useState(0)
  const [answers, setAnswers] = useState<Record<string, string[]>>({})
  const [timeLeft, setTimeLeft] = useState(0)
  const [result, setResult] = useState<QuizResult | null>(null)
  const [submitting, setSubmitting] = useState(false)
  const timerRef = useRef<ReturnType<typeof setInterval> | null>(null)
  const { request } = useApi()

  useEffect(() => {
    if (!quizId) return
    request(`/quizzes/${quizId}`)
      .then((data: QuizDto) => {
        setQuiz(data)
        setTimeLeft(data.timeLimitMinutes * 60)
        setState('ready')
      })
      .catch((err: Error) => {
        if (err.message.includes('404') || err.message.includes('HTTP 404')) {
          setState('not-available')
        } else {
          setErrorMsg(err.message)
          setState('error')
        }
      })
  }, [quizId])

  const submitQuiz = useCallback(async (currentAnswers: Record<string, string[]>) => {
    if (!quizId || submitting) return
    setSubmitting(true)
    if (timerRef.current) clearInterval(timerRef.current)

    try {
      const data = await request(`/quizzes/${quizId}/submit`, {
        method: 'POST',
        body: JSON.stringify({ answers: currentAnswers }),
      })
      setResult(data)
    } catch {
      const pct = quiz
        ? Math.round(
            (quiz.questions.filter((q) => {
              const ans = currentAnswers[q.id] ?? []
              const correct = q.options.filter((o) => (o as unknown as { isCorrect: boolean }).isCorrect).map((o) => o.id)
              return ans.length === correct.length && ans.every((a) => correct.includes(a))
            }).length / quiz.questions.length) * 100
          )
        : 0
      setResult({ score: pct, passed: pct >= (quiz?.passingScore ?? 70) })
    } finally {
      setSubmitting(false)
      setState('completed')
    }
  }, [quizId, quiz, submitting])

  const startQuiz = () => {
    setState('in-progress')
    timerRef.current = setInterval(() => {
      setTimeLeft((t) => {
        if (t <= 1) {
          clearInterval(timerRef.current!)
          submitQuiz(answers)
          return 0
        }
        return t - 1
      })
    }, 1000)
  }

  useEffect(() => () => { if (timerRef.current) clearInterval(timerRef.current) }, [])

  const toggleAnswer = (questionId: string, optionId: string, multi: boolean) => {
    setAnswers((prev) => {
      const current = prev[questionId] ?? []
      if (multi) {
        const next = current.includes(optionId)
          ? current.filter((id) => id !== optionId)
          : [...current, optionId]
        return { ...prev, [questionId]: next }
      }
      return { ...prev, [questionId]: [optionId] }
    })
  }

  if (state === 'loading') {
    return (
      <div className="max-w-3xl mx-auto px-4 py-10">
        <div className="animate-pulse space-y-4">
          <div className="h-8 bg-slate-200 rounded w-1/2" />
          <div className="h-48 bg-slate-200 rounded-lg" />
        </div>
      </div>
    )
  }

  if (state === 'not-available') {
    return (
      <div className="max-w-xl mx-auto px-4 py-20 text-center">
        <div className="p-4 bg-yellow-100 rounded-full w-16 h-16 flex items-center justify-center mx-auto mb-4">
          <Timer className="h-8 w-8 text-yellow-600" />
        </div>
        <h2 className="text-xl font-semibold text-slate-800 mb-2">Quiz Not Available</h2>
        <p className="text-slate-500 mb-6">This quiz is not available yet. Check back soon!</p>
        <Button asChild variant="outline">
          <Link to={`/courses/${courseId}`}><ArrowLeft className="h-4 w-4 mr-2" />Back to Course</Link>
        </Button>
      </div>
    )
  }

  if (state === 'error') {
    return (
      <div className="max-w-xl mx-auto px-4 py-20 text-center">
        <p className="text-red-600 mb-4">{errorMsg}</p>
        <Button asChild variant="outline"><Link to={`/courses/${courseId}`}>Back to Course</Link></Button>
      </div>
    )
  }

  if (!quiz) return null

  if (state === 'completed' && result) {
    return (
      <div className="max-w-xl mx-auto px-4 py-16 text-center">
        <div className={`p-4 rounded-full w-20 h-20 flex items-center justify-center mx-auto mb-6 ${result.passed ? 'bg-green-100' : 'bg-red-100'}`}>
          {result.passed
            ? <CheckCircle2 className="h-10 w-10 text-green-600" />
            : <XCircle className="h-10 w-10 text-red-600" />
          }
        </div>
        <h2 className="text-2xl font-bold mb-2">{result.passed ? 'Passed!' : 'Not Passed'}</h2>
        <p className="text-4xl font-bold mb-2 text-slate-800">{result.score}%</p>
        <p className="text-slate-500 mb-2">Passing score: {quiz.passingScore}%</p>
        {result.feedback && <p className="text-slate-600 mb-6">{result.feedback}</p>}
        <div className="flex gap-3 justify-center">
          <Button asChild variant="outline">
            <Link to={`/courses/${courseId}`}>Back to Course</Link>
          </Button>
          {!result.passed && (
            <Button onClick={() => { setCurrentIdx(0); setAnswers({}); setState('ready') }}>
              Try Again
            </Button>
          )}
        </div>
      </div>
    )
  }

  if (state === 'ready') {
    return (
      <div className="max-w-xl mx-auto px-4 py-16 text-center">
        <h2 className="text-2xl font-bold mb-2">{quiz.title}</h2>
        <p className="text-slate-500 mb-6">{quiz.description}</p>
        <div className="flex justify-center gap-6 mb-8 text-sm text-slate-600">
          <span>{quiz.questions.length} questions</span>
          <span>{quiz.timeLimitMinutes} min limit</span>
          <span>Pass at {quiz.passingScore}%</span>
        </div>
        <Button size="lg" onClick={startQuiz}>Start Quiz</Button>
      </div>
    )
  }

  const question = quiz.questions[currentIdx]
  const isMulti = question.type === 'MULTIPLE_CHOICE'
  const selected = answers[question.id] ?? []
  const progressPct = Math.round(((currentIdx + 1) / quiz.questions.length) * 100)
  const isLastQuestion = currentIdx === quiz.questions.length - 1

  return (
    <div className="max-w-2xl mx-auto px-4 py-8 space-y-4">
      <div className="flex items-center justify-between">
        <span className="text-sm text-slate-500">Question {currentIdx + 1} of {quiz.questions.length}</span>
        <span className={`flex items-center gap-1 text-sm font-mono font-medium ${timeLeft < 120 ? 'text-red-600' : 'text-slate-600'}`}>
          <Timer className="h-4 w-4" />
          {formatTime(timeLeft)}
        </span>
      </div>

      <Progress value={progressPct} className="h-2" />

      <Card>
        <CardHeader>
          <div className="flex items-center gap-2 mb-1">
            <Badge variant="secondary">{isMulti ? 'Multiple choice' : 'Single choice'}</Badge>
            <Badge variant="outline">{question.points} pt{question.points !== 1 ? 's' : ''}</Badge>
          </div>
          <CardTitle className="text-base leading-snug">{question.text}</CardTitle>
          {isMulti && <CardDescription>Select all that apply</CardDescription>}
        </CardHeader>
        <CardContent className="space-y-2">
          {question.options.map((opt) => {
            const isSelected = selected.includes(opt.id)
            return (
              <button
                key={opt.id}
                onClick={() => toggleAnswer(question.id, opt.id, isMulti)}
                className={`w-full text-left px-4 py-3 rounded-lg border text-sm transition-colors ${
                  isSelected
                    ? 'border-blue-500 bg-blue-50 text-blue-800 font-medium'
                    : 'border-slate-200 hover:border-slate-300 hover:bg-slate-50'
                }`}
              >
                {opt.text}
              </button>
            )
          })}
        </CardContent>
      </Card>

      <div className="flex justify-between">
        <Button
          variant="outline"
          disabled={currentIdx === 0}
          onClick={() => setCurrentIdx((i) => i - 1)}
        >
          <ArrowLeft className="h-4 w-4 mr-1" /> Previous
        </Button>

        {isLastQuestion ? (
          <Button
            onClick={() => submitQuiz(answers)}
            disabled={submitting}
            className="bg-green-600 hover:bg-green-700"
          >
            {submitting ? 'Submitting...' : 'Submit Quiz'}
          </Button>
        ) : (
          <Button onClick={() => setCurrentIdx((i) => i + 1)}>
            Next <ArrowRight className="h-4 w-4 ml-1" />
          </Button>
        )}
      </div>
    </div>
  )
}
