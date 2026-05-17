import { lazy, Suspense } from 'react'
import { Routes, Route } from 'react-router-dom'
import Layout from './components/Layout'
import ProtectedRoute from './components/ProtectedRoute'
import Home from './pages/Home'
import Courses from './pages/Courses'
import CourseDetail from './pages/CourseDetail'
import Editor from './pages/Editor'
import Login from './pages/Login'
import AssignmentSubmit from './pages/AssignmentSubmit'

const Quiz = lazy(() => import('./pages/Quiz'))
const Profile = lazy(() => import('./pages/Profile'))
const InstructorDashboard = lazy(() => import('./pages/instructor/Dashboard'))
const CreateCourse = lazy(() => import('./pages/instructor/CreateCourse'))
const CreateAssignment = lazy(() => import('./pages/instructor/CreateAssignment'))

function App() {
  return (
    <Suspense fallback={<div className="flex items-center justify-center min-h-screen text-slate-500">Loading...</div>}>
      <Routes>
        <Route path="/" element={<Layout />}>
          <Route index element={<Home />} />
          <Route path="courses" element={<Courses />} />
          <Route path="courses/:id" element={<CourseDetail />} />
          <Route path="editor" element={<Editor />} />
          <Route path="login" element={<Login />} />

          <Route path="assignments/:id/submit" element={
            <ProtectedRoute><AssignmentSubmit /></ProtectedRoute>
          } />
          <Route path="courses/:courseId/quizzes/:quizId" element={
            <ProtectedRoute><Quiz /></ProtectedRoute>
          } />
          <Route path="profile" element={
            <ProtectedRoute><Profile /></ProtectedRoute>
          } />

          <Route path="instructor" element={
            <ProtectedRoute roles={['INSTRUCTOR', 'ADMIN']}><InstructorDashboard /></ProtectedRoute>
          } />
          <Route path="instructor/courses/new" element={
            <ProtectedRoute roles={['INSTRUCTOR', 'ADMIN']}><CreateCourse /></ProtectedRoute>
          } />
          <Route path="instructor/assignments/new" element={
            <ProtectedRoute roles={['INSTRUCTOR', 'ADMIN']}><CreateAssignment /></ProtectedRoute>
          } />
        </Route>
      </Routes>
    </Suspense>
  )
}

export default App
