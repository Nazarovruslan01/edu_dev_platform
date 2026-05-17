import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { BookOpen, Clock, User } from 'lucide-react'
import { useApi } from '@/hooks/useApi'
import { Card, CardContent, CardHeader, CardTitle, CardDescription } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import type { CourseDto } from '@/types'

function SkeletonCard() {
  return (
    <div className="rounded-lg border bg-white shadow-sm overflow-hidden animate-pulse">
      <div className="h-44 bg-slate-200" />
      <div className="p-5 space-y-3">
        <div className="h-5 bg-slate-200 rounded w-3/4" />
        <div className="h-4 bg-slate-200 rounded w-full" />
        <div className="h-4 bg-slate-200 rounded w-2/3" />
        <div className="flex gap-4 pt-2">
          <div className="h-4 bg-slate-200 rounded w-20" />
          <div className="h-4 bg-slate-200 rounded w-16" />
        </div>
      </div>
    </div>
  )
}

export default function Courses() {
  const [courses, setCourses] = useState<CourseDto[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const { request } = useApi()

  useEffect(() => {
    request('/courses')
      .then(setCourses)
      .catch((err: Error) => setError(err.message))
      .finally(() => setLoading(false))
  }, [])

  return (
    <div className="max-w-7xl mx-auto px-4 py-10">
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-slate-900 mb-2">Available Courses</h1>
        <p className="text-slate-500">Explore our Java programming curriculum</p>
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-md mb-6">
          {error}
        </div>
      )}

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
        {loading
          ? Array.from({ length: 6 }).map((_, i) => <SkeletonCard key={i} />)
          : courses.map((course) => (
            <Link key={course.id} to={`/courses/${course.id}`} className="group block">
              <Card className="h-full overflow-hidden hover:shadow-md transition-shadow">
                {course.thumbnailUrl ? (
                  <img
                    src={course.thumbnailUrl}
                    alt={course.title}
                    className="w-full h-44 object-cover"
                  />
                ) : (
                  <div className="w-full h-44 bg-gradient-to-br from-blue-600 to-blue-800 flex items-center justify-center">
                    <BookOpen className="h-12 w-12 text-white/60" />
                  </div>
                )}

                <CardHeader className="pb-2">
                  <div className="flex items-start justify-between gap-2">
                    <CardTitle className="text-base group-hover:text-blue-600 transition-colors line-clamp-2">
                      {course.title}
                    </CardTitle>
                    <Badge variant="secondary" className="shrink-0">Java</Badge>
                  </div>
                </CardHeader>

                <CardContent className="pt-0">
                  <CardDescription className="line-clamp-2 mb-4">
                    {course.description}
                  </CardDescription>

                  <div className="flex items-center gap-4 text-xs text-slate-500">
                    <span className="flex items-center gap-1">
                      <BookOpen className="h-3.5 w-3.5" />
                      {course.totalLessons} lessons
                    </span>
                    <span className="flex items-center gap-1">
                      <Clock className="h-3.5 w-3.5" />
                      {Math.round(course.totalDurationMinutes / 60)}h
                    </span>
                    {course.instructorName && (
                      <span className="flex items-center gap-1">
                        <User className="h-3.5 w-3.5" />
                        {course.instructorName}
                      </span>
                    )}
                  </div>

                  <Button className="w-full mt-4" size="sm">
                    View Course
                  </Button>
                </CardContent>
              </Card>
            </Link>
          ))
        }
      </div>

      {!loading && courses.length === 0 && !error && (
        <div className="text-center py-20 text-slate-500">
          <BookOpen className="h-12 w-12 mx-auto mb-4 text-slate-300" />
          <p className="text-lg font-medium">No courses available yet</p>
          <p className="text-sm mt-1">Check back soon!</p>
        </div>
      )}
    </div>
  )
}
