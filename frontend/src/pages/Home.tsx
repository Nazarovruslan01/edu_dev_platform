import { Link } from 'react-router-dom'

export default function Home() {
  return (
    <div className="container" style={{ padding: '3rem 1rem', textAlign: 'center' }}>
      <h1 style={{ fontSize: '2.5rem', marginBottom: '1rem' }}>
        Learn Java with Interactive Coding
      </h1>
      <p style={{ fontSize: '1.125rem', color: '#666', maxWidth: '600px', margin: '0 auto 2rem' }}>
        Video courses, hands-on assignments, quizzes, and a built-in IDE — all in one platform.
      </p>
      <div style={{ display: 'flex', gap: '1rem', justifyContent: 'center' }}>
        <Link to="/courses" className="btn btn-primary" style={{ textDecoration: 'none' }}>
          Browse Courses
        </Link>
        <Link to="/editor" className="btn btn-success" style={{ textDecoration: 'none' }}>
          Open IDE
        </Link>
      </div>
    </div>
  )
}
