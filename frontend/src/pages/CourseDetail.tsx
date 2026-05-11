import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { useApi } from '../hooks/useApi'

interface Lesson {
  id: string
  title: string
  orderIndex: number
  durationMinutes: number
  isCompleted: boolean
}

interface CourseDetail {
  id: string
  title: string
  description: string
  videoUrl: string
  lessons: Lesson[]
}

export default function CourseDetail() {
  const { id } = useParams<{ id: string }>()
  const [course, setCourse] = useState<CourseDetail | null>(null)
  const [loading, setLoading] = useState(true)
  const [activeLesson, setActiveLesson] = useState<Lesson | null>(null)
  const { request } = useApi()

  useEffect(() => {
    if (!id) return
    request(`/courses/${id}`)
      .then((data) => {
        setCourse(data)
        if (data.lessons?.length > 0) {
          setActiveLesson(data.lessons[0])
        }
      })
      .finally(() => setLoading(false))
  }, [id])

  if (loading) return <div className="container">Loading...</div>
  if (!course) return <div className="container">Course not found</div>

  return (
    <div className="container">
      <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr', gap: '1.5rem' }}>
        <div>
          <h1 style={{ marginBottom: '1rem' }}>{course.title}</h1>
          {activeLesson?.videoUrl ? (
            <video
              src={activeLesson.videoUrl}
              controls
              style={{ width: '100%', borderRadius: '8px', marginBottom: '1rem' }}
            />
          ) : (
            <div
              style={{
                width: '100%',
                aspectRatio: '16/9',
                background: '#1e1e1e',
                borderRadius: '8px',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                color: '#666',
                marginBottom: '1rem',
              }}
            >
              Video not available
            </div>
          )}
          <div className="card">
            <h3 style={{ marginBottom: '0.5rem' }}>{activeLesson?.title || 'Select a lesson'}</h3>
            <p style={{ color: '#666' }}>{course.description}</p>
          </div>
        </div>

        <div>
          <div className="card">
            <h3 style={{ marginBottom: '1rem' }}>Lessons</h3>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
              {course.lessons.map((lesson) => (
                <button
                  key={lesson.id}
                  onClick={() => setActiveLesson(lesson)}
                  style={{
                    padding: '0.75rem',
                    borderRadius: '4px',
                    border: '1px solid #e5e5e5',
                    background: activeLesson?.id === lesson.id ? '#eff6ff' : 'white',
                    cursor: 'pointer',
                    textAlign: 'left',
                    display: 'flex',
                    justifyContent: 'space-between',
                    alignItems: 'center',
                  }}
                >
                  <span>
                    {lesson.orderIndex + 1}. {lesson.title}
                  </span>
                  {lesson.isCompleted && <span style={{ color: '#16a34a' }}>&#10003;</span>}
                </button>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
