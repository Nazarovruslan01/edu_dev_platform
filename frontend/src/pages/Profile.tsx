import { Link } from 'react-router-dom'
import { BookOpen, Code2, LayoutDashboard, Mail } from 'lucide-react'
import { useAuthStore } from '@/store/authStore'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'

const roleLabel: Record<string, string> = {
  STUDENT: 'Student',
  INSTRUCTOR: 'Instructor',
  ADMIN: 'Admin',
}

const roleBadgeVariant: Record<string, 'default' | 'secondary' | 'success'> = {
  STUDENT: 'secondary',
  INSTRUCTOR: 'default',
  ADMIN: 'success',
}

export default function Profile() {
  const { user } = useAuthStore()

  if (!user) return null

  const initials = `${user.firstName[0] ?? ''}${user.lastName[0] ?? ''}`.toUpperCase()
  const isInstructor = user.role === 'INSTRUCTOR' || user.role === 'ADMIN'

  return (
    <div className="max-w-3xl mx-auto px-4 py-10 space-y-6">
      {/* Profile card */}
      <Card>
        <CardHeader>
          <div className="flex items-center gap-4">
            <div className="h-16 w-16 rounded-full bg-blue-600 flex items-center justify-center text-white text-2xl font-bold shrink-0">
              {initials}
            </div>
            <div>
              <CardTitle className="text-xl">{user.firstName} {user.lastName}</CardTitle>
              <p className="text-slate-500 text-sm flex items-center gap-1 mt-1">
                <Mail className="h-3.5 w-3.5" />
                {user.email}
              </p>
              <div className="mt-2">
                <Badge variant={roleBadgeVariant[user.role] ?? 'secondary'}>
                  {roleLabel[user.role] ?? user.role}
                </Badge>
              </div>
            </div>
          </div>
        </CardHeader>
      </Card>

      {/* Quick actions */}
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <Card className="hover:shadow-md transition-shadow">
          <CardContent className="pt-6">
            <div className="flex items-start gap-4">
              <div className="p-2 bg-blue-100 rounded-lg">
                <BookOpen className="h-6 w-6 text-blue-600" />
              </div>
              <div className="flex-1">
                <h3 className="font-semibold text-slate-800 mb-1">Browse Courses</h3>
                <p className="text-sm text-slate-500 mb-3">Explore all available Java courses</p>
                <Button asChild size="sm" variant="outline">
                  <Link to="/courses">View Courses</Link>
                </Button>
              </div>
            </div>
          </CardContent>
        </Card>

        <Card className="hover:shadow-md transition-shadow">
          <CardContent className="pt-6">
            <div className="flex items-start gap-4">
              <div className="p-2 bg-green-100 rounded-lg">
                <Code2 className="h-6 w-6 text-green-600" />
              </div>
              <div className="flex-1">
                <h3 className="font-semibold text-slate-800 mb-1">Online IDE</h3>
                <p className="text-sm text-slate-500 mb-3">Write and run Java code in the browser</p>
                <Button asChild size="sm" variant="outline">
                  <Link to="/editor">Open IDE</Link>
                </Button>
              </div>
            </div>
          </CardContent>
        </Card>

        {isInstructor && (
          <Card className="hover:shadow-md transition-shadow sm:col-span-2">
            <CardContent className="pt-6">
              <div className="flex items-start gap-4">
                <div className="p-2 bg-purple-100 rounded-lg">
                  <LayoutDashboard className="h-6 w-6 text-purple-600" />
                </div>
                <div className="flex-1">
                  <h3 className="font-semibold text-slate-800 mb-1">Instructor Dashboard</h3>
                  <p className="text-sm text-slate-500 mb-3">Manage your courses and assignments</p>
                  <Button asChild size="sm">
                    <Link to="/instructor">Go to Dashboard</Link>
                  </Button>
                </div>
              </div>
            </CardContent>
          </Card>
        )}
      </div>
    </div>
  )
}
