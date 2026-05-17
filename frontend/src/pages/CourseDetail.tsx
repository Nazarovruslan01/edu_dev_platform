import { useEffect, useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import { CheckCircle2, Circle, Clock, FileCode2, BookOpen, ArrowLeft } from 'lucide-react'
import { useApi } from '@/hooks/useApi'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import type { CourseDto, LessonSummaryDto, AssignmentDto } from '@/types'

export default function CourseDetail() {
  const { id } = useParams<{ id: string }>()
  const [course, setCourse] = useState<CourseDto | null>(null)
  const [assignments, setAssignments] = useState<AssignmentDto[]>([])
  const [activeLesson, setActiveLesson] = useState<LessonSummaryDto | null>(null)
  const [loading, setLoading] = useState(true)
  const { request } = useApi()

  useEffect(() => {
    if (!id) return
    Promise.all([
      request(`/courses/${id}`),
      request(`/assignments/course/${id}`).catch(() => []),
    ])
      .then(([courseData, assignmentData]) => {
        setCourse(courseData)
        setAssignments(assignmentData)
        if (courseData.lessons?.length > 0) {
          setActiveLesson(courseData.lessons[0])
        }
      })
      .finally(() => setLoading(false))
  }, [id])

  if (loading) {
    return (
      <div className="max-w-7xl mx-auto px-4 py-10">
        <div className="animate-pulse space-y-4">
          <div className="h-8 bg-slate-200 rounded w-1/3" />
          <div className="h-64 bg-slate-200 rounded-lg" />
        </div>
      </div>
    )
  }

  if (!course) {
    return (
      <div className="max-w-7xl mx-auto px-4 py-20 text-center">
        <p className="text-slate-500">Course not found.</p>
        <Button asChild className="mt-4"><Link to="/courses">Back to Courses</Link></Button>
      </div>
    )
  }

  const completedCount = course.lessons.filter((l) => l.isCompleted).length

  return (
    <div className="max-w-7xl mx-auto px-4 py-8">
      <Link to="/courses" className="inline-flex items-center gap-1 text-sm text-slate-500 hover:text-slate-800 mb-6">
        <ArrowLeft className="h-4 w-4" /> Back to Courses
      </Link>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Main content */}
        <div className="lg:col-span-2 space-y-4">
          <div>
            <h1 className="text-2xl font-bold text-slate-900 mb-2">{course.title}</h1>
            <div className="flex items-center gap-3 text-sm text-slate-500">
              <span className="flex items-center gap-1">
                <BookOpen className="h-4 w-4" />
                {course.totalLessons} lessons
              </span>
              <span className="flex items-center gap-1">
                <Clock className="h-4 w-4" />
                {Math.round(course.totalDurationMinutes / 60)}h total
              </span>
              {completedCount > 0 && (
                <Badge variant="success">
                  {completedCount}/{course.totalLessons} completed
                </Badge>
              )}
            </div>
          </div>

          {/* Video player */}
          <div className="rounded-xl overflow-hidden bg-slate-900 aspect-video flex items-center justify-center">
            {course.videoUrl ? (
              <video
                src={course.videoUrl}
                controls
                className="w-full h-full object-contain"
              />
            ) : (
              <div className="text-center text-slate-500">
                <BookOpen className="h-12 w-12 mx-auto mb-2 text-slate-600" />
                <p className="text-sm">
                  {activeLesson ? 'No video for this lesson' : 'Select a lesson'}
                </p>
              </div>
            )}
          </div>

          {/* Active lesson info */}
          {activeLesson && (
            <Card>
              <CardHeader>
                <CardTitle className="text-base">{activeLesson.title}</CardTitle>
              </CardHeader>
              <CardContent>
                <p className="text-sm text-slate-500">{course.description}</p>
              </CardContent>
            </Card>
          )}

          {/* Assignments */}
          {assignments.length > 0 && (
            <Card>
              <CardHeader>
                <CardTitle className="text-base flex items-center gap-2">
                  <FileCode2 className="h-5 w-5 text-blue-600" />
                  Coding Assignments
                </CardTitle>
              </CardHeader>
              <CardContent className="space-y-3">
                {assignments.map((a) => (
                  <div key={a.id} className="flex items-center justify-between p-3 rounded-lg border hover:bg-slate-50">
                    <div>
                      <p className="text-sm font-medium text-slate-800">{a.title}</p>
                      <p className="text-xs text-slate-500 mt-0.5">{a.description?.slice(0, 80)}...</p>
                      <div className="flex items-center gap-2 mt-1">
                        {a.lastStatus && (
                          <Badge
                            variant={a.lastStatus === 'PASSED' ? 'success' : a.lastStatus === 'FAILED' ? 'destructive' : 'secondary'}
                            className="text-xs"
                          >
                            {a.lastStatus}
                          </Badge>
                        )}
                        <span className="text-xs text-slate-400">{a.attemptsUsed}/{a.maxAttempts} attempts</span>
                      </div>
                    </div>
                    <Button asChild size="sm">
                      <Link to={`/assignments/${a.id}/submit`}>Submit</Link>
                    </Button>
                  </div>
                ))}
              </CardContent>
            </Card>
          )}
        </div>

        {/* Lesson list sidebar */}
        <div>
          <Card className="sticky top-20">
            <CardHeader>
              <CardTitle className="text-base">Lessons</CardTitle>
            </CardHeader>
            <CardContent className="p-0">
              <div className="divide-y max-h-[60vh] overflow-y-auto">
                {course.lessons.map((lesson, idx) => (
                  <button
                    key={lesson.id}
                    onClick={() => setActiveLesson(lesson)}
                    className={`w-full text-left px-4 py-3 flex items-center gap-3 hover:bg-slate-50 transition-colors ${
                      activeLesson?.id === lesson.id ? 'bg-blue-50' : ''
                    }`}
                  >
                    {lesson.isCompleted ? (
                      <CheckCircle2 className="h-4 w-4 text-green-500 shrink-0" />
                    ) : (
                      <Circle className="h-4 w-4 text-slate-300 shrink-0" />
                    )}
                    <div className="flex-1 min-w-0">
                      <p className={`text-sm font-medium truncate ${
                        activeLesson?.id === lesson.id ? 'text-blue-600' : 'text-slate-700'
                      }`}>
                        {idx + 1}. {lesson.title}
                      </p>
                      {lesson.durationMinutes > 0 && (
                        <p className="text-xs text-slate-400 mt-0.5">{lesson.durationMinutes} min</p>
                      )}
                    </div>
                  </button>
                ))}
              </div>
            </CardContent>
          </Card>
        </div>
      </div>
    </div>
  )
}
