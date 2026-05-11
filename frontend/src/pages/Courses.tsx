import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { useApi } from '../hooks/useApi'

interface Course {
  id: string
  title: string
  description: string
  thumbnailUrl: string
  totalLessons: number
  totalDurationMinutes: number
}

export default function Courses() {
  const [courses, setCourses] = useState<Course[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const { request } = useApi()

  useEffect(() => {
    request('/courses')
      .then(setCourses)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false))
  }, [])

  if (loading) return <div className="container">Loading courses...</div>
  if (error) return <div className="container" style={{ color: '#dc2626' }}>Error: {error}</div>

  return (
    <div className="container">
      <h1 style={{ marginBottom: '1.5rem' }}>Available Courses</h1>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(300px, 1fr))', gap: '1.5rem' }}>
        {courses.map((course) => (
          <Link
            key={course.id}
            to={`/courses/${course.id}`}
            style={{ textDecoration: 'none', color: 'inherit' }}
          >
            <div className="card" style={{ height: '100%' }}>
              {course.thumbnailUrl && (
                <img
                  src={course.thumbnailUrl}
                  alt={course.title}
                  style={{ width: '100%', height: '160px', objectFit: 'cover', borderRadius: '4px', marginBottom: '1rem' }}
                />
              )}
              <h3 style={{ marginBottom: '0.5rem' }}>{course.title}</h3>
              <p style={{ color: '#666', fontSize: '0.875rem', marginBottom: '1rem' }}>
                {course.description?.slice(0, 120)}...
              </p>
              <div style={{ display: 'flex', gap: '1rem', fontSize: '0.875rem', color: '#666' }}>
                <span>{course.totalLessons} lessons</span>
                <span>{Math.round(course.totalDurationMinutes / 60)}h total</span>
              </div>
            </div>
          </Link>
        ))}
      </div>
    </div>
  )
}
