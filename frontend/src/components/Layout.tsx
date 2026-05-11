import { Outlet, Link } from 'react-router-dom'
import { useAuthStore } from '../store/authStore'

export default function Layout() {
  const { isAuthenticated, user, logout } = useAuthStore()

  return (
    <div>
      <nav style={{ background: '#1e1e1e', color: 'white', padding: '1rem' }}>
        <div className="container" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <Link to="/" style={{ color: 'white', textDecoration: 'none', fontSize: '1.25rem', fontWeight: 'bold' }}>
            Java Edu Platform
          </Link>
          <div style={{ display: 'flex', gap: '1rem', alignItems: 'center' }}>
            <Link to="/courses" style={{ color: 'white', textDecoration: 'none' }}>Courses</Link>
            <Link to="/editor" style={{ color: 'white', textDecoration: 'none' }}>IDE</Link>
            {isAuthenticated ? (
              <>
                <span>{user?.firstName}</span>
                <button onClick={logout} className="btn" style={{ background: '#dc2626', color: 'white' }}>
                  Logout
                </button>
              </>
            ) : (
              <Link to="/login" style={{ color: 'white', textDecoration: 'none' }}>Login</Link>
            )}
          </div>
        </div>
      </nav>
      <main style={{ padding: '1rem 0' }}>
        <Outlet />
      </main>
    </div>
  )
}
