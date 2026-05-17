import { useState, useEffect } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import MonacoEditor from '@monaco-editor/react'
import { ArrowLeft } from 'lucide-react'
import { useApi } from '@/hooks/useApi'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Textarea } from '@/components/ui/textarea'
import { Card, CardContent, CardHeader, CardTitle, CardDescription } from '@/components/ui/card'
import type { CourseDto } from '@/types'

const DEFAULT_STARTER = `public class Main {
    public static void main(String[] args) {
        // Your code here
    }
}`

export default function CreateAssignment() {
  const [courses, setCourses] = useState<CourseDto[]>([])
  const [courseId, setCourseId] = useState('')
  const [title, setTitle] = useState('')
  const [description, setDescription] = useState('')
  const [instructions, setInstructions] = useState('')
  const [starterCode, setStarterCode] = useState(DEFAULT_STARTER)
  const [maxAttempts, setMaxAttempts] = useState(10)
  const [timeLimitMinutes, setTimeLimitMinutes] = useState(60)
  const [loading, setLoading] = useState(false)
  const [coursesLoading, setCoursesLoading] = useState(true)
  const [error, setError] = useState('')
  const { request } = useApi()
  const navigate = useNavigate()

  useEffect(() => {
    request('/courses/my')
      .then((data: CourseDto[]) => {
        setCourses(data)
        if (data.length > 0) setCourseId(data[0].id)
      })
      .catch((err: Error) => setError(err.message))
      .finally(() => setCoursesLoading(false))
  }, [])

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    if (!title.trim() || !courseId) return
    setLoading(true)
    setError('')

    try {
      await request('/assignments', {
        method: 'POST',
        body: JSON.stringify({
          title: title.trim(),
          description: description.trim(),
          instructions: instructions.trim(),
          starterCode,
          maxAttempts,
          timeLimitMinutes,
          course: { id: courseId },
        }),
      })
      navigate('/instructor')
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to create assignment')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="max-w-3xl mx-auto px-4 py-10">
      <Link to="/instructor" className="inline-flex items-center gap-1 text-sm text-slate-500 hover:text-slate-800 mb-6">
        <ArrowLeft className="h-4 w-4" /> Back to Dashboard
      </Link>

      <Card>
        <CardHeader>
          <CardTitle>Create New Assignment</CardTitle>
          <CardDescription>Set up a coding assignment for your students</CardDescription>
        </CardHeader>

        <CardContent>
          {error && (
            <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-md text-sm mb-4">
              {error}
            </div>
          )}

          <form onSubmit={handleSubmit} className="space-y-5">
            <div className="space-y-1.5">
              <Label htmlFor="course">Course *</Label>
              {coursesLoading ? (
                <div className="h-10 bg-slate-100 animate-pulse rounded-md" />
              ) : courses.length === 0 ? (
                <p className="text-sm text-red-600">
                  No courses yet. <Link to="/instructor/courses/new" className="underline">Create a course first.</Link>
                </p>
              ) : (
                <select
                  id="course"
                  value={courseId}
                  onChange={(e) => setCourseId(e.target.value)}
                  className="flex h-10 w-full rounded-md border border-slate-200 bg-white px-3 py-2 text-sm focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-blue-500"
                  required
                >
                  {courses.map((c) => (
                    <option key={c.id} value={c.id}>{c.title}</option>
                  ))}
                </select>
              )}
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="title">Assignment Title *</Label>
              <Input
                id="title"
                placeholder="e.g. Fibonacci Sequence"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                required
              />
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="description">Short Description</Label>
              <Textarea
                id="description"
                placeholder="Brief summary of the assignment"
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                rows={2}
              />
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="instructions">Detailed Instructions</Label>
              <Textarea
                id="instructions"
                placeholder="Step-by-step instructions, constraints, examples..."
                value={instructions}
                onChange={(e) => setInstructions(e.target.value)}
                rows={4}
              />
            </div>

            <div className="space-y-1.5">
              <Label>Starter Code</Label>
              <div className="rounded-lg overflow-hidden border border-slate-200 h-52">
                <MonacoEditor
                  height="100%"
                  language="java"
                  theme="vs-dark"
                  value={starterCode}
                  onChange={(v) => setStarterCode(v || '')}
                  options={{ minimap: { enabled: false }, fontSize: 13, automaticLayout: true }}
                />
              </div>
            </div>

            <div className="grid grid-cols-2 gap-4">
              <div className="space-y-1.5">
                <Label htmlFor="attempts">Max Attempts</Label>
                <Input
                  id="attempts"
                  type="number"
                  min={1}
                  max={100}
                  value={maxAttempts}
                  onChange={(e) => setMaxAttempts(Number(e.target.value))}
                />
              </div>
              <div className="space-y-1.5">
                <Label htmlFor="time">Time Limit (minutes)</Label>
                <Input
                  id="time"
                  type="number"
                  min={5}
                  max={480}
                  value={timeLimitMinutes}
                  onChange={(e) => setTimeLimitMinutes(Number(e.target.value))}
                />
              </div>
            </div>

            <div className="flex gap-3 pt-2">
              <Button type="button" variant="outline" onClick={() => navigate('/instructor')} className="flex-1">
                Cancel
              </Button>
              <Button type="submit" disabled={loading || !title.trim() || !courseId || courses.length === 0} className="flex-1">
                {loading ? 'Creating...' : 'Create Assignment'}
              </Button>
            </div>
          </form>
        </CardContent>
      </Card>
    </div>
  )
}
