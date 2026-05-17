import { Link } from 'react-router-dom'
import { BookOpen, Code2, CheckSquare } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'

const features = [
  {
    icon: BookOpen,
    title: 'Video Courses',
    description: 'Structured lessons with video content and progress tracking.',
  },
  {
    icon: Code2,
    title: 'Built-in IDE',
    description: 'Write and run Java code directly in the browser with Monaco Editor.',
  },
  {
    icon: CheckSquare,
    title: 'Quizzes & Assignments',
    description: 'Test your knowledge and auto-graded coding challenges.',
  },
]

export default function Home() {
  return (
    <div className="min-h-[calc(100vh-64px)] bg-gradient-to-br from-slate-900 via-blue-950 to-slate-900 text-white">
      <div className="max-w-7xl mx-auto px-4 py-24 text-center">
        <Badge className="mb-6 bg-blue-600 hover:bg-blue-600">Beta</Badge>
        <h1 className="text-5xl font-bold mb-6 tracking-tight leading-tight">
          Learn Java with<br />
          <span className="text-blue-400">Interactive Coding</span>
        </h1>
        <p className="text-xl text-slate-300 max-w-2xl mx-auto mb-10">
          Video courses, hands-on assignments, quizzes, and a built-in IDE — all in one platform.
        </p>
        <div className="flex gap-4 justify-center flex-wrap">
          <Button size="lg" asChild className="bg-blue-600 hover:bg-blue-700 text-white">
            <Link to="/courses">Browse Courses</Link>
          </Button>
          <Button size="lg" variant="outline" asChild className="border-white text-white hover:bg-white/10 hover:text-white bg-transparent">
            <Link to="/editor">Open IDE</Link>
          </Button>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mt-20">
          {features.map((f) => (
            <Card key={f.title} className="bg-white/5 border-white/10 text-white">
              <CardHeader>
                <f.icon className="h-8 w-8 text-blue-400 mb-2" />
                <CardTitle className="text-white">{f.title}</CardTitle>
              </CardHeader>
              <CardContent>
                <p className="text-slate-400 text-sm">{f.description}</p>
              </CardContent>
            </Card>
          ))}
        </div>
      </div>
    </div>
  )
}
