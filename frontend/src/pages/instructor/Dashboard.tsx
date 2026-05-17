import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { Plus, BookOpen, Clock, FileCode2 } from 'lucide-react'
import { useApi } from '@/hooks/useApi'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import type { CourseDto } from '@/types'

export default function InstructorDashboard() {
  const [courses, setCourses] = useState<CourseDto[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const { request } = useApi()

  useEffect(() => {
    request('/courses/my')
      .then(setCourses)
      .catch((err: Error) => setError(err.message))
      .finally(() => setLoading(false))
  }, [])

  return (
    <div className="max-w-7xl mx-auto px-4 py-10">
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-3xl font-bold text-slate-900">Instructor Dashboard</h1>
          <p className="text-slate-500 mt-1">Manage your courses and assignments</p>
        </div>
        <div className="flex gap-3">
          <Button asChild variant="outline">
            <Link to="/instructor/assignments/new">
              <FileCode2 className="h-4 w-4 mr-2" />
              New Assignment
            </Link>
          </Button>
          <Button asChild>
            <Link to="/instructor/courses/new">
              <Plus className="h-4 w-4 mr-2" />
              New Course
            </Link>
          </Button>
        </div>
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-md mb-6">
          {error}
        </div>
      )}

      {loading && (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
          {Array.from({ length: 3 }).map((_, i) => (
            <div key={i} className="rounded-lg border bg-white shadow-sm p-6 animate-pulse space-y-3">
              <div className="h-5 bg-slate-200 rounded w-3/4" />
              <div className="h-4 bg-slate-200 rounded w-1/2" />
              <div className="h-4 bg-slate-200 rounded w-1/4" />
            </div>
          ))}
        </div>
      )}

      {!loading && courses.length === 0 && !error && (
        <div className="text-center py-20 border-2 border-dashed border-slate-200 rounded-xl">
          <BookOpen className="h-12 w-12 mx-auto mb-4 text-slate-300" />
          <h3 className="text-lg font-medium text-slate-700 mb-2">No courses yet</h3>
          <p className="text-slate-500 text-sm mb-6">Create your first course to get started</p>
          <Button asChild>
            <Link to="/instructor/courses/new">
              <Plus className="h-4 w-4 mr-2" />
              Create Course
            </Link>
          </Button>
        </div>
      )}

      {!loading && courses.length > 0 && (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
          {courses.map((course) => (
            <Card key={course.id} className="hover:shadow-md transition-shadow">
              {course.thumbnailUrl ? (
                <img src={course.thumbnailUrl} alt={course.title} className="w-full h-36 object-cover rounded-t-lg" />
              ) : (
                <div className="w-full h-36 bg-gradient-to-br from-blue-600 to-blue-800 rounded-t-lg flex items-center justify-center">
                  <BookOpen className="h-10 w-10 text-white/60" />
                </div>
              )}
              <CardHeader className="pb-2">
                <div className="flex items-start justify-between gap-2">
                  <CardTitle className="text-sm font-semibold line-clamp-2">{course.title}</CardTitle>
                  <Badge variant={course.isPublished ? 'success' : 'secondary'} className="shrink-0 text-xs">
                    {course.isPublished ? 'Published' : 'Draft'}
                  </Badge>
                </div>
              </CardHeader>
              <CardContent className="pt-0">
                <div className="flex items-center gap-4 text-xs text-slate-500 mb-3">
                  <span className="flex items-center gap-1">
                    <BookOpen className="h-3.5 w-3.5" />
                    {course.totalLessons} lessons
                  </span>
                  <span className="flex items-center gap-1">
                    <Clock className="h-3.5 w-3.5" />
                    {Math.round(course.totalDurationMinutes / 60)}h
                  </span>
                </div>
                <Button asChild size="sm" variant="outline" className="w-full">
                  <Link to={`/courses/${course.id}`}>View Course</Link>
                </Button>
              </CardContent>
            </Card>
          ))}
        </div>
      )}
    </div>
  )
}
