import { Outlet, Link, useNavigate } from 'react-router-dom'
import { Code2 } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useAuthStore } from '@/store/authStore'

export default function Layout() {
  const { isAuthenticated, user, logout } = useAuthStore()
  const navigate = useNavigate()
  const isInstructor = user?.role === 'INSTRUCTOR' || user?.role === 'ADMIN'

  const handleLogout = () => {
    logout()
    navigate('/')
  }

  return (
    <div className="min-h-screen bg-slate-50">
      <nav className="bg-slate-900 text-white shadow-lg sticky top-0 z-50">
        <div className="max-w-7xl mx-auto px-4 h-16 flex items-center justify-between">
          <Link to="/" className="flex items-center gap-2 font-bold text-lg hover:text-blue-400 transition-colors">
            <Code2 className="h-5 w-5 text-blue-400" />
            Java Edu Platform
          </Link>

          <div className="flex items-center gap-1">
            <Button variant="ghost" asChild className="text-slate-300 hover:text-white hover:bg-slate-700">
              <Link to="/courses">Courses</Link>
            </Button>
            <Button variant="ghost" asChild className="text-slate-300 hover:text-white hover:bg-slate-700">
              <Link to="/editor">IDE</Link>
            </Button>

            {isAuthenticated && isInstructor && (
              <Button variant="ghost" asChild className="text-slate-300 hover:text-white hover:bg-slate-700">
                <Link to="/instructor">Dashboard</Link>
              </Button>
            )}

            {isAuthenticated ? (
              <>
                <Button variant="ghost" asChild className="text-slate-300 hover:text-white hover:bg-slate-700">
                  <Link to="/profile">{user?.firstName}</Link>
                </Button>
                <Button
                  variant="destructive"
                  size="sm"
                  onClick={handleLogout}
                  className="ml-2"
                >
                  Logout
                </Button>
              </>
            ) : (
              <Button asChild size="sm" className="ml-2">
                <Link to="/login">Login</Link>
              </Button>
            )}
          </div>
        </div>
      </nav>

      <main>
        <Outlet />
      </main>
    </div>
  )
}
